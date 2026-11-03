package hu.nye.progtech.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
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
    assertEquals(new Position(2, 3), board.findVehicle("A").getFrontPosition());
  }

  @Test
  @DisplayName("Érvénytelen járműmozgatás esetén false-t ad vissza")
  void testMoveVehicleFailure() {
    boolean moved = boardService.moveVehicle("A", 100);

    assertFalse(moved);
  }

  @Test
  @DisplayName("Győzelmi feltétel delegálása a táblához")
  void testIsGameWonDelegation() {
    assertFalse(boardService.isGameWon("A"));

    // Elmozdítjuk 'A'-t a jobb szélre (11-es oszlop a cél)
    board.moveVehicle("A", 9); // front col: 1 + 9 = 10, hátulja 11 -> kijárat elérve
    assertTrue(boardService.isGameWon("A"));
  }
}
