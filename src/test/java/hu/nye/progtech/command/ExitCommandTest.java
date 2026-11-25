package hu.nye.progtech.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.GamePhase;
import hu.nye.progtech.model.GameState;
import java.util.regex.Matcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ExitCommandTest {

  private ExitCommand exitCommand;
  private GameState state;

  @BeforeEach
  void setUp() {
    exitCommand = new ExitCommand();
    state = new GameState(new Board(6, 6));
  }

  @Test
  @DisplayName("match metódus felismeri az exit és quit parancsokat")
  void testMatch() {
    assertNotNull(exitCommand.match("exit"));
    assertNotNull(exitCommand.match("EXIT"));
    assertNotNull(exitCommand.match("quit"));
    assertNull(exitCommand.match("exit now"));
  }

  @Test
  @DisplayName("apply metódus kilépési állapotba állítja a játékot")
  void testApply() {
    Matcher matcher = exitCommand.match("exit");
    exitCommand.apply(state, matcher);

    assertTrue(state.isExitRequested());
    assertEquals(GamePhase.EXITED, state.getPhase());
  }
}
