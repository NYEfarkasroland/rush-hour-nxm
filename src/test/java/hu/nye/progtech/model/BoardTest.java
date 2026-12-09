package hu.nye.progtech.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class BoardTest {

  private Board board;

  @BeforeEach
  void setUp() {
    board = new Board(6, 6);
  }

  @Test
  @DisplayName("Tábla méretei és kezdeti állapota rendben van")
  void testDimensionsAndInitialState() {
    assertEquals(6, board.getRows());
    assertEquals(6, board.getCols());
    assertTrue(board.getVehicles().isEmpty());
    assertTrue(board.getExits().isEmpty());
  }

  @Test
  @DisplayName("Nem pozitív táblaméret esetén kivételt dob")
  void testInvalidBoardDimensionsThrow() {
    assertThrows(IllegalArgumentException.class, () -> new Board(0, 6));
    assertThrows(IllegalArgumentException.class, () -> new Board(6, -1));
  }

  @Test
  @DisplayName("Határellenőrzés pontosan működik")
  void testIsInsideBoard() {
    assertTrue(board.isInsideBoard(new Position(0, 0)));
    assertTrue(board.isInsideBoard(new Position(5, 5)));

    assertFalse(board.isInsideBoard(new Position(-1, 0)));
    assertFalse(board.isInsideBoard(new Position(0, -1)));
    assertFalse(board.isInsideBoard(new Position(6, 0)));
    assertFalse(board.isInsideBoard(new Position(0, 6)));
  }

  @Test
  @DisplayName("Jármű hozzáadása és foglaltság ellenőrzése működik")
  void testAddVehicleSuccessAndIsOccupied() {
    Vehicle vehicle = new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(2, 1));

    assertTrue(board.addVehicle(vehicle));
    assertEquals(1, board.getVehicles().size());
    assertEquals(1, board.getExits().size());

    assertTrue(board.isPositionOccupied(new Position(2, 1)));
    assertTrue(board.isPositionOccupied(new Position(2, 2)));
    assertFalse(board.isPositionOccupied(new Position(2, 0)));
    assertFalse(board.isPositionOccupied(new Position(2, 3)));
  }

  @Test
  @DisplayName("Duplikált járműazonosító nem adható hozzá")
  void testAddVehicleFailsWhenDuplicateId() {
    assertTrue(board.addVehicle(new Vehicle("1", 2, Orientation.HORIZONTAL, new Position(0, 0))));
    assertFalse(board.addVehicle(new Vehicle("1", 2, Orientation.HORIZONTAL, new Position(3, 0))));
    assertEquals(1, board.getVehicles().size());
  }

  @Test
  @DisplayName("Pályán kívüli vagy átfedő jármű nem adható hozzá")
  void testAddVehicleFailsWhenOutOfBoundsOrOccupied() {
    Vehicle outVehicle = new Vehicle("X", 3, Orientation.HORIZONTAL, new Position(0, 4));
    assertFalse(board.addVehicle(outVehicle));
    assertTrue(board.getVehicles().isEmpty());

    Vehicle vehicle1 = new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(2, 1));
    Vehicle vehicle2 = new Vehicle("B", 2, Orientation.VERTICAL, new Position(1, 2));
    assertTrue(board.addVehicle(vehicle1));
    assertFalse(board.addVehicle(vehicle2));
    assertEquals(1, board.getVehicles().size());
  }

  @Test
  @DisplayName("Az A céljármű a jobb oldali kijáraton kicsúszva nyer")
  void testPlayerAWinsBySlidingOutRightExit() {
    board.addVehicle(new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(2, 4)));
    board.addVehicle(new Vehicle("B", 2, Orientation.HORIZONTAL, new Position(3, 0)));

    assertFalse(board.isGameWon("A"));
    assertTrue(board.moveVehicle("A", 1));
    assertTrue(board.isGameWon("A"));
    assertNull(board.findVehicle("A"));
    assertFalse(board.moveVehicle("B", -1));
  }

  @Test
  @DisplayName("A B céljármű a bal oldali kijáraton kicsúszva nyer")
  void testComputerBWinsBySlidingOutLeftExit() {
    board.addVehicle(new Vehicle("B", 2, Orientation.HORIZONTAL, new Position(3, 0)));

    assertFalse(board.isGameWon("B"));
    assertTrue(board.moveVehicle("B", -1));
    assertTrue(board.isGameWon("B"));
    assertNull(board.findVehicle("B"));
  }

  @Test
  @DisplayName("Rossz oldalon, függőlegesen vagy nem-céljárművel tilos kilépni")
  void testInvalidExitMovesAreBlocked() {
    board.addVehicle(new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(2, 0)));
    board.addVehicle(new Vehicle("B", 2, Orientation.HORIZONTAL, new Position(3, 4)));
    board.addVehicle(new Vehicle("C", 2, Orientation.HORIZONTAL, new Position(0, 4)));
    board.addVehicle(new Vehicle("V", 2, Orientation.VERTICAL, new Position(4, 2)));

    // A nem léphet ki balra, B nem léphet ki jobbra
    assertFalse(board.moveVehicle("A", -1));
    assertFalse(board.moveVehicle("B", 1));
    // Semleges és függőleges jármű nem léphet le a tábláról
    assertFalse(board.moveVehicle("C", 1));
    assertFalse(board.moveVehicle("V", 1));
    assertFalse(board.isGameWon("A"));
    assertFalse(board.isGameWon("B"));
    assertFalse(board.isGameWon("C"));
    assertFalse(board.isGameWon(null));
  }

  @Test
  @DisplayName("Függőleges A jármű nem kap kijáratot és nem léphet ki")
  void testVerticalTargetVehicleCannotExit() {
    board.addVehicle(new Vehicle("A", 2, Orientation.VERTICAL, new Position(4, 5)));

    assertTrue(board.getExits().isEmpty());
    assertFalse(board.moveVehicle("A", 1));
    assertFalse(board.isGameWon("A"));
  }

  @Test
  @DisplayName("Vízszintes és függőleges csúsztatás helyesen frissíti a pozíciót")
  void testMoveVehicleSuccessHorizontalAndVertical() {
    Vehicle horizontalVehicle = new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(2, 1));
    Vehicle verticalVehicle = new Vehicle("V", 2, Orientation.VERTICAL, new Position(0, 0));
    board.addVehicle(horizontalVehicle);
    board.addVehicle(verticalVehicle);

    assertTrue(board.moveVehicle("A", 2));
    assertEquals(new Position(2, 3), board.findVehicle("A").frontPosition());
    assertEquals(new Position(2, 1), horizontalVehicle.frontPosition());

    assertTrue(board.moveVehicle("A", -1));
    assertEquals(new Position(2, 2), board.findVehicle("A").frontPosition());

    assertTrue(board.moveVehicle("V", 2));
    assertEquals(new Position(2, 0), board.findVehicle("V").frontPosition());
  }

  @Test
  @DisplayName("A getVehicles módosíthatatlan listát ad vissza")
  void testGetVehiclesReturnsUnmodifiableList() {
    board.addVehicle(new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(2, 1)));
    Vehicle extra = new Vehicle("B", 2, Orientation.HORIZONTAL, new Position(0, 0));
    List<Vehicle> vehicles = board.getVehicles();

    assertThrows(UnsupportedOperationException.class, () -> vehicles.add(extra));
  }

  @Test
  @DisplayName("Nulla lépés és ismeretlen jármű esetén false-t ad vissza")
  void testMoveVehicleFailsWhenZeroStepsOrNotFound() {
    Vehicle vehicle = new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(2, 1));
    board.addVehicle(vehicle);

    assertFalse(board.moveVehicle("A", 0));
    assertFalse(board.moveVehicle("UNKNOWN", 1));
    assertEquals(new Position(2, 1), board.findVehicle("A").frontPosition());
  }

  @Test
  @DisplayName("Akadályba ütközés és átugrás tiltott")
  void testMoveVehicleFailsWhenBlockedOrJumpingOverObstacle() {
    Vehicle carA = new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(2, 0));
    Vehicle obstacle = new Vehicle("O", 2, Orientation.VERTICAL, new Position(1, 2));
    board.addVehicle(carA);
    board.addVehicle(obstacle);

    assertFalse(board.moveVehicle("A", 1));
    assertFalse(board.moveVehicle("A", 3));
    assertFalse(board.moveVehicle("A", 10));
    assertEquals(new Position(2, 0), board.findVehicle("A").frontPosition());
  }
}
