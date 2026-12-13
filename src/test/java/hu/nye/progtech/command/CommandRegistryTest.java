package hu.nye.progtech.command;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import hu.nye.progtech.command.CommandRegistry.MatchedResult;
import hu.nye.progtech.model.GamePhase;
import hu.nye.progtech.model.GameState;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CommandRegistryTest {

  private static class DummyCommand extends Command {

    DummyCommand(String name, String regex, Set<GamePhase> allowedPhases) {
      super(name, regex, allowedPhases);
    }

    @Override
    public void apply(GameState state, Matcher matcher) {
      // Dummy implementation
    }
  }

  private Command playCommand;
  private Command endCommand;
  private CommandRegistry registry;

  @BeforeEach
  void setUp() {
    playCommand = new DummyCommand("play", "^play\\s+(\\w+)$", Set.of(GamePhase.PLAYING));
    endCommand = new DummyCommand("end", "^end$", Set.of(GamePhase.GAME_ENDED));
    registry = new CommandRegistry(List.of(playCommand, endCommand));
  }

  @Test
  @DisplayName("Érvényes parancs és fázis esetén visszaadja a parancsot és a Matcher-t")
  void testFindMatchingCommandSuccess() {
    MatchedResult result = registry.findMatchingCommand("play hero", GamePhase.PLAYING);

    assertNotNull(result);
    assertEquals(playCommand, result.command());
    assertEquals("hero", result.matcher().group(1));
  }

  @Test
  @DisplayName("Másik fázisban nem engedélyezett parancsot átugorja")
  void testFindMatchingCommandWrongPhase() {
    MatchedResult wrongPhase = registry.findMatchingCommand("play hero", GamePhase.GAME_ENDED);
    MatchedResult allowedSecond = registry.findMatchingCommand("end", GamePhase.GAME_ENDED);

    assertNull(wrongPhase);
    assertNotNull(allowedSecond);
    assertEquals(endCommand, allowedSecond.command());
  }

  @Test
  @DisplayName("Ismeretlen vagy null bemenetre null-t ad vissza")
  void testFindMatchingCommandUnknownOrNull() {
    assertNull(registry.findMatchingCommand("unknown", GamePhase.PLAYING));
    assertNull(registry.findMatchingCommand(null, GamePhase.PLAYING));
    assertNull(registry.findMatchingCommand("play hero", null));
  }
}
