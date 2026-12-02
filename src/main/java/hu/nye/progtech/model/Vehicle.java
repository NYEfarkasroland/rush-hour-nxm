package hu.nye.progtech.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Egy járművet (autót vagy kamiont) leíró immutábilis modell osztály.
 */
public final class Vehicle {

  private final String id;
  private final int length;
  private final Orientation orientation;
  private final Position frontPosition;

  public Vehicle(String id, int length, Orientation orientation, Position frontPosition) {
    this.id = id;
    this.length = length;
    this.orientation = orientation;
    this.frontPosition = frontPosition;
  }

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

  public String getId() {
    return id;
  }

  public int getLength() {
    return length;
  }

  public Orientation getOrientation() {
    return orientation;
  }

  public Position getFrontPosition() {
    return frontPosition;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (!(o instanceof Vehicle other)) {
      return false;
    }
    return length == other.length
        && Objects.equals(id, other.id)
        && orientation == other.orientation
        && Objects.equals(frontPosition, other.frontPosition);
  }

  @Override
  public int hashCode() {
    return Objects.hash(id, length, orientation, frontPosition);
  }

  @Override
  public String toString() {
    return "Vehicle{id='" + id + "', length=" + length
        + ", orientation=" + orientation + ", frontPosition=" + frontPosition + "}";
  }
}
