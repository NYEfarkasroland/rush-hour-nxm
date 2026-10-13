package hu.nye.progtech.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.junit.jupiter.api.Test;

class VehicleTest {

    @Test
    void testGetOccupiedPositionsHorizontal() {
        Vehicle vehicle = new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(1, 2));
        List<Position> positions = vehicle.getOccupiedPositions();

        assertEquals(2, positions.size());
        assertEquals(new Position(1, 2), positions.get(0));
        assertEquals(new Position(1, 3), positions.get(1));
    }

    @Test
    void testGetOccupiedPositionsVertical() {
        Vehicle vehicle = new Vehicle("B", 3, Orientation.VERTICAL, new Position(0, 1));
        List<Position> positions = vehicle.getOccupiedPositions();

        assertEquals(3, positions.size());
        assertEquals(new Position(0, 1), positions.get(0));
        assertEquals(new Position(1, 1), positions.get(1));
        assertEquals(new Position(2, 1), positions.get(2));
    }

    @Test
    void testGettersAndSetters() {
        Vehicle vehicle = new Vehicle("C", 2, Orientation.HORIZONTAL, new Position(2, 2));

        assertEquals("C", vehicle.getId());
        assertEquals(2, vehicle.getLength());
        assertEquals(Orientation.HORIZONTAL, vehicle.getOrientation());
        assertEquals(new Position(2, 2), vehicle.getFrontPosition());

        vehicle.setFrontPosition(new Position(3, 2));
        assertEquals(new Position(3, 2), vehicle.getFrontPosition());
    }
}
