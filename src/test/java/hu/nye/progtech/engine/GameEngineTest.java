package hu.nye.progtech.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import hu.nye.progtech.command.CommandRegistry;
import hu.nye.progtech.command.ExitCommand;
import hu.nye.progtech.command.MoveCommand;
import hu.nye.progtech.command.PrintCommand;
import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.GamePhase;
import hu.nye.progtech.model.GameState;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import hu.nye.progtech.persistence.HighScoreRepository;
import hu.nye.progtech.persistence.PlayerScore;
import hu.nye.progtech.service.BoardService;
import hu.nye.progtech.ui.BoardRenderer;
import java.util.List;
import java.util.Scanner;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GameEngineTest {

  private Board board;
  private BoardService boardService;
  private BoardRenderer boardRenderer;
  private GameState state;
  private CommandRegistry commandRegistry;

  @BeforeEach
  void setUp() {
    board = new Board(6, 12);
    board.addVehicle(new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(1, 8)));
    board.addVehicle(new Vehicle("B", 2, Orientation.HORIZONTAL, new Position(2, 2)));
    boardService = new BoardService(board);
    boardRenderer = new BoardRenderer();
    state = new GameState(board);
    commandRegistry = new CommandRegistry(List.of(
        new MoveCommand(boardService),
        new PrintCommand(boardRenderer),
        new ExitCommand()));
  }

  private GameEngine createEngineWithInput(String simulatedInput) {
    return new GameEngine(
        state, boardService, boardRenderer, commandRegistry, new Scanner(simulatedInput));
  }

  @Test
  @DisplayName("Ismeretlen és üres parancsok után az exit parancs tisztán kiléptet")
  void givenUnknownCommandAndExit_whenStartCalled_thenGameExitsCleanly() {
    GameEngine engine = createEngineWithInput("Roland\n   \nismeretlen\nprint\nexit\n");

    engine.start();

    assertEquals("Roland", state.getPlayerName());
    assertTrue(state.isExitRequested());
    assertEquals(GamePhase.EXITED, state.getPhase());
  }

  @Test
  @DisplayName("Humán győztes lépés után a játék GAME_ENDED fázisba vált")
  void givenWinningHumanMove_whenStartCalled_thenGameEndsWithHumanWin() {
    GameEngine engine = createEngineWithInput("Roland\nA right 2\n");

    engine.start();

    assertEquals(GamePhase.GAME_ENDED, state.getPhase());
  }

  @Test
  @DisplayName("Gépi céljármű kijáratba mozgatása után a játék GAME_ENDED fázisba vált")
  void givenWinningMachineMove_whenStartCalled_thenGameEndsWithMachineWin() {
    GameEngine engine = createEngineWithInput("\nB left 2\n");

    engine.start();

    assertEquals("Játékos", state.getPlayerName());
    assertEquals(GamePhase.GAME_ENDED, state.getPhase());
  }

  @Test
  @DisplayName("Üres vagy félbeszakadó bemenet esetén is tisztán leáll")
  void givenEmptyOrEndedInput_whenStartCalled_thenStopsGracefully() {
    createEngineWithInput("").start();
    assertEquals(GamePhase.PLAYING, state.getPhase());

    createEngineWithInput("Roland\n").start();
    assertEquals("Roland", state.getPlayerName());
  }

  @Test
  @DisplayName("Humán győzelem esetén elmenti a győzelmet a HighScoreRepository-ba")
  void givenHumanWinWithRepository_whenStartCalled_thenRecordsWinAndFetchesScores() {
    HighScoreRepository repository = mock(HighScoreRepository.class);
    when(repository.findAllSorted()).thenReturn(List.of(new PlayerScore("Roland", 1)));
    GameEngine engine = new GameEngine(
        state, boardService, boardRenderer, commandRegistry, repository,
        new Scanner("Roland\nA right 2\n"));

    engine.start();

    verify(repository).recordWin("Roland");
    verify(repository).findAllSorted();
  }

  @Test
  @DisplayName("Gépi győzelem esetén nem menti a gépet a HighScoreRepository-ba")
  void givenMachineWinWithRepository_whenStartCalled_thenDoesNotRecordWin() {
    HighScoreRepository repository = mock(HighScoreRepository.class);
    GameEngine engine = new GameEngine(
        state, boardService, boardRenderer, commandRegistry, repository,
        new Scanner("Roland\nB left 2\n"));

    engine.start();

    verifyNoInteractions(repository);
  }
}
