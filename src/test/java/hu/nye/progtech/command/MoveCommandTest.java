package hu.nye.progtech.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.GamePhase;
import hu.nye.progtech.model.GameState;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.service.BoardService;
import java.util.regex.Matcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class MoveCommandTest {

  @Mock
  private BoardService boardService;

  private MoveCommand moveCommand;
  private Board board;
  private GameState state;

  @BeforeEach
  void setUp() {
    moveCommand = new MoveCommand(boardService);
    board = new Board(6, 12);
    board.addVehicle(new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(2, 2)));
    board.addVehicle(new Vehicle("1", 3, Orientation.VERTICAL, new Position(1, 5)));
    state = new GameState(board);
  }

  @Test
  @DisplayName("match metódus felismeri a helyes lépésparancsot és kiszűri a hibásat")
  void testMatchAndPhases() {
    Matcher match = moveCommand.match("A right 2");
    assertNotNull(match);
    assertEquals("A", match.group(1));
    assertEquals("right", match.group(2));
    assertEquals("2", match.group(3));

    assertNull(moveCommand.match("A sideways 2"));
    assertNull(moveCommand.match("move"));

    assertTrue(moveCommand.isApplicableInPhase(GamePhase.PLAYING));
    assertFalse(moveCommand.isApplicableInPhase(GamePhase.GAME_ENDED));
  }

  @Test
  @DisplayName("Érvényes jobbra és balra lépés meghívja a BoardService-t megfelelő előjellel")
  void testValidHorizontalMoves() {
    when(boardService.getBoard()).thenReturn(board);
    when(boardService.moveVehicle("A", 2)).thenReturn(true);
    when(boardService.moveVehicle("A", -1)).thenReturn(true);

    moveCommand.apply(state, moveCommand.match("A right 2"));
    verify(boardService).moveVehicle("A", 2);
    assertTrue(state.isLastMoveSuccessful());

    moveCommand.apply(state, moveCommand.match("a right 2"));
    verify(boardService, times(2)).moveVehicle("A", 2);
    assertTrue(state.isLastMoveSuccessful());

    moveCommand.apply(state, moveCommand.match("A left 1"));
    verify(boardService).moveVehicle("A", -1);
    assertTrue(state.isLastMoveSuccessful());
  }

  @Test
  @DisplayName("Érvényes fel és le lépés függőleges járművön megfelelő előjellel fut")
  void testValidVerticalMoves() {
    when(boardService.getBoard()).thenReturn(board);
    when(boardService.moveVehicle("1", -1)).thenReturn(true);
    when(boardService.moveVehicle("1", 2)).thenReturn(false);

    moveCommand.apply(state, moveCommand.match("1 up 1"));
    verify(boardService).moveVehicle("1", -1);
    assertTrue(state.isLastMoveSuccessful());

    moveCommand.apply(state, moveCommand.match("1 down 2"));
    verify(boardService).moveVehicle("1", 2);
    assertFalse(state.isLastMoveSuccessful());
  }

  @Test
  @DisplayName("Nem létező jármű vagy rossz irány esetén nem hívja meg a mozgatást")
  void testInvalidVehicleOrWrongDirection() {
    when(boardService.getBoard()).thenReturn(board);

    moveCommand.apply(state, moveCommand.match("Z right 1"));
    assertFalse(state.isLastMoveSuccessful());

    moveCommand.apply(state, moveCommand.match("A up 1"));
    assertFalse(state.isLastMoveSuccessful());

    moveCommand.apply(state, moveCommand.match("1 left 1"));
    assertFalse(state.isLastMoveSuccessful());

    verify(boardService, never()).moveVehicle(
        ArgumentMatchers.anyString(), ArgumentMatchers.anyInt());
  }

  @Test
  @DisplayName("Nulla vagy túl nagy lépésszám esetén nem omlik össze és nem lép")
  void testZeroOrOverflowSteps() {
    moveCommand.apply(state, moveCommand.match("A right 0"));
    assertFalse(state.isLastMoveSuccessful());

    moveCommand.apply(state, moveCommand.match("A right 999999999999"));
    assertFalse(state.isLastMoveSuccessful());

    verify(boardService, never()).moveVehicle(
        ArgumentMatchers.anyString(), ArgumentMatchers.anyInt());
  }
}
