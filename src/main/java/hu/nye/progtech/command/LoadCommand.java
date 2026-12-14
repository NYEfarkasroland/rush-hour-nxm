package hu.nye.progtech.command;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.GamePhase;
import hu.nye.progtech.model.GameState;
import hu.nye.progtech.service.BoardService;
import hu.nye.progtech.service.MapFileService;
import hu.nye.progtech.ui.BoardRenderer;
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.regex.Matcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Elmentett játéktáblát szöveges fájlból visszatöltő parancs.
 */
public class LoadCommand extends Command {

  private static final Logger LOGGER = LoggerFactory.getLogger(LoadCommand.class);

  private final MapFileService mapFileService;
  private final BoardService boardService;
  private final BoardRenderer boardRenderer;

  public LoadCommand(
      MapFileService mapFileService,
      BoardService boardService,
      BoardRenderer boardRenderer) {
    super("load", "^load\\s+(\\S+)$", EnumSet.of(GamePhase.PLAYING, GamePhase.GAME_ENDED));
    this.mapFileService = mapFileService;
    this.boardService = boardService;
    this.boardRenderer = boardRenderer;
  }

  @Override
  public void apply(GameState state, Matcher matcher) {
    String rawFileName = matcher.group(1);
    try {
      Path sourcePath = resolveLoadPath(rawFileName);
      try (BufferedReader reader = Files.newBufferedReader(sourcePath, StandardCharsets.UTF_8)) {
        Board loadedBoard = mapFileService.readBoard(reader);
        state.setBoard(loadedBoard);
        boardService.setBoard(loadedBoard);
        state.setPhase(GamePhase.PLAYING);
        System.out.println("Pálya betöltve: " + sourcePath);
        System.out.print(boardRenderer.render(loadedBoard));
      }
    } catch (IOException | InvalidPathException e) {
      LOGGER.error("Hiba a pálya betöltésekor ({}): {}", rawFileName, e.getMessage(), e);
      System.out.println("Hiba a pálya betöltésekor: " + e.getMessage());
    }
  }

  private Path resolveLoadPath(String fileName) {
    Path path = Path.of(fileName);
    return path.getParent() == null ? Path.of("saves").resolve(path) : path;
  }
}
