package hu.nye.progtech.service;

import hu.nye.progtech.model.Board;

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

  // Jármű csúsztatása az aktuális táblán
  public boolean moveVehicle(String vehicleId, int steps) {
    return board.moveVehicle(vehicleId, steps);
  }

  // Megvizsgálja, hogy a megadott jármű elérte-e a kijáratot (győzelem)
  public boolean isGameWon(String vehicleId) {
    return board.isGameWon(vehicleId);
  }
}
