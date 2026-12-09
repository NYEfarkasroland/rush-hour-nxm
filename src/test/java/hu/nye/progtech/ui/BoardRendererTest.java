package hu.nye.progtech.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BoardRendererTest {

  private BoardRenderer renderer;

  @BeforeEach
  void setUp() {
    renderer = new BoardRenderer();
  }

  @Test
  @DisplayName("Üres tábla helyes szöveges megjelenítése")
  void testRenderEmptyBoard() {
    Board board = new Board(2, 3);

    String expected =
        "   a b c\n"
        + " 1 . . .\n"
        + " 2 . . .\n";

    assertEquals(expected, renderer.render(board));
  }

  @Test
  @DisplayName("Járműveket és kijáratokat tartalmazó tábla helyes kirajzolása")
  void testRenderBoardWithVehiclesAndExits() {
    Board board = new Board(3, 4);
    board.addVehicle(new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(0, 1)));
    board.addVehicle(new Vehicle("1", 2, Orientation.VERTICAL, new Position(1, 0)));
    board.addVehicle(new Vehicle("B", 2, Orientation.HORIZONTAL, new Position(2, 2)));

    String expected =
        "   a b c d\n"
        + " 1 . A A . >\n"
        + " 2 1 . . .\n"
        + " 3<1 . B B\n";

    assertEquals(expected, renderer.render(board));
  }
}
