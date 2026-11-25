package hu.nye.progtech;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MainTest {

  @Test
  @DisplayName("A Main osztály példányosítható és a main metódus lefut kilépésig")
  void shouldRunMainAndExitCleanly() {
    assertDoesNotThrow(Main::new);

    InputStream originalIn = System.in;
    try {
      System.setIn(new ByteArrayInputStream("Roland\nexit\n".getBytes(StandardCharsets.UTF_8)));
      assertDoesNotThrow(() -> Main.main(new String[0]));
    } finally {
      System.setIn(originalIn);
    }
  }
}
