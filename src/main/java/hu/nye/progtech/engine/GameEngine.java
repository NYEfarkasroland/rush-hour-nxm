package hu.nye.progtech.engine;

import hu.nye.progtech.command.CommandRegistry;
import hu.nye.progtech.command.CommandRegistry.MatchedResult;
import hu.nye.progtech.command.HighScoreCommand;
import hu.nye.progtech.model.GamePhase;
import hu.nye.progtech.model.GameState;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.persistence.HighScoreRepository;
import hu.nye.progtech.service.BoardService;
import hu.nye.progtech.service.Move;
import hu.nye.progtech.service.Player;
import hu.nye.progtech.ui.BoardRenderer;
import java.util.Optional;
import java.util.Scanner;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * A játék fő parancssori ciklusát vezérlő osztály.
 */
public class GameEngine {

  private static final Logger LOGGER = LoggerFactory.getLogger(GameEngine.class);
  private static final int MAX_PLAYER_NAME_LENGTH = 100;

  private final GameState state;
  private final BoardService boardService;
  private final BoardRenderer boardRenderer;
  private final CommandRegistry commandRegistry;
  private final HighScoreRepository highScoreRepository;
  private final Player aiPlayer;
  private final Scanner scanner;

  public GameEngine(
      GameState state,
      BoardService boardService,
      BoardRenderer boardRenderer,
      CommandRegistry commandRegistry,
      Scanner scanner) {
    this(state, boardService, boardRenderer, commandRegistry, null, null, scanner);
  }

  public GameEngine(
      GameState state,
      BoardService boardService,
      BoardRenderer boardRenderer,
      CommandRegistry commandRegistry,
      HighScoreRepository highScoreRepository,
      Scanner scanner) {
    this(state, boardService, boardRenderer, commandRegistry, highScoreRepository, null, scanner);
  }

  public GameEngine(
      GameState state,
      BoardService boardService,
      BoardRenderer boardRenderer,
      CommandRegistry commandRegistry,
      HighScoreRepository highScoreRepository,
      Player aiPlayer,
      Scanner scanner) {
    this.state = state;
    this.boardService = boardService;
    this.boardRenderer = boardRenderer;
    this.commandRegistry = commandRegistry;
    this.highScoreRepository = highScoreRepository;
    this.aiPlayer = aiPlayer;
    this.scanner = scanner;
  }

  public void start() {
    System.out.print("Add meg a játékos neved: ");
    if (!scanner.hasNextLine()) {
      return;
    }
    String name = scanner.nextLine().trim();
    if (!name.isEmpty()) {
      if (name.length() > MAX_PLAYER_NAME_LENGTH) {
        name = name.substring(0, MAX_PLAYER_NAME_LENGTH);
      }
      state.setPlayerName(name);
    }

    LOGGER.info("Játék elindult. Játékos: {}", state.getPlayerName());
    System.out.println("\nÜdvözlünk, " + state.getPlayerName() + "! Kezdődik a Rush Hour NxM!");
    System.out.print(boardRenderer.render(boardService.getBoard()));
    System.out.println(
        "Parancsok: <jármű> <left|right|up|down> <lépés> (pl. A right 2), "
            + "save <fájl>, load <fájl>, highscore, print, exit");

    // A játékhurok addig fut, amíg a játékos ki nem lép vagy valaki nem nyer
    while (!state.isExitRequested() && state.getPhase() == GamePhase.PLAYING) {
      if (!boardService.hasAnyValidMove()) {
        LOGGER.info("Nincs több érvényes lépés a táblán, döntetlen.");
        System.out.println("Nincs több érvényes lépés a táblán! A játék döntetlennel véget ért.");
        state.setPhase(GamePhase.GAME_ENDED);
      } else {
        System.out.print("> ");
        if (!scanner.hasNextLine()) {
          break;
        }
        processInput(scanner.nextLine().trim());
      }
    }

    System.out.println("Viszlát, köszönjük a játékot!");
  }

  private void processInput(String input) {
    if (input.isEmpty()) {
      return;
    }

    LOGGER.info("Felhasználói parancs: {}", input);
    state.setLastMoveSuccessful(false);
    MatchedResult matched = commandRegistry.findMatchingCommand(input, state.getPhase());
    if (matched == null) {
      LOGGER.warn("Ismeretlen parancs: {}", input);
      System.out.println(
          "Hiba: Ismeretlen parancs! "
              + "(Példa: A right 2, save map.txt, load map.txt, highscore, print, exit)");
      return;
    }

    matched.command().apply(state, matched.matcher());

    // Sikeres lépés után újrarajzoljuk a táblát és ellenőrizzük a győzelmet
    if (state.isLastMoveSuccessful()) {
      System.out.print(boardRenderer.render(boardService.getBoard()));
      checkWinCondition();
      if (state.getPhase() == GamePhase.PLAYING && aiPlayer != null) {
        executeAiTurn();
      }
    }
  }

  private void executeAiTurn() {
    Optional<Move> aiMove = aiPlayer.chooseMove(boardService);
    if (aiMove.isEmpty()) {
      LOGGER.info("Nincs több érvényes lépés a táblán, döntetlen.");
      System.out.println("Nincs több érvényes lépés a táblán! A játék döntetlennel véget ért.");
      state.setPhase(GamePhase.GAME_ENDED);
      return;
    }

    Move move = aiMove.get();
    // A jármű tájolását még a lépés előtt kiolvassuk, mert győztes kilépéskor törlődik a tábláról
    Vehicle vehicle = boardService.getBoard().findVehicle(move.vehicleId());
    String direction = formatDirection(vehicle.orientation(), move.steps());
    int distance = Math.abs(move.steps());

    boardService.moveVehicle(move.vehicleId(), move.steps());
    LOGGER.info("Gépi lépés: {} {} {}", move.vehicleId(), direction, distance);
    System.out.println("Gép lépése: " + move.vehicleId() + " " + direction + " " + distance);
    System.out.print(boardRenderer.render(boardService.getBoard()));
    checkWinCondition();
  }

  private String formatDirection(Orientation orientation, int steps) {
    if (orientation == Orientation.HORIZONTAL) {
      return steps < 0 ? "left" : "right";
    }
    return steps < 0 ? "up" : "down";
  }

  private void checkWinCondition() {
    if (boardService.isGameWon("A")) {
      System.out.println("Gratulálunk, " + state.getPlayerName() + " nyert!");
      if (highScoreRepository != null) {
        try {
          highScoreRepository.recordWin(state.getPlayerName());
          HighScoreCommand.printScores(highScoreRepository.findAllSorted());
        } catch (IllegalStateException e) {
          LOGGER.error("Hiba a ranglista mentésekor.", e);
          System.out.println("Figyelem: a ranglista mentése sikertelen volt.");
        }
      }
      state.setPhase(GamePhase.GAME_ENDED);
    } else if (boardService.isGameWon("B")) {
      System.out.println("A gép (B) nyert!");
      state.setPhase(GamePhase.GAME_ENDED);
    }
  }
}