package hu.nye.progtech.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BoardServiceTest {

  private Board board;
  private BoardService boardService;

  @BeforeEach
  void setUp() {
    board = new Board(6, 12);
    board.addVehicle(new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(2, 1)));
    boardService = new BoardService(board);
  }

  @Test
  @DisplayName("A tábla lekérdezése és cseréje megfelelően működik")
  void testGetAndSetBoard() {
    assertEquals(board, boardService.getBoard());

    Board newBoard = new Board(4, 4);
    boardService.setBoard(newBoard);
    assertEquals(newBoard, boardService.getBoard());
  }

  @Test
  @DisplayName("Sikeres járműmozgatás delegálása")
  void testMoveVehicleSuccess() {
    boolean moved = boardService.moveVehicle("A", 2);

    assertTrue(moved);
    assertEquals(new Position(2, 3), board.findVehicle("A").frontPosition());
  }

  @Test
  @DisplayName("Érvénytelen járműmozgatás esetén false-t ad vissza")
  void testMoveVehicleFailure() {
    boolean moved = boardService.moveVehicle("A", -100);

    assertFalse(moved);
  }

  @Test
  @DisplayName("Győzelmi feltétel delegálása a táblához")
  void testIsGameWonDelegation() {
    assertFalse(boardService.isGameWon("A"));

    // Elmozdítjuk 'A'-t a jobb oldali kijáraton túlra
    board.moveVehicle("A", 10);
    assertTrue(boardService.isGameWon("A"));
  }

  @Test
  @DisplayName("Vízszintes jármű érvényes lépései megállnak akadály előtt és az élő tábla nem változik")
  void testGetValidStepsHorizontalWithObstacleAndExit() {
    Board smallBoard = new Board(3, 5);
    smallBoard.addVehicle(new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(1, 2)));
    smallBoard.addVehicle(new Vehicle("1", 2, Orientation.VERTICAL, new Position(0, 0)));
    BoardService service = new BoardService(smallBoard);

    List<Integer> validSteps = service.getValidSteps("A");

    assertEquals(List.of(-1, 1, 2), validSteps);
    assertEquals(new Position(1, 2), smallBoard.findVehicle("A").frontPosition());
  }

  @Test
  @DisplayName("Függőleges jármű érvényes lépései a tábla határáig tartanak")
  void testGetValidStepsVertical() {
    Board smallBoard = new Board(4, 3);
    smallBoard.addVehicle(new Vehicle("1", 2, Orientation.VERTICAL, new Position(1, 1)));
    BoardService service = new BoardService(smallBoard);

    List<Integer> validSteps = service.getValidSteps("1");

    assertEquals(List.of(-1, 1), validSteps);
  }

  @Test
  @DisplayName("Nem létező jármű vagy megnyert tábla esetén üres lépéslistát ad vissza")
  void testGetValidStepsUnknownVehicleOrWonBoard() {
    assertTrue(boardService.getValidSteps("Z").isEmpty());

    board.moveVehicle("A", 10);
    assertTrue(boardService.getValidSteps("A").isEmpty());
  }

  @Test
  @DisplayName("hasAnyValidMove igazat ad mozdítható táblán, hamisat üres vagy beszorult táblán")
  void testHasAnyValidMove() {
    assertTrue(boardService.hasAnyValidMove());

    Board emptyBoard = new Board(3, 3);
    assertFalse(new BoardService(emptyBoard).hasAnyValidMove());

    Board deadlocked = new Board(2, 4);
    deadlocked.addVehicle(new Vehicle("C", 2, Orientation.VERTICAL, new Position(0, 0)));
    deadlocked.addVehicle(new Vehicle("D", 2, Orientation.VERTICAL, new Position(0, 1)));
    deadlocked.addVehicle(new Vehicle("E", 2, Orientation.VERTICAL, new Position(0, 2)));
    deadlocked.addVehicle(new Vehicle("F", 2, Orientation.VERTICAL, new Position(0, 3)));
    assertFalse(new BoardService(deadlocked).hasAnyValidMove());
  }
}
