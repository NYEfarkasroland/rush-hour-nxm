package hu.nye.progtech.command;

import hu.nye.progtech.model.GamePhase;
import hu.nye.progtech.model.GameState;
import java.util.EnumSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A felhasználói parancsok absztrakt ősosztálya (Command minta).
 */
public abstract class Command {

  private final String name;
  private final Pattern pattern;
  private final Set<GamePhase> allowedPhases;

  protected Command(String name, String regex, Set<GamePhase> allowedPhases) {
    this.name = name;
    this.pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
    this.allowedPhases = EnumSet.copyOf(allowedPhases);
  }

  public Matcher match(String input) {
    Matcher matcher = pattern.matcher(input.trim());
    return matcher.matches() ? matcher : null;
  }

  public boolean isApplicableInPhase(GamePhase phase) {
    return allowedPhases.contains(phase);
  }

  public abstract void apply(GameState state, Matcher matcher);

  public String getName() {
    return name;
  }
}
