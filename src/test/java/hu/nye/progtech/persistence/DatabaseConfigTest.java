package hu.nye.progtech.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class DatabaseConfigTest {

  @Test
  @DisplayName("getInstance mindig ugyanazt a Singleton példányt adja vissza")
  void shouldReturnSameSingletonInstanceAndLoadProperties() {
    DatabaseConfig first = DatabaseConfig.getInstance();
    DatabaseConfig second = DatabaseConfig.getInstance();

    assertSame(first, second);
    assertEquals("jdbc:h2:./rushhour_db;AUTO_SERVER=TRUE", first.getUrl());
    assertEquals("sa", first.getUser());
    assertEquals("", first.getPassword());
  }

  @Test
  @DisplayName("Hiányzó konfigurációs fájl esetén IllegalStateException kivételt dob")
  void shouldThrowWhenPropertiesResourceIsMissing() {
    assertThrows(IllegalStateException.class, () -> new DatabaseConfig("nonexistent.properties"));
  }
}
