package hu.nye.progtech.service;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;

/**
 * A játéktábla fájlból való beolvasásáért és mentéséért felelős szolgáltatás.
 */
public class MapFileService {

  // Alapértelmezett beégetett pálya, ha nincs meg a fájl
  public Board createDefaultBoard() {
    Board board = new Board();
    board.addVehicle(new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(1, 0)));
    board.addVehicle(new Vehicle("B", 2, Orientation.HORIZONTAL, new Position(2, 10)));
    board.addVehicle(new Vehicle("1", 3, Orientation.VERTICAL, new Position(0, 4)));
    board.addVehicle(new Vehicle("2", 2, Orientation.VERTICAL, new Position(1, 7)));
    board.addVehicle(new Vehicle("3", 3, Orientation.HORIZONTAL, new Position(4, 3)));
    return board;
  }

  // Pálya beolvasása bármilyen szöveges forrásból (fájl vagy tesztszöveg)
  public Board readBoard(BufferedReader reader) throws IOException {
    String firstLine = reader.readLine();
    if (firstLine == null) {
      throw new IOException("Üres a pályaleíró bemenet!");
    }

    // 1. Az első sor a tábla méretét tartalmazza: sorok és oszlopok száma
    String[] sizeParts = firstLine.trim().split("\\s+");
    int rows = Integer.parseInt(sizeParts[0]);
    int cols = Integer.parseInt(sizeParts[1]);
    Board board = new Board(rows, cols);

    // 2. A járművek sorainak beolvasása sorról sorra
    String line;
    while ((line = reader.readLine()) != null) {
      String trimmed = line.trim();
      if (trimmed.isEmpty()) {
        continue;
      }
      String[] parts = trimmed.split("\\s+");
      String id = parts[0];
      int length = Integer.parseInt(parts[1]);
      Orientation orientation = Orientation.valueOf(parts[2]);
      int row = Integer.parseInt(parts[3]);
      int col = Integer.parseInt(parts[4]);

      board.addVehicle(new Vehicle(id, length, orientation, new Position(row, col)));
    }

    return board;
  }

  public Board loadMapFromResource(String resourceName) {
    try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourceName)) {
      if (is == null) {
        return createDefaultBoard();
      }
      try (BufferedReader reader = new BufferedReader(
          new InputStreamReader(is, StandardCharsets.UTF_8))) {
        return readBoard(reader);
      }
    } catch (Exception e) {
      return createDefaultBoard();
    }
  }

  // Pálya elmentése szöveges formátumban
  public void saveBoard(Board board, Writer writer) throws IOException {
    writer.write(board.getRows() + " " + board.getCols() + "\n");
    // Minden jármű adatait külön sorba mentjük
    for (Vehicle v : board.getVehicles()) {
      Position front = v.getFrontPosition();
      writer.write(v.getId() + " " + v.getLength() + " " + v.getOrientation()
          + " " + front.row() + " " + front.col() + "\n");
    }
    writer.flush();
  }
}
