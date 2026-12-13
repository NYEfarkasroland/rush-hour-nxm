package hu.nye.progtech.service;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import java.util.ArrayList;
import java.util.List;

/**
 * A játéktáblán végzett műveleteket felügyelő szolgáltatás osztály (üzleti logika).
 */
public class BoardService {

  private Board board;

  public BoardService(Board board) {
    this.board = board;
  }

  public Board getBoard() {
    return board;
  }

  public void setBoard(Board board) {
    this.board = board;
  }

  public boolean moveVehicle(String vehicleId, int steps) {
    return board.moveVehicle(vehicleId, steps);
  }

  public boolean isGameWon(String vehicleId) {
    return board.isGameWon(vehicleId);
  }

  public boolean hasAnyValidMove() {
    for (Vehicle vehicle : board.getVehicles()) {
      if (!getValidSteps(vehicle.id()).isEmpty()) {
        return true;
      }
    }
    return false;
  }

  public List<Integer> getValidSteps(String vehicleId) {
    if (board.isGameWon("A") || board.isGameWon("B")) {
      return List.of();
    }
    Vehicle vehicle = board.findVehicle(vehicleId);
    if (vehicle == null) {
      return List.of();
    }

    int maxSpan = vehicle.orientation() == Orientation.HORIZONTAL
        ? board.getCols()
        : board.getRows();
    List<Integer> validSteps = new ArrayList<>();
    collectStepsInDirection(vehicle, -1, maxSpan, validSteps);
    collectStepsInDirection(vehicle, 1, maxSpan, validSteps);
    return List.copyOf(validSteps);
  }

  private void collectStepsInDirection(
      Vehicle vehicle, int direction, int maxSpan, List<Integer> validSteps) {
    // Próbamásolaton növeljük a távolságot, így az első ütközésnél megállhatunk
    for (int distance = 1; distance <= maxSpan; distance++) {
      int steps = direction * distance;
      Board probe = copyBoard();
      boolean moved = probe.moveVehicle(vehicle.id(), steps);
      if (moved) {
        validSteps.add(steps);
      }
      if (!moved || probe.isGameWon(vehicle.id())) {
        break;
      }
    }
  }

  private Board copyBoard() {
    Board copy = new Board(board.getRows(), board.getCols());
    for (Vehicle vehicle : board.getVehicles()) {
      copy.addVehicle(vehicle);
    }
    return copy;
  }
}
