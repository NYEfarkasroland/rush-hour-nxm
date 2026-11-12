package hu.nye.progtech.command;

import hu.nye.progtech.model.GamePhase;
import java.util.List;
import java.util.regex.Matcher;

/**
 * A parancsokat tároló és kereső osztály.
 */
public class CommandRegistry {

  private final List<Command> commands;

  public CommandRegistry(List<Command> commands) {
    this.commands = commands;
  }

  public MatchedResult findMatchingCommand(String input, GamePhase phase) {
    if (input == null || phase == null) {
      return null;
    }

    // Fázis és szövegminta alapján megkeressük az első passzoló parancsot
    for (Command cmd : commands) {
      if (!cmd.isApplicableInPhase(phase)) {
        continue;
      }
      Matcher matcher = cmd.match(input);
      if (matcher != null) {
        return new MatchedResult(cmd, matcher);
      }
    }
    return null;
  }

  /**
   * Egyező parancs és a hozzá tartozó illeszkedési eredmény.
   */
  public record MatchedResult(Command command, Matcher matcher) {}
}
