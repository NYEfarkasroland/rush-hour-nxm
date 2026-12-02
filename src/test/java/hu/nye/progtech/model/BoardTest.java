package hu.nye.progtech.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class BoardTest {

    private Board board;

    @BeforeEach
    void setUp() {
        board = new Board(6, 6);
    }

    @Test
    void testDimensionsAndInitialState() {
        assertEquals(6, board.getRows());
        assertEquals(6, board.getCols());
        assertTrue(board.getVehicles().isEmpty());
    }

    @Test
    void testIsInsideBoard() {
        assertTrue(board.isInsideBoard(new Position(0, 0)));
        assertTrue(board.isInsideBoard(new Position(5, 5)));

        assertFalse(board.isInsideBoard(new Position(-1, 0)));
        assertFalse(board.isInsideBoard(new Position(0, -1)));
        assertFalse(board.isInsideBoard(new Position(6, 0)));
        assertFalse(board.isInsideBoard(new Position(0, 6)));
    }

    @Test
    void testAddVehicleSuccessAndIsOccupied() {
        Vehicle vehicle = new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(2, 1));

        assertTrue(board.addVehicle(vehicle));
        assertEquals(1, board.getVehicles().size());

        assertTrue(board.isPositionOccupied(new Position(2, 1)));
        assertTrue(board.isPositionOccupied(new Position(2, 2)));
        assertFalse(board.isPositionOccupied(new Position(2, 0)));
        assertFalse(board.isPositionOccupied(new Position(2, 3)));
    }

    @Test
    void testAddVehicleFailsWhenOutOfBounds() {
        Vehicle outVehicle = new Vehicle("X", 3, Orientation.HORIZONTAL, new Position(0, 4));

        assertFalse(board.addVehicle(outVehicle));
        assertTrue(board.getVehicles().isEmpty());
    }

    @Test
    void testAddVehicleFailsWhenPositionOccupied() {
        Vehicle vehicle1 = new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(2, 1));
        Vehicle vehicle2 = new Vehicle("B", 2, Orientation.VERTICAL, new Position(1, 2));

        assertTrue(board.addVehicle(vehicle1));
        assertFalse(board.addVehicle(vehicle2));
        assertEquals(1, board.getVehicles().size());
    }

    @Test
    void testIsGameWonForPlayerA() {
        Vehicle winningVehicleA = new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(2, 4));
        board.addVehicle(winningVehicleA);

        assertTrue(board.isGameWon("A"));
    }

    @Test
    void testIsGameNotWonForPlayerA() {
        Vehicle vehicleA = new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(2, 1));
        board.addVehicle(vehicleA);

        assertFalse(board.isGameWon("A"));
    }

    @Test
    void testIsGameWonForComputerB() {
        Vehicle winningVehicleB = new Vehicle("B", 2, Orientation.HORIZONTAL, new Position(3, 0));
        board.addVehicle(winningVehicleB);

        assertTrue(board.isGameWon("B"));
    }

    @Test
    void testIsGameNotWonForComputerB() {
        Vehicle vehicleB = new Vehicle("B", 2, Orientation.HORIZONTAL, new Position(3, 2));
        board.addVehicle(vehicleB);

        assertFalse(board.isGameWon("B"));
    }

    @Test
    void testIsGameWonVehicleNotFoundOrDifferentId() {
        Vehicle otherVehicle = new Vehicle("C", 2, Orientation.HORIZONTAL, new Position(0, 4));
        board.addVehicle(otherVehicle);

        assertFalse(board.isGameWon("NON_EXISTING"));
        assertFalse(board.isGameWon("C"));
    }

    @Test
    void testMoveVehicleSuccessHorizontalAndVertical() {
        Vehicle horizontalVehicle = new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(2, 1));
        Vehicle verticalVehicle = new Vehicle("V", 2, Orientation.VERTICAL, new Position(0, 0));
        board.addVehicle(horizontalVehicle);
        board.addVehicle(verticalVehicle);

        assertTrue(board.moveVehicle("A", 2));
        assertEquals(new Position(2, 3), board.findVehicle("A").getFrontPosition());
        assertEquals(new Position(2, 1), horizontalVehicle.getFrontPosition());

        assertTrue(board.moveVehicle("A", -1));
        assertEquals(new Position(2, 2), board.findVehicle("A").getFrontPosition());

        assertTrue(board.moveVehicle("V", 2));
        assertEquals(new Position(2, 0), board.findVehicle("V").getFrontPosition());
    }

    @Test
    void testGetVehiclesReturnsUnmodifiableList() {
        board.addVehicle(new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(2, 1)));
        Vehicle extra = new Vehicle("B", 2, Orientation.HORIZONTAL, new Position(0, 0));

        assertThrows(UnsupportedOperationException.class, () -> board.getVehicles().add(extra));
    }

    @Test
    void testMoveVehicleFailsWhenZeroStepsOrNotFound() {
        Vehicle vehicle = new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(2, 1));
        board.addVehicle(vehicle);

        assertFalse(board.moveVehicle("A", 0));
        assertFalse(board.moveVehicle("UNKNOWN", 1));
        assertEquals(new Position(2, 1), vehicle.getFrontPosition());
    }

    @Test
    void testMoveVehicleFailsWhenOutOfBounds() {
        Vehicle vehicle = new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(2, 4));
        board.addVehicle(vehicle);

        assertFalse(board.moveVehicle("A", 1));
        assertFalse(board.moveVehicle("A", -5));
        assertEquals(new Position(2, 4), vehicle.getFrontPosition());
    }

    @Test
    void testMoveVehicleFailsWhenBlockedOrJumpingOverObstacle() {
        Vehicle carA = new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(2, 0));
        Vehicle obstacle = new Vehicle("O", 2, Orientation.VERTICAL, new Position(1, 2));
        board.addVehicle(carA);
        board.addVehicle(obstacle);

        // Közvetlen ütközés: a következő mezőn akadály van
        assertFalse(board.moveVehicle("A", 1));
        // Átugrás kísérlete: nem ugorhatja át az akadályt
        assertFalse(board.moveVehicle("A", 3));
        assertEquals(new Position(2, 0), carA.getFrontPosition());
    }
}
