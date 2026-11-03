package hu.nye.progtech;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.service.MapFileService;
import hu.nye.progtech.ui.BoardRenderer;

/**
 * A Rush Hour alkalmazás belépési pontja.
 */
public class Main {

  public static void main(String[] args) {
    MapFileService mapFileService = new MapFileService();
    Board board = mapFileService.loadMapFromResource("map.txt");
    BoardRenderer boardRenderer = new BoardRenderer();
    System.out.println("Rush Hour NxM betöltve a map.txt fájlból:\n");
    System.out.print(boardRenderer.render(board));
  }
}
