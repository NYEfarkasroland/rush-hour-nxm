package hu.nye.progtech.model;

import java.util.ArrayList;
import java.util.List;

/**
 * A játéktáblát reprezentáló modell osztály.
 */
public class Board {

  public static final int DEFAULT_ROWS = 6;
  public static final int DEFAULT_COLS = 12;

  private final int rows;
  private final int cols;
  private final List<Vehicle> vehicles;

  public Board() {
    this(DEFAULT_ROWS, DEFAULT_COLS);
  }

  public Board(int rows, int cols) {
    this.rows = rows;
    this.cols = cols;
    this.vehicles = new ArrayList<>();
  }

  public boolean isInsideBoard(Position position) {
    return position.row() >= 0 && position.row() < rows
        && position.col() >= 0 && position.col() < cols;
  }

  public boolean isPositionOccupied(Position position) {
    for (Vehicle vehicle : vehicles) {
      if (vehicle.getOccupiedPositions().contains(position)) {
        return true;
      }
    }
    return false;
  }

  public boolean addVehicle(Vehicle vehicle) {
    for (Position pos : vehicle.getOccupiedPositions()) {
      if (!isInsideBoard(pos) || isPositionOccupied(pos)) {
        return false;
      }
    }
    vehicles.add(vehicle);
    return true;
  }

  public Vehicle findVehicle(String vehicleId) {
    for (Vehicle vehicle : vehicles) {
      if (vehicle.getId().equals(vehicleId)) {
        return vehicle;
      }
    }
    return null;
  }

  public boolean moveVehicle(String vehicleId, int steps) {
    if (steps == 0) {
      return false;
    }

    Vehicle vehicle = findVehicle(vehicleId);
    if (vehicle == null) {
      return false;
    }

    int stepsDirection = steps > 0 ? 1 : -1;
    int totalSteps = Math.abs(steps);
    Position currentFront = vehicle.getFrontPosition();

    for (int i = 0; i < totalSteps; i++) {
      Position newFront;
      if (vehicle.getOrientation() == Orientation.HORIZONTAL) {
        newFront = new Position(currentFront.row(), currentFront.col() + stepsDirection);
      } else {
        newFront = new Position(currentFront.row() + stepsDirection, currentFront.col());
      }
      Vehicle stepVehicle = new Vehicle(
          vehicle.getId(), vehicle.getLength(), vehicle.getOrientation(), newFront);

      for (Position pos : stepVehicle.getOccupiedPositions()) {
        if (!isInsideBoard(pos) || isOccupiedByAnotherVehicle(pos, vehicleId)) {
          return false;
        }
      }
      currentFront = newFront;
    }

    vehicle.setFrontPosition(currentFront);
    return true;
  }


  private boolean isOccupiedByAnotherVehicle(Position pos, String vehicleId) {
    for (Vehicle v : vehicles) {
      if (v.getId().equals(vehicleId)) {
        continue;
      }
      if (v.getOccupiedPositions().contains(pos)) {
        return true;
      }
    }
    return false;
  }

  // Ellenőrzi, hogy a megadott azonosítójú céljármű elérte-e a kijáratot
  public boolean isGameWon(String vehicleId) {
    Vehicle vehicle = findVehicle(vehicleId);
    if (vehicle == null) {
      return false;
    }

    for (Position pos : vehicle.getOccupiedPositions()) {
      if (isExitReached(vehicleId, pos)) {
        return true;
      }
    }
    return false;
  }

  private boolean isExitReached(String vehicleId, Position pos) {
    // A humán játékos az 'A' járművel a jobb szélen nyer
    if ("A".equals(vehicleId)) {
      return pos.col() == cols - 1;
    }
    // A gép a 'B' járművel a bal szélen nyer
    if ("B".equals(vehicleId)) {
      return pos.col() == 0;
    }
    return false;
  }

  public int getRows() {
    return rows;
  }

  public int getCols() {
    return cols;
  }

  public List<Vehicle> getVehicles() {
    return vehicles;
  }
}