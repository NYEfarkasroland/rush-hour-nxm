package hu.nye.progtech.service;

/**
 * Egy végrehajtható járműlépést leíró immutábilis rekord.
 */
public record Move(String vehicleId, int steps) {

  public Move {
    if (vehicleId == null || vehicleId.isBlank()) {
      throw new IllegalArgumentException("A jármű azonosítója nem lehet üres!");
    }
    if (steps == 0) {
      throw new IllegalArgumentException("A lépésszám nem lehet nulla!");
    }
  }
}
