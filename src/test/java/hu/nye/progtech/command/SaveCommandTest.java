package hu.nye.progtech.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.GamePhase;
import hu.nye.progtech.model.GameState;
import hu.nye.progtech.service.MapFileService;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.regex.Matcher;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SaveCommandTest {

  private final MapFileService mapFileService = new MapFileService();
  private final SaveCommand saveCommand = new SaveCommand(mapFileService);

  @Test
  @DisplayName("A save parancs csak fájlnévvel illeszkedik")
  void testMatchPattern() {
    assertNotNull(saveCommand.match("save palya.txt"));
    assertNotNull(saveCommand.match("save   mentes.txt"));
    assertNull(saveCommand.match("save"));
    assertNull(saveCommand.match("save   "));
    assertNull(saveCommand.match("print"));
  }

  @Test
  @DisplayName("A save parancs PLAYING és GAME_ENDED fázisban futtatható")
  void testAllowedPhases() {
    assertTrue(saveCommand.isApplicableInPhase(GamePhase.PLAYING));
    assertTrue(saveCommand.isApplicableInPhase(GamePhase.GAME_ENDED));
    assertFalse(saveCommand.isApplicableInPhase(GamePhase.EXITED));
  }

  @Test
  @DisplayName("A save parancs elmenti a táblát és visszaolvasható formátumot ír")
  void testApplySavesBoardToFile(@TempDir Path tempDir) throws IOException {
    Board originalBoard = mapFileService.createDefaultBoard();
    GameState state = new GameState(originalBoard);
    Path targetFile = tempDir.resolve("saved_map.txt");

    Matcher matcher = saveCommand.match("save " + targetFile);
    assertNotNull(matcher);
    saveCommand.apply(state, matcher);

    assertTrue(Files.exists(targetFile));
    try (BufferedReader reader = Files.newBufferedReader(targetFile, StandardCharsets.UTF_8)) {
      Board loadedBoard = mapFileService.readBoard(reader);
      assertEquals(originalBoard.getRows(), loadedBoard.getRows());
      assertEquals(originalBoard.getCols(), loadedBoard.getCols());
      assertEquals(originalBoard.getVehicles(), loadedBoard.getVehicles());
    }
  }

  @Test
  @DisplayName("Sikertelen mentés esetén nem omlik össze a program")
  void testApplyHandlesIoException(@TempDir Path tempDir) {
    Board board = mapFileService.createDefaultBoard();
    GameState state = new GameState(board);

    Matcher matcher = saveCommand.match("save " + tempDir);
    assertNotNull(matcher);
    saveCommand.apply(state, matcher);

    assertEquals(GamePhase.PLAYING, state.getPhase());
  }

  @Test
  @DisplayName("Érvénytelen fájlútvonal-karakter esetén sem omlik össze a program")
  void testApplyHandlesInvalidPathException() {
    Board board = mapFileService.createDefaultBoard();
    GameState state = new GameState(board);

    Matcher matcher = saveCommand.match("save bad\0name.txt");
    assertNotNull(matcher);
    saveCommand.apply(state, matcher);

    assertEquals(GamePhase.PLAYING, state.getPhase());
  }
}
