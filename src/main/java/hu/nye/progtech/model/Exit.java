package hu.nye.progtech.model;

/**
 * Egy céljárműhöz tartozó kijáratot (sor és oldal) leíró record.
 */
public record Exit(String vehicleId, int row, Side side) {

  /**
   * A tábla azon oldala, ahol a kijárat található.
   */
  public enum Side {
    LEFT,
    RIGHT
  }

  public Exit {
    if (vehicleId == null || vehicleId.isBlank()) {
      throw new IllegalArgumentException("A kijárat járműazonosítója nem lehet üres!");
    }
    if (row < 0) {
      throw new IllegalArgumentException("A kijárat sora nem lehet negatív!");
    }
    if (side == null) {
      throw new IllegalArgumentException("A kijárat oldala nem lehet null!");
    }
  }
}
