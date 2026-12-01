package hu.nye.progtech.persistence;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class JdbcHighScoreRepositoryTest {

  private JdbcHighScoreRepository repository;

  @BeforeEach
  void setUp() {
    String url = "jdbc:h2:mem:test_" + UUID.randomUUID() + ";DB_CLOSE_DELAY=-1";
    repository = new JdbcHighScoreRepository(url, "sa", "");
  }

  @Test
  @DisplayName("Üres tábla esetén üres ranglistát ad vissza")
  void shouldReturnEmptyListWhenNoScoresRecorded() {
    assertTrue(repository.findAllSorted().isEmpty());
  }

  @Test
  @DisplayName("Első győzelem beszúrja a játékost, a továbbiak növelik a győzelmek számát")
  void shouldInsertOnFirstWinAndIncrementOnSubsequentWins() {
    repository.recordWin("Roland");
    repository.recordWin("Roland");
    repository.recordWin("Roland");

    List<PlayerScore> scores = repository.findAllSorted();
    assertEquals(1, scores.size());
    assertEquals(new PlayerScore("Roland", 3), scores.get(0));
  }

  @Test
  @DisplayName("A ranglista győzelmek szerint csökkenő, név szerint növekvő sorrendben tér vissza")
  void shouldReturnScoresSortedByWinsDescThenNameAsc() {
    repository.recordWin("Zoli");
    repository.recordWin("Anna");
    repository.recordWin("Anna");
    repository.recordWin("Bela");

    List<PlayerScore> scores = repository.findAllSorted();
    assertEquals(
        List.of(
            new PlayerScore("Anna", 2),
            new PlayerScore("Bela", 1),
            new PlayerScore("Zoli", 1)),
        scores);
  }

  @Test
  @DisplayName("Hibás JDBC URL esetén IllegalStateException kivételt dob")
  void shouldThrowWhenJdbcUrlIsInvalid() {
    assertThrows(
        IllegalStateException.class,
        () -> new JdbcHighScoreRepository("jdbc:invalid:url", "sa", ""));
  }
}
