package hu.nye.progtech.ui;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Exit;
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
      char symbol = vehicle.id().charAt(0);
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

  private void appendRows(StringBuilder sb, Board board, char[][] grid) {
    int rows = board.getRows();
    int cols = board.getCols();
    for (int r = 0; r < rows; r++) {
      sb.append(String.format("%2d", r + 1));
      sb.append(hasExit(board, r, Exit.Side.LEFT) ? '<' : ' ');
      for (int c = 0; c < cols; c++) {
        if (c > 0) {
          sb.append(' ');
        }
        sb.append(grid[r][c]);
      }
      if (hasExit(board, r, Exit.Side.RIGHT)) {
        sb.append(" >");
      }
      sb.append("\n");
    }
  }

  private boolean hasExit(Board board, int row, Exit.Side side) {
    return board.getExits().stream()
        .anyMatch(exit -> exit.row() == row && exit.side() == side);
  }

  public String render(Board board) {
    int rows = board.getRows();
    int cols = board.getCols();
    char[][] grid = createEmptyBoard(rows, cols);
    placeVehicleOnGrid(board, grid);

    StringBuilder sb = new StringBuilder();
    appendHeader(sb, cols);
    appendRows(sb, board, grid);
    return sb.toString();
  }
}
