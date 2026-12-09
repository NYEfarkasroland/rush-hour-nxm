package hu.nye.progtech.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MoveTest {

  @Test
  @DisplayName("Érvényes adatokkal létrejön a Move rekord")
  void givenValidValues_whenCreated_thenReturnsFields() {
    Move move = new Move("A", -2);

    assertEquals("A", move.vehicleId());
    assertEquals(-2, move.steps());
  }

  @Test
  @DisplayName("Üres vagy null azonosító, illetve nulla lépésszám esetén kivételt dob")
  void givenInvalidValues_whenCreated_thenThrowsIllegalArgumentException() {
    assertThrows(IllegalArgumentException.class, () -> new Move(null, 1));
    assertThrows(IllegalArgumentException.class, () -> new Move("  ", 1));
    assertThrows(IllegalArgumentException.class, () -> new Move("A", 0));
  }
}
