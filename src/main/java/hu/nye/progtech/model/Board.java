package hu.nye.progtech.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A játéktáblát reprezentáló modell osztály.
 */
public class Board {

  public static final int DEFAULT_ROWS = 6;
  public static final int DEFAULT_COLS = 12;

  private final int rows;
  private final int cols;
  private final List<Vehicle> vehicles;
  private final Map<String, Exit> exits;
  private String exitedVehicleId;

  public Board() {
    this(DEFAULT_ROWS, DEFAULT_COLS);
  }

  public Board(int rows, int cols) {
    if (rows <= 0 || cols <= 0) {
      throw new IllegalArgumentException("A tábla mérete pozitív kell legyen!");
    }
    this.rows = rows;
    this.cols = cols;
    this.vehicles = new ArrayList<>();
    this.exits = new HashMap<>();
  }

  public boolean isInsideBoard(Position position) {
    return position.row() >= 0 && position.row() < rows
        && position.col() >= 0 && position.col() < cols;
  }

  public boolean isPositionOccupied(Position position) {
    return vehicles.stream()
        .anyMatch(vehicle -> vehicle.getOccupiedPositions().contains(position));
  }

  public boolean addVehicle(Vehicle vehicle) {
    if (findVehicle(vehicle.id()) != null) {
      return false;
    }
    for (Position pos : vehicle.getOccupiedPositions()) {
      if (!isInsideBoard(pos) || isPositionOccupied(pos)) {
        return false;
      }
    }
    vehicles.add(vehicle);
    registerDefaultExit(vehicle);
    return true;
  }

  private void registerDefaultExit(Vehicle vehicle) {
    if (vehicle.orientation() != Orientation.HORIZONTAL) {
      return;
    }
    if ("A".equals(vehicle.id())) {
      exits.put("A", new Exit("A", vehicle.frontPosition().row(), Exit.Side.RIGHT));
    } else if ("B".equals(vehicle.id())) {
      exits.put("B", new Exit("B", vehicle.frontPosition().row(), Exit.Side.LEFT));
    }
  }

  public Vehicle findVehicle(String vehicleId) {
    return vehicles.stream()
        .filter(v -> v.id().equals(vehicleId))
        .findFirst()
        .orElse(null);
  }

  private enum StepOutcome {
    BLOCKED,
    VALID,
    EXITED
  }

  public boolean moveVehicle(String vehicleId, int steps) {
    if (steps == 0 || exitedVehicleId != null) {
      return false;
    }

    Vehicle vehicle = findVehicle(vehicleId);
    if (vehicle == null) {
      return false;
    }

    int stepsDirection = steps > 0 ? 1 : -1;
    int totalSteps = Math.abs(steps);
    Position currentFront = vehicle.frontPosition();

    // Lépésenként csúsztatjuk a járművet, hogy akadályon ne tudjon átugrani
    for (int i = 0; i < totalSteps; i++) {
      Position newFront = nextFrontPosition(vehicle, currentFront, stepsDirection);
      StepOutcome outcome = evaluateStep(vehicle, vehicle.moveTo(newFront));
      if (outcome == StepOutcome.BLOCKED) {
        return false;
      }
      if (outcome == StepOutcome.EXITED) {
        vehicles.remove(vehicle);
        exitedVehicleId = vehicleId;
        return true;
      }
      currentFront = newFront;
    }

    int index = vehicles.indexOf(vehicle);
    vehicles.set(index, vehicle.moveTo(currentFront));
    return true;
  }

  private StepOutcome evaluateStep(Vehicle vehicle, Vehicle stepVehicle) {
    boolean exitedThisStep = false;
    for (Position pos : stepVehicle.getOccupiedPositions()) {
      if (isOccupiedByAnotherVehicle(pos, vehicle.id())) {
        return StepOutcome.BLOCKED;
      }
      if (!isInsideBoard(pos)) {
        if (!canExitThrough(vehicle, pos)) {
          return StepOutcome.BLOCKED;
        }
        exitedThisStep = true;
      }
    }
    return exitedThisStep ? StepOutcome.EXITED : StepOutcome.VALID;
  }

  private Position nextFrontPosition(Vehicle vehicle, Position currentFront, int stepsDirection) {
    if (vehicle.orientation() == Orientation.HORIZONTAL) {
      return new Position(currentFront.row(), currentFront.col() + stepsDirection);
    }
    return new Position(currentFront.row() + stepsDirection, currentFront.col());
  }

  private boolean canExitThrough(Vehicle vehicle, Position pos) {
    Exit exit = exits.get(vehicle.id());
    if (exit == null || pos.row() != exit.row()) {
      return false;
    }
    return exit.side() == Exit.Side.RIGHT ? pos.col() >= cols : pos.col() < 0;
  }

  private boolean isOccupiedByAnotherVehicle(Position pos, String vehicleId) {
    for (Vehicle v : vehicles) {
      if (v.id().equals(vehicleId)) {
        continue;
      }
      if (v.getOccupiedPositions().contains(pos)) {
        return true;
      }
    }
    return false;
  }

  public boolean isGameWon(String vehicleId) {
    return vehicleId != null && vehicleId.equals(exitedVehicleId);
  }

  public int getRows() {
    return rows;
  }

  public int getCols() {
    return cols;
  }

  public List<Vehicle> getVehicles() {
    return List.copyOf(vehicles);
  }

  public List<Exit> getExits() {
    return List.copyOf(exits.values());
  }
}
