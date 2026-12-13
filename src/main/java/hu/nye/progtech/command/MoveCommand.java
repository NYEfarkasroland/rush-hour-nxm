package hu.nye.progtech.command;

import hu.nye.progtech.model.GamePhase;
import hu.nye.progtech.model.GameState;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.service.BoardService;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;

/**
 * Egy jármű elcsúsztatását végrehajtó parancs (pl. "A right 2").
 */
public class MoveCommand extends Command {

  private final BoardService boardService;

  public MoveCommand(BoardService boardService) {
    super(
        "move",
        "^([A-Za-z0-9]+)\\s+(left|right|up|down)\\s+(\\d+)$",
        Set.of(GamePhase.PLAYING));
    this.boardService = boardService;
  }

  @Override
  public void apply(GameState state, Matcher matcher) {
    state.setLastMoveSuccessful(false);
    String vehicleId = matcher.group(1).toUpperCase(Locale.ROOT);
    String direction = matcher.group(2).toLowerCase(Locale.ROOT);
    int steps = parsePositiveSteps(matcher.group(3));
    if (steps <= 0) {
      System.out.println("Hiba: A lépésszám pozitív egész szám kell legyen!");
      return;
    }

    Vehicle vehicle = boardService.getBoard().findVehicle(vehicleId);
    if (vehicle == null) {
      System.out.println("Hiba: Nincs ilyen jármű a táblán: " + vehicleId);
      return;
    }

    // Ellenőrizzük, hogy a kért irány megfelel-e a jármű tájolásának
    if (!isValidDirection(vehicle.orientation(), direction)) {
      System.out.println("Hiba: Ez a jármű nem mozoghat '" + direction + "' irányba!");
      return;
    }

    int signedSteps = toSignedSteps(direction, steps);
    boolean moved = boardService.moveVehicle(vehicleId, signedSteps);
    if (!moved) {
      System.out.println("Hiba: Érvénytelen lépés (ütközés vagy pályahatár)!");
      return;
    }

    state.setLastMoveSuccessful(true);
  }

  private int parsePositiveSteps(String rawSteps) {
    try {
      int steps = Integer.parseInt(rawSteps);
      return steps > 0 ? steps : -1;
    } catch (NumberFormatException e) {
      return -1;
    }
  }

  private boolean isValidDirection(Orientation orientation, String direction) {
    if (orientation == Orientation.HORIZONTAL) {
      return "left".equals(direction) || "right".equals(direction);
    }
    return "up".equals(direction) || "down".equals(direction);
  }

  private int toSignedSteps(String direction, int steps) {
    if ("left".equals(direction) || "up".equals(direction)) {
      return -steps;
    }
    return steps;
  }
}
