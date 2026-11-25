package hu.nye.progtech.command;

import hu.nye.progtech.model.GamePhase;
import hu.nye.progtech.model.GameState;
import java.util.EnumSet;
import java.util.regex.Matcher;

/**
 * A játékból való kilépést végrehajtó parancs.
 */
public class ExitCommand extends Command {

  public ExitCommand() {
    super("exit", "^(exit|quit)$", EnumSet.allOf(GamePhase.class));
  }

  @Override
  public void apply(GameState state, Matcher matcher) {
    state.setExitRequested(true);
    state.setPhase(GamePhase.EXITED);
  }
}
