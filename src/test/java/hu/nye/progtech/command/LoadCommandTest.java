package hu.nye.progtech.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.GamePhase;
import hu.nye.progtech.model.GameState;
import hu.nye.progtech.service.BoardService;
import hu.nye.progtech.service.MapFileService;
import hu.nye.progtech.ui.BoardRenderer;
import java.nio.file.Path;
import java.util.regex.Matcher;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LoadCommandTest {

  private final MapFileService mapFileService = new MapFileService();
  private final BoardRenderer boardRenderer = new BoardRenderer();

  @Test
  @DisplayName("A load parancs csak fájlnévvel illeszkedik")
  void testMatchPattern() {
    BoardService boardService = new BoardService(mapFileService.createDefaultBoard());
    LoadCommand loadCommand = new LoadCommand(mapFileService, boardService, boardRenderer);

    assertNotNull(loadCommand.match("load palya.txt"));
    assertNotNull(loadCommand.match("load   mentes.txt"));
    assertNull(loadCommand.match("load"));
    assertNull(loadCommand.match("load   "));
    assertNull(loadCommand.match("print"));
  }

  @Test
  @DisplayName("A load parancs PLAYING és GAME_ENDED fázisban futtatható")
  void testAllowedPhases() {
    BoardService boardService = new BoardService(mapFileService.createDefaultBoard());
    LoadCommand loadCommand = new LoadCommand(mapFileService, boardService, boardRenderer);

    assertTrue(loadCommand.isApplicableInPhase(GamePhase.PLAYING));
    assertTrue(loadCommand.isApplicableInPhase(GamePhase.GAME_ENDED));
    assertFalse(loadCommand.isApplicableInPhase(GamePhase.EXITED));
  }

  @Test
  @DisplayName("Elmentett tábla betöltése pontosan visszaállítja a korábbi állást (save-load kör)")
  void givenSavedBoard_whenLoadApplied_thenRestoresIdenticalBoard(@TempDir Path tempDir) {
    Board savedBoard = mapFileService.createDefaultBoard();
    assertTrue(savedBoard.moveVehicle("A", 2));
    Path savedFile = tempDir.resolve("roundtrip.txt");

    SaveCommand saveCommand = new SaveCommand(mapFileService);
    GameState saveState = new GameState(savedBoard);
    Matcher saveMatcher = saveCommand.match("save " + savedFile);
    assertNotNull(saveMatcher);
    saveCommand.apply(saveState, saveMatcher);

    Board otherBoard = new Board(4, 4);
    BoardService boardService = new BoardService(otherBoard);
    GameState loadState = new GameState(otherBoard);
    loadState.setPhase(GamePhase.GAME_ENDED);
    LoadCommand loadCommand = new LoadCommand(mapFileService, boardService, boardRenderer);

    Matcher loadMatcher = loadCommand.match("load " + savedFile);
    assertNotNull(loadMatcher);
    loadCommand.apply(loadState, loadMatcher);

    assertEquals(GamePhase.PLAYING, loadState.getPhase());
    assertEquals(savedBoard.getRows(), loadState.getBoard().getRows());
    assertEquals(savedBoard.getCols(), loadState.getBoard().getCols());
    assertEquals(savedBoard.getVehicles(), loadState.getBoard().getVehicles());
    assertEquals(savedBoard.getVehicles(), boardService.getBoard().getVehicles());
  }

  @Test
  @DisplayName("Nem létező fájl betöltésekor nem omlik össze és megtartja a jelenlegi táblát")
  void testApplyHandlesMissingFile(@TempDir Path tempDir) {
    Board originalBoard = mapFileService.createDefaultBoard();
    BoardService boardService = new BoardService(originalBoard);
    GameState state = new GameState(originalBoard);
    LoadCommand loadCommand = new LoadCommand(mapFileService, boardService, boardRenderer);

    Matcher matcher = loadCommand.match("load " + tempDir.resolve("missing.txt"));
    assertNotNull(matcher);
    loadCommand.apply(state, matcher);

    assertEquals(originalBoard, state.getBoard());
    assertEquals(originalBoard, boardService.getBoard());
  }

  @Test
  @DisplayName("Érvénytelen fájlútvonal-karakter esetén sem omlik össze a program")
  void testApplyHandlesInvalidPathException() {
    Board originalBoard = mapFileService.createDefaultBoard();
    BoardService boardService = new BoardService(originalBoard);
    GameState state = new GameState(originalBoard);
    LoadCommand loadCommand = new LoadCommand(mapFileService, boardService, boardRenderer);

    Matcher matcher = loadCommand.match("load bad\0name.txt");
    assertNotNull(matcher);
    loadCommand.apply(state, matcher);

    assertEquals(originalBoard, state.getBoard());
    assertEquals(originalBoard, boardService.getBoard());
  }
}