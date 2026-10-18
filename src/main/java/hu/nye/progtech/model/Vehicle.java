package hu.nye.progtech.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Egy járművet (autót vagy kamiont) leíró modell osztály.
 */
public class Vehicle {

  private final String id;
  private final int length;
  private final Orientation orientation;
  private Position frontPosition;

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
    return positions;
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

  public void setFrontPosition(Position frontPosition) {
    this.frontPosition = frontPosition;
  }
}
