package hu.nye.progtech.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.GamePhase;
import hu.nye.progtech.model.GameState;
import java.util.Set;
import java.util.regex.Matcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CommandTest {

  private static class DummyCommand extends Command {
    private boolean applied = false;

    DummyCommand() {
      super("dummy", "^dummy\\s+(\\w+)$", Set.of(GamePhase.PLAYING));
    }

    @Override
    public void apply(GameState state, Matcher matcher) {
      applied = true;
    }
  }

  private DummyCommand command;
  private GameState state;

  @BeforeEach
  void setUp() {
    command = new DummyCommand();
    state = new GameState(new Board(6, 6));
  }

  @Test
  @DisplayName("match metódus felismeri az érvényes parancsot és kiszűri az érvénytelent")
  void testMatch() {
    Matcher match = command.match("dummy hello");
    assertNotNull(match);
    assertEquals("hello", match.group(1));

    assertNull(command.match("unknown"));
    assertNull(command.match("dummy"));
  }

  @Test
  @DisplayName("isApplicableInPhase ellenőrzi a megengedett fázisokat")
  void testIsApplicableInPhase() {
    assertTrue(command.isApplicableInPhase(GamePhase.PLAYING));
    assertFalse(command.isApplicableInPhase(GamePhase.GAME_ENDED));
    assertFalse(command.isApplicableInPhase(GamePhase.EXITED));
  }

  @Test
  @DisplayName("apply metódus lefut a játékon")
  void testApply() {
    Matcher match = command.match("dummy test");
    assertNotNull(match);
    command.apply(state, match);
    assertTrue(command.applied);
    assertEquals("dummy", command.getName());
  }
}
