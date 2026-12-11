package hu.nye.progtech.persistence;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A High Score ranglistát H2 adatbázisban kezelő JDBC repository implementáció.
 */
public class JdbcHighScoreRepository implements HighScoreRepository {

  private static final Logger LOGGER = LoggerFactory.getLogger(JdbcHighScoreRepository.class);

  private final String url;
  private final String user;
  private final String password;

  public JdbcHighScoreRepository(DatabaseConfig config) {
    this(config.getUrl(), config.getUser(), config.getPassword());
  }

  public JdbcHighScoreRepository(String url, String user, String password) {
    this.url = url;
    this.user = user;
    this.password = password;
    initTable();
  }

  private Connection openConnection() throws SQLException {
    return DriverManager.getConnection(url, user, password);
  }

  private void initTable() {
    String sql = "CREATE TABLE IF NOT EXISTS high_scores ("
        + "player_name VARCHAR(100) PRIMARY KEY, "
        + "wins INT NOT NULL)";
    try (Connection conn = openConnection();
        PreparedStatement ps = conn.prepareStatement(sql)) {
      ps.executeUpdate();
    } catch (SQLException e) {
      LOGGER.error("Adatbázis hiba a tábla inicializálásakor.", e);
      throw new IllegalStateException("Adatbázis hiba a tábla inicializálásakor.", e);
    }
  }

  @Override
  public void recordWin(String playerName) {
    String updateSql = "UPDATE high_scores SET wins = wins + 1 WHERE player_name = ?";
    String insertSql = "INSERT INTO high_scores (player_name, wins) VALUES (?, 1)";
    try (Connection conn = openConnection();
        PreparedStatement updatePs = conn.prepareStatement(updateSql)) {
      updatePs.setString(1, playerName);
      int updatedRows = updatePs.executeUpdate();
      // Ha még nincs ilyen játékos a táblában, új rekordként szúrjuk be 1 győzelemmel
      if (updatedRows == 0) {
        try (PreparedStatement insertPs = conn.prepareStatement(insertSql)) {
          insertPs.setString(1, playerName);
          insertPs.executeUpdate();
        }
      }
    } catch (SQLException e) {
      LOGGER.error("Adatbázis hiba a győzelem mentésekor ({}).", playerName, e);
      throw new IllegalStateException("Adatbázis hiba a győzelem mentésekor.", e);
    }
  }

  @Override
  public List<PlayerScore> findAllSorted() {
    String sql = "SELECT player_name, wins FROM high_scores ORDER BY wins DESC, player_name ASC";
    List<PlayerScore> scores = new ArrayList<>();
    try (Connection conn = openConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery()) {
      while (rs.next()) {
        scores.add(new PlayerScore(rs.getString("player_name"), rs.getInt("wins")));
      }
    } catch (SQLException e) {
      LOGGER.error("Adatbázis hiba a ranglista lekérdezésekor.", e);
      throw new IllegalStateException("Adatbázis hiba a ranglista lekérdezésekor.", e);
    }
    return scores;
  }
}
