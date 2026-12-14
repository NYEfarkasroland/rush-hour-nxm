# Rush Hour NxM

Parancssoros **Rush Hour NxM** játék Java 21-ben (Nyíregyházi Egyetem – Programozási technológiák).

## A játék röviden

* A játék egy N × M-es rácson (alapértelmezetten 6 × 12) zajlik.
* A humán játékos céljárműve az **`A`** (kijárata a jobb szélen: `>`), a gépi ellenfélé a **`B`** (kijárata a bal szélen: `<`).
* A soron lévő játékos **bármelyik** járművet elcsúsztathatja annak hossztengelye mentén (`HORIZONTAL` → balra/jobbra, `VERTICAL` → fel/le), akadályon átugrani tilos.
* Az nyer, aki elsőként csúsztatja ki a saját céljárművét a saját kijáratán. A humán győzelmeket beágyazott H2 adatbázis menti.

## Követelmények

* **Java 21** (JDK 21)
* **Apache Maven 3.9+**

## Build, tesztek és futtatás

Teljes ellenőrzés (Checkstyle, JUnit 5 + Mockito tesztek, Fat JAR csomagolás, JaCoCo ≥ 80% lefedettségi kapu):

```bash
mvn clean verify
```

Futtatás a függőségekkel csomagolt Fat JAR-ral:

```bash
java -jar target/rush-hour-1.0-SNAPSHOT-jar-with-dependencies.jar
```

A JaCoCo kódlefedettségi riport a build után itt érhető el: `target/site/jacoco/index.html`.

## Parancsok játék közben

| Parancs | Példa | Leírás |
| :--- | :--- | :--- |
| `<jármű> <irány> <lépés>` | `A right 2`, `1 down 1` | Jármű elcsúsztatása (`left`, `right`, `up`, `down`) |
| `save <fájl>` | `save palya.txt` | Aktuális tábla mentése (`saves/` mappába vagy megadott útvonalra) |
| `load <fájl>` | `load palya.txt` | Elmentett tábla visszatöltése (`saves/` mappából vagy megadott útvonalról) |
| `highscore` / `high-score` | `highscore` | Mentett győzelmi ranglista megjelenítése |
| `print` | `print` | Tábla újbóli kirajzolása |
| `exit` | `exit` | Kilépés a játékból |

## Pályafájl, adatbázis és naplózás

* **Kezdőpálya:** `src/main/resources/map.txt` (ha hiányzik vagy hibás, a `MapFileService` alapértelmezett pályát tölt be `WARN` naplózással).
  * Első sor: `<sorok> <oszlopok>` (pl. `6 12`)
  * További sorok: `<id> <hossz> <HORIZONTAL|VERTICAL> <sor> <oszlop>`
* **Adatbázis (H2 JDBC):** `src/main/resources/application.properties` (élesben fájl-alapú `jdbc:h2:./rushhour_db;AUTO_SERVER=TRUE`, unit tesztekben in-memory H2).
* **Naplózás (SLF4J + Logback):** `src/main/resources/logback.xml`, kizárólag fájlba naplóz (`logs/rush-hour.log`), így nem zavarja a konzolos játékfelületet.

## Architektúra és tervezési minták

* `hu.nye.progtech.model`: immutábilis értékobjektumok (`Position`, `Vehicle`, `Exit` Java `record`-ok), `Orientation`, `Board`, `GamePhase`, `GameState`
* `hu.nye.progtech.service`: `BoardService`, `MapFileService`, valamint a **GoF Strategy** minta (`Player`, `RandomAiPlayer`, `Move`)
* `hu.nye.progtech.command`: **GoF Command** minta (`Command`, `CommandRegistry`, `MoveCommand`, `SaveCommand`, `LoadCommand`, `PrintCommand`, `HighScoreCommand`, `ExitCommand`)
* `hu.nye.progtech.engine`: `GameEngine` (fő REPL ciklus, körváltás és győzelem/patthelyzet kezelés)
* `hu.nye.progtech.persistence`: **GoF Singleton** (`DatabaseConfig`), `HighScoreRepository`, `JdbcHighScoreRepository` (`PreparedStatement`, `try-with-resources`)
* `hu.nye.progtech.ui`: `BoardRenderer`
