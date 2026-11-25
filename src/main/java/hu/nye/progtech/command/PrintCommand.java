package hu.nye.progtech.command;

import hu.nye.progtech.model.GamePhase;
import hu.nye.progtech.model.GameState;
import hu.nye.progtech.ui.BoardRenderer;
import java.util.EnumSet;
import java.util.regex.Matcher;

/**
 * A játéktábla aktuális állapotát megjelenítő parancs.
 */
public class PrintCommand extends Command {

  private final BoardRenderer boardRenderer;

  public PrintCommand(BoardRenderer boardRenderer) {
    super("print", "^print$", EnumSet.allOf(GamePhase.class));
    this.boardRenderer = boardRenderer;
  }

  @Override
  public void apply(GameState state, Matcher matcher) {
    System.out.print(boardRenderer.render(state.getBoard()));
  }
}
