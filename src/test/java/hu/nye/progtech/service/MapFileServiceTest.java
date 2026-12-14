package hu.nye.progtech.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.io.StringWriter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MapFileServiceTest {

  private MapFileService service;

  @BeforeEach
  void setUp() {
    service = new MapFileService();
  }

  @Test
  @DisplayName("Az alapértelmezett pálya 6x12-es és tartalmazza a célautókat")
  void testCreateDefaultBoard() {
    Board board = service.createDefaultBoard();

    assertEquals(6, board.getRows());
    assertEquals(12, board.getCols());
    assertNotNull(board.findVehicle("A"));
    assertNotNull(board.findVehicle("B"));
    assertEquals(5, board.getVehicles().size());
  }

  @Test
  @DisplayName("Szöveges bemenet sikeres beolvasása táblává")
  void testReadBoardSuccessful() throws IOException {
    String input = """
        4 6
        A 2 HORIZONTAL 1 0
        1 2 VERTICAL 0 3
        """;

    BufferedReader reader = new BufferedReader(new StringReader(input));
    Board board = service.readBoard(reader);

    assertEquals(4, board.getRows());
    assertEquals(6, board.getCols());
    assertEquals(2, board.getVehicles().size());

    Vehicle carA = board.findVehicle("A");
    assertNotNull(carA);
    assertEquals(Orientation.HORIZONTAL, carA.orientation());
    assertEquals(new Position(1, 0), carA.frontPosition());
  }

  @Test
  @DisplayName("Üres bemenet esetén IOException kivételt dob")
  void testReadBoardEmptyThrowsException() {
    BufferedReader reader = new BufferedReader(new StringReader(""));
    assertThrows(IOException.class, () -> service.readBoard(reader));
  }

  @Test
  @DisplayName("Hibás formátumú vagy lelógó járműsor esetén IOException kivételt dob")
  void testReadBoardInvalidLinesThrowException() {
    BufferedReader badHeader = new BufferedReader(new StringReader("6\n"));
    BufferedReader nonNumericHeader = new BufferedReader(new StringReader("abc def\n"));
    BufferedReader zeroSizeHeader = new BufferedReader(new StringReader("0 12\n"));
    BufferedReader badFormat = new BufferedReader(new StringReader("6 6\nA 2 HORIZONTAL\n"));
    BufferedReader badOrientation = new BufferedReader(new StringReader("6 6\nA 2 DIAGONAL 1 1\n"));
    BufferedReader oneByOneVehicle = new BufferedReader(new StringReader("6 6\nA 1 HORIZONTAL 1 1\n"));
    BufferedReader outOfBounds = new BufferedReader(new StringReader("6 6\nA 3 HORIZONTAL 0 5\n"));

    assertThrows(IOException.class, () -> service.readBoard(badHeader));
    assertThrows(IOException.class, () -> service.readBoard(nonNumericHeader));
    assertThrows(IOException.class, () -> service.readBoard(zeroSizeHeader));
    assertThrows(IOException.class, () -> service.readBoard(badFormat));
    assertThrows(IOException.class, () -> service.readBoard(badOrientation));
    assertThrows(IOException.class, () -> service.readBoard(oneByOneVehicle));
    assertThrows(IOException.class, () -> service.readBoard(outOfBounds));
  }

  @Test
  @DisplayName("Függőleges céljármű (A vagy B) esetén IOException kivételt dob")
  void testReadBoardVerticalTargetVehicleThrowsException() {
    BufferedReader verticalA = new BufferedReader(new StringReader("6 6\nA 2 VERTICAL 1 1\n"));
    BufferedReader verticalB = new BufferedReader(new StringReader("6 6\nB 2 VERTICAL 1 1\n"));

    assertThrows(IOException.class, () -> service.readBoard(verticalA));
    assertThrows(IOException.class, () -> service.readBoard(verticalB));
  }

  @Test
  @DisplayName("Létező resource fájl (map.txt) sikeres betöltése")
  void testLoadMapFromResourceExisting() {
    Board board = service.loadMapFromResource("map.txt");

    assertEquals(6, board.getRows());
    assertEquals(12, board.getCols());
    assertNotNull(board.findVehicle("A"));
    assertNotNull(board.findVehicle("B"));
  }

  @Test
  @DisplayName("Nem létező fájl esetén a default pályát adja vissza (biztonsági mentőöv)")
  void testLoadMapFromResourceNonExistingFallsBackToDefault() {
    Board board = service.loadMapFromResource("nem_letezo_fajl.txt");

    assertEquals(6, board.getRows());
    assertEquals(12, board.getCols());
    assertNotNull(board.findVehicle("A"));
    assertEquals(5, board.getVehicles().size());
  }

  @Test
  @DisplayName("Pálya mentése és visszatöltése (oda-vissza teszt)")
  void testSaveAndReloadBoard() throws IOException {
    Board original = new Board(5, 8);
    original.addVehicle(new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(1, 1)));
    original.addVehicle(new Vehicle("2", 3, Orientation.VERTICAL, new Position(0, 4)));

    StringWriter writer = new StringWriter();
    service.saveBoard(original, writer);

    String savedText = writer.toString();
    BufferedReader reader = new BufferedReader(new StringReader(savedText));
    Board reloaded = service.readBoard(reader);

    assertEquals(original.getRows(), reloaded.getRows());
    assertEquals(original.getCols(), reloaded.getCols());
    assertEquals(original.getVehicles().size(), reloaded.getVehicles().size());
    assertEquals(original.findVehicle("A").frontPosition(),
        reloaded.findVehicle("A").frontPosition());
  }
}
