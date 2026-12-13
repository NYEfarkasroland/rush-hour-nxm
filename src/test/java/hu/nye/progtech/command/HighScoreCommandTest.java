package hu.nye.progtech.command;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.GameState;
import hu.nye.progtech.persistence.HighScoreRepository;
import hu.nye.progtech.persistence.PlayerScore;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Matcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class HighScoreCommandTest {

  @Mock
  private HighScoreRepository highScoreRepository;

  private HighScoreCommand highScoreCommand;
  private GameState state;

  @BeforeEach
  void setUp() {
    highScoreCommand = new HighScoreCommand(highScoreRepository);
    state = new GameState(new Board(6, 12));
  }

  @Test
  @DisplayName("match felismeri a highscore és high-score parancsokat")
  void testMatch() {
    assertNotNull(highScoreCommand.match("highscore"));
    assertNotNull(highScoreCommand.match("high-score"));
    assertNotNull(highScoreCommand.match("HIGHSCORE"));
    assertNull(highScoreCommand.match("highscore extra"));
  }

  @Test
  @DisplayName("apply üres ranglistánál tájékoztató üzenetet ír ki")
  void testApplyWithEmptyScores() {
    when(highScoreRepository.findAllSorted()).thenReturn(List.of());

    String output = captureApplyOutput("highscore");

    verify(highScoreRepository).findAllSorted();
    assertTrue(output.contains("Még nincs mentett győzelem"));
  }

  @Test
  @DisplayName("apply nem üres ranglistánál kiírja a helyezéseket")
  void testApplyWithScores() {
    when(highScoreRepository.findAllSorted())
        .thenReturn(List.of(new PlayerScore("Roland", 3), new PlayerScore("Anna", 1)));

    String output = captureApplyOutput("high-score");

    verify(highScoreRepository).findAllSorted();
    assertTrue(output.contains("1. Roland - 3 győzelem"));
    assertTrue(output.contains("2. Anna - 1 győzelem"));
  }

  @Test
  @DisplayName("apply adatbázis-hiba esetén nem omlik össze, hanem hibaüzenetet ír ki")
  void testApplyHandlesDatabaseError() {
    when(highScoreRepository.findAllSorted()).thenThrow(new IllegalStateException("DB hiba"));

    String output = captureApplyOutput("highscore");

    assertTrue(output.contains("A ranglista jelenleg nem elérhető"));
  }

  private String captureApplyOutput(String input) {
    PrintStream originalOut = System.out;
    ByteArrayOutputStream baos = new ByteArrayOutputStream();
    try (PrintStream capture = new PrintStream(baos, true, StandardCharsets.UTF_8)) {
      System.setOut(capture);
      Matcher matcher = highScoreCommand.match(input);
      highScoreCommand.apply(state, matcher);
    } finally {
      System.setOut(originalOut);
    }
    return baos.toString(StandardCharsets.UTF_8);
  }
}
