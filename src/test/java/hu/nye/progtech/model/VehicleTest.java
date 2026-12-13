package hu.nye.progtech.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class VehicleTest {

  @Test
  void testGetOccupiedPositionsHorizontal() {
    Vehicle vehicle = new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(1, 2));
    List<Position> positions = vehicle.getOccupiedPositions();

    assertEquals(2, positions.size());
    assertEquals(new Position(1, 2), positions.get(0));
    assertEquals(new Position(1, 3), positions.get(1));
    Position extraPos = new Position(0, 0);
    assertThrows(UnsupportedOperationException.class, () -> positions.add(extraPos));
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
  void testGettersAndMoveToReturnsNewInstance() {
    Vehicle original = new Vehicle("C", 2, Orientation.HORIZONTAL, new Position(2, 2));

    Vehicle moved = original.moveTo(new Position(3, 2));

    assertEquals("C", original.id());
    assertEquals(2, original.length());
    assertEquals(Orientation.HORIZONTAL, original.orientation());
    assertEquals(new Position(2, 2), original.frontPosition());
    assertEquals(new Position(3, 2), moved.frontPosition());
  }

  @Test
  void testEqualsHashCodeAndToString() {
    Vehicle v1 = new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(1, 0));
    Vehicle v2 = new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(1, 0));
    Vehicle different = new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(1, 1));

    assertEquals(v1, v1);
    assertEquals(v1, v2);
    assertEquals(v1.hashCode(), v2.hashCode());
    assertNotEquals(v1, different);
    assertNotEquals("not a vehicle", v1);
    assertTrue(v1.toString().contains("id=A"));
  }

  @Test
  @DisplayName("Érvénytelen járműadatokra IllegalArgumentException-t dob")
  void testInvalidVehicleArgumentsThrow() {
    Position pos = new Position(0, 0);
    assertThrows(IllegalArgumentException.class,
        () -> new Vehicle(null, 2, Orientation.HORIZONTAL, pos));
    assertThrows(IllegalArgumentException.class,
        () -> new Vehicle(" ", 2, Orientation.HORIZONTAL, pos));
    assertThrows(IllegalArgumentException.class,
        () -> new Vehicle("A", 0, Orientation.HORIZONTAL, pos));
    assertThrows(IllegalArgumentException.class,
        () -> new Vehicle("A", 1, Orientation.HORIZONTAL, pos));
    assertThrows(IllegalArgumentException.class,
        () -> new Vehicle("A", 2, null, pos));
    assertThrows(IllegalArgumentException.class,
        () -> new Vehicle("A", 2, Orientation.HORIZONTAL, null));
  }
}
