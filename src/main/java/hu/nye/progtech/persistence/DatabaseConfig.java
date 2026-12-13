package hu.nye.progtech.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Az adatbázis-kapcsolat beállításait betöltő Singleton konfigurációs osztály.
 */
public final class DatabaseConfig {

  private static DatabaseConfig instance;

  private final String url;
  private final String user;
  private final String password;

  private DatabaseConfig() {
    this("application.properties");
  }

  DatabaseConfig(String propertiesResource) {
    Properties properties = new Properties();
    try (InputStream is = getClass().getClassLoader().getResourceAsStream(propertiesResource)) {
      if (is == null) {
        throw new IllegalStateException(
            "Nem található az adatbázis konfigurációs fájl: " + propertiesResource);
      }
      properties.load(is);
    } catch (IOException e) {
      throw new IllegalStateException(
          "Hiba az adatbázis konfiguráció betöltésekor: " + propertiesResource, e);
    }
    this.url = properties.getProperty("db.url", "jdbc:h2:./rushhour_db;AUTO_SERVER=TRUE");
    this.user = properties.getProperty("db.user", "sa");
    this.password = properties.getProperty("db.password", "");
  }

  public static synchronized DatabaseConfig getInstance() {
    if (instance == null) {
      instance = new DatabaseConfig();
    }
    return instance;
  }

  public String getUrl() {
    return url;
  }

  public String getUser() {
    return user;
  }

  public String getPassword() {
    return password;
  }
}
