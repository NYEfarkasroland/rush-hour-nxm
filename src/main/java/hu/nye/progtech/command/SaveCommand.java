package hu.nye.progtech.command;

import hu.nye.progtech.model.GamePhase;
import hu.nye.progtech.model.GameState;
import hu.nye.progtech.service.MapFileService;
import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.EnumSet;
import java.util.regex.Matcher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Az aktuális játéktáblát szöveges fájlba mentő parancs.
 */
public class SaveCommand extends Command {

  private static final Logger LOGGER = LoggerFactory.getLogger(SaveCommand.class);

  private final MapFileService mapFileService;

  public SaveCommand(MapFileService mapFileService) {
    super("save", "^save\\s+(\\S+)$", EnumSet.of(GamePhase.PLAYING, GamePhase.GAME_ENDED));
    this.mapFileService = mapFileService;
  }

  @Override
  public void apply(GameState state, Matcher matcher) {
    String rawFileName = matcher.group(1);
    try {
      Path targetPath = resolveSavePath(rawFileName);
      if (targetPath.getParent() != null) {
        Files.createDirectories(targetPath.getParent());
      }
      try (Writer writer = Files.newBufferedWriter(targetPath, StandardCharsets.UTF_8)) {
        mapFileService.saveBoard(state.getBoard(), writer);
        System.out.println("Pálya elmentve: " + targetPath);
      }
    } catch (IOException | InvalidPathException e) {
      LOGGER.error("Hiba a pálya mentésekor ({}): {}", rawFileName, e.getMessage(), e);
      System.out.println("Hiba a pálya mentésekor: " + e.getMessage());
    }
  }

  private Path resolveSavePath(String fileName) {
    Path path = Path.of(fileName);
    return path.getParent() == null ? Path.of("saves").resolve(path) : path;
  }
}
