package hu.nye.progtech;

import hu.nye.progtech.command.CommandRegistry;
import hu.nye.progtech.command.ExitCommand;
import hu.nye.progtech.command.HighScoreCommand;
import hu.nye.progtech.command.LoadCommand;
import hu.nye.progtech.command.MoveCommand;
import hu.nye.progtech.command.PrintCommand;
import hu.nye.progtech.command.SaveCommand;
import hu.nye.progtech.engine.GameEngine;
import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.GameState;
import hu.nye.progtech.persistence.DatabaseConfig;
import hu.nye.progtech.persistence.HighScoreRepository;
import hu.nye.progtech.persistence.JdbcHighScoreRepository;
import hu.nye.progtech.service.BoardService;
import hu.nye.progtech.service.MapFileService;
import hu.nye.progtech.service.Player;
import hu.nye.progtech.service.RandomAiPlayer;
import hu.nye.progtech.ui.BoardRenderer;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * A Rush Hour alkalmazás belépési pontja.
 */
public final class Main {

  private Main() {
  }

  public static void main(String[] args) {
    HighScoreRepository highScoreRepository =
        new JdbcHighScoreRepository(DatabaseConfig.getInstance());
    run(highScoreRepository, System.in);
  }

  static void run(HighScoreRepository highScoreRepository, InputStream input) {
    MapFileService mapFileService = new MapFileService();
    Board board = mapFileService.loadMapFromResource("map.txt");
    BoardService boardService = new BoardService(board);
    BoardRenderer boardRenderer = new BoardRenderer();
    GameState gameState = new GameState(board);

    CommandRegistry commandRegistry = new CommandRegistry(List.of(
        new MoveCommand(boardService),
        new PrintCommand(boardRenderer),
        new SaveCommand(mapFileService),
        new LoadCommand(mapFileService, boardService, boardRenderer),
        new HighScoreCommand(highScoreRepository),
        new ExitCommand()));

    Player aiPlayer = new RandomAiPlayer(new Random());

    try (Scanner scanner = new Scanner(input, StandardCharsets.UTF_8)) {
      GameEngine gameEngine = new GameEngine(
          gameState,
          boardService,
          boardRenderer,
          commandRegistry,
          highScoreRepository,
          aiPlayer,
          scanner);
      gameEngine.start();
    }
  }
}
