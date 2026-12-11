package hu.nye.progtech;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;

import hu.nye.progtech.persistence.HighScoreRepository;
import hu.nye.progtech.persistence.JdbcHighScoreRepository;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MainTest {

  @Test
  @DisplayName("Az alkalmazás in-memory adatbázissal elindul és tisztán kilép")
  void shouldRunApplicationWithInMemoryDatabaseAndExitCleanly() {
    HighScoreRepository repository =
        new JdbcHighScoreRepository("jdbc:h2:mem:main_test;DB_CLOSE_DELAY=-1", "sa", "");
    ByteArrayInputStream input =
        new ByteArrayInputStream("Roland\nexit\n".getBytes(StandardCharsets.UTF_8));

    assertDoesNotThrow(() -> Main.run(repository, input));
  }
}
