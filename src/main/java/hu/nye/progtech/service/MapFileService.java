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
import java.util.Locale;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A játéktábla fájlból való beolvasásáért és mentéséért felelős szolgáltatás.
 */
public class MapFileService {

  private static final Logger LOGGER = LoggerFactory.getLogger(MapFileService.class);

  public Board createDefaultBoard() {
    Board board = new Board();
    board.addVehicle(new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(1, 0)));
    board.addVehicle(new Vehicle("B", 2, Orientation.HORIZONTAL, new Position(2, 10)));
    board.addVehicle(new Vehicle("1", 3, Orientation.VERTICAL, new Position(0, 4)));
    board.addVehicle(new Vehicle("2", 2, Orientation.VERTICAL, new Position(1, 7)));
    board.addVehicle(new Vehicle("3", 3, Orientation.HORIZONTAL, new Position(4, 3)));
    return board;
  }

  public Board readBoard(BufferedReader reader) throws IOException {
    String firstLine = reader.readLine();
    if (firstLine == null || firstLine.isBlank()) {
      throw new IOException("Üres a pályaleíró bemenet!");
    }

    String[] sizeParts = firstLine.trim().split("\\s+");
    if (sizeParts.length != 2) {
      throw new IOException("Hibás táblaméret: " + firstLine);
    }
    Board board;
    try {
      board = new Board(Integer.parseInt(sizeParts[0]), Integer.parseInt(sizeParts[1]));
    } catch (IllegalArgumentException e) {
      throw new IOException("Hibás táblaméret: " + firstLine, e);
    }

    String line;
    while ((line = reader.readLine()) != null) {
      String trimmed = line.trim();
      if (trimmed.isEmpty()) {
        continue;
      }
      Vehicle vehicle = parseVehicleLine(trimmed);
      if (!board.addVehicle(vehicle)) {
        throw new IOException("Érvénytelen vagy ütköző járműpozíció: " + trimmed);
      }
    }

    return board;
  }

  private Vehicle parseVehicleLine(String line) throws IOException {
    String[] parts = line.split("\\s+");
    if (parts.length != 5) {
      throw new IOException("Hibás pályasor: " + line);
    }
    try {
      String id = parts[0].toUpperCase(Locale.ROOT);
      Orientation orientation = Orientation.valueOf(parts[2]);
      if (("A".equals(id) || "B".equals(id)) && orientation == Orientation.VERTICAL) {
        throw new IOException("A céljárművek (A, B) csak vízszintesek lehetnek: " + line);
      }
      return new Vehicle(
          id,
          Integer.parseInt(parts[1]),
          orientation,
          new Position(Integer.parseInt(parts[3]), Integer.parseInt(parts[4])));
    } catch (IllegalArgumentException e) {
      throw new IOException("Hibás járműadat a pályasorban: " + line, e);
    }
  }

  public Board loadMapFromResource(String resourceName) {
    try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourceName)) {
      if (is == null) {
        LOGGER.warn("A pályafájl nem található ({}), alapértelmezett pálya betöltése.",
            resourceName);
        return createDefaultBoard();
      }
      try (BufferedReader reader = new BufferedReader(
          new InputStreamReader(is, StandardCharsets.UTF_8))) {
        return readBoard(reader);
      }
    } catch (Exception e) {
      LOGGER.warn("Hiba a pályafájl ({}) beolvasásakor, alapértelmezett pálya betöltése: {}",
          resourceName, e.getMessage());
      return createDefaultBoard();
    }
  }

  public void saveBoard(Board board, Writer writer) throws IOException {
    writer.write(board.getRows() + " " + board.getCols() + "\n");
    // Minden jármű adatait külön sorba mentjük
    for (Vehicle v : board.getVehicles()) {
      Position front = v.frontPosition();
      writer.write(v.id() + " " + v.length() + " " + v.orientation()
          + " " + front.row() + " " + front.col() + "\n");
    }
    writer.flush();
  }
}
