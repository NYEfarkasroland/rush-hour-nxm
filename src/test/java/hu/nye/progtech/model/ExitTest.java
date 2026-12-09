package hu.nye.progtech.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ExitTest {

  @Test
  @DisplayName("Érvényes kijárat létrehozása működik")
  void testValidExit() {
    Exit exit = new Exit("A", 1, Exit.Side.RIGHT);

    assertEquals("A", exit.vehicleId());
    assertEquals(1, exit.row());
    assertEquals(Exit.Side.RIGHT, exit.side());
  }

  @Test
  @DisplayName("Érvénytelen kijárat adatokra IllegalArgumentException-t dob")
  void testInvalidExitThrows() {
    assertThrows(IllegalArgumentException.class, () -> new Exit(null, 1, Exit.Side.RIGHT));
    assertThrows(IllegalArgumentException.class, () -> new Exit("  ", 1, Exit.Side.RIGHT));
    assertThrows(IllegalArgumentException.class, () -> new Exit("A", -1, Exit.Side.RIGHT));
    assertThrows(IllegalArgumentException.class, () -> new Exit("A", 1, null));
  }
}
