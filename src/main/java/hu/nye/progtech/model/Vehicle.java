package hu.nye.progtech.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Egy járművet (autót vagy kamiont) leíró record.
 */
public record Vehicle(String id, int length, Orientation orientation, Position frontPosition) {

  // Kiszámolja a jármű által lefedett összes koordinátát
  public List<Position> getOccupiedPositions() {
    List<Position> positions = new ArrayList<>();
    for (int i = 0; i < length; i++) {
      if (orientation == Orientation.HORIZONTAL) {
        positions.add(new Position(frontPosition.row(), frontPosition.col() + i));
      } else {
        positions.add(new Position(frontPosition.row() + i, frontPosition.col()));
      }
    }
    return List.copyOf(positions);
  }

  public Vehicle moveTo(Position newFrontPosition) {
    return new Vehicle(id, length, orientation, newFrontPosition);
  }
}
