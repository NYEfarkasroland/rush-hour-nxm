package hu.nye.progtech.service;

import hu.nye.progtech.model.Vehicle;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;

/**
 * Véletlenszerű érvényes lépést választó gépi játékos.
 */
public class RandomAiPlayer implements Player {

  private final Random random;

  public RandomAiPlayer(Random random) {
    this.random = Objects.requireNonNull(random, "A Random példány nem lehet null!");
  }

  private record VehicleMoves(String vehicleId, List<Integer> steps) {
  }

  @Override
  public Optional<Move> chooseMove(BoardService boardService) {
    List<VehicleMoves> candidates = new ArrayList<>();
    for (Vehicle vehicle : boardService.getBoard().getVehicles()) {
      List<Integer> validSteps = boardService.getValidSteps(vehicle.id());
      if (!validSteps.isEmpty()) {
        candidates.add(new VehicleMoves(vehicle.id(), validSteps));
      }
    }

    // Ha egyetlen jármű sem tud lépni, azonnal megállunk végtelen ciklus nélkül
    if (candidates.isEmpty()) {
      return Optional.empty();
    }

    VehicleMoves chosenVehicle = candidates.get(random.nextInt(candidates.size()));
    int chosenSteps = chosenVehicle.steps().get(random.nextInt(chosenVehicle.steps().size()));
    return Optional.of(new Move(chosenVehicle.vehicleId(), chosenSteps));
  }
}
