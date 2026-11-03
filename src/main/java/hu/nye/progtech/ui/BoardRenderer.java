package hu.nye.progtech.ui;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;

/**
 * A játéktábla szöveges megjelenítéséért felelős osztály.
 */
public class BoardRenderer {

  private static final char EMPTY_CELL = '.';

  private char[][] createEmptyBoard(int rows, int cols) {
    char[][] grid = new char[rows][cols];
    for (int r = 0; r < rows; r++) {
      for (int c = 0; c < cols; c++) {
        grid[r][c] = EMPTY_CELL;
      }
    }
    return grid;
  }

  private void placeVehicleOnGrid(Board board, char[][] grid) {
    for (Vehicle vehicle : board.getVehicles()) {
      char symbol = vehicle.getId().charAt(0);
      for (Position pos : vehicle.getOccupiedPositions()) {
        grid[pos.row()][pos.col()] = symbol;
      }
    }
  }

  private void appendHeader(StringBuilder sb, int cols) {
    sb.append("  ");
    for (int c = 0; c < cols; c++) {
      char colLabel = (char) ('a' + c);
      sb.append(' ').append(colLabel);
    }
    sb.append("\n");
  }

  private void appendRows(StringBuilder sb, char[][] grid, int rows, int cols) {
    for (int r = 0; r < rows; r++) {
      sb.append(String.format("%2d", r + 1));
      for (int c = 0; c < cols; c++) {
        sb.append(' ').append(grid[r][c]);
      }
      sb.append("\n");
    }
  }

  public String render(Board board) {
    int rows = board.getRows();
    int cols = board.getCols();
    char[][] grid = createEmptyBoard(rows, cols);
    placeVehicleOnGrid(board, grid);

    StringBuilder sb = new StringBuilder();
    appendHeader(sb, cols);
    appendRows(sb, grid, rows, cols);
    return sb.toString();
  }
}