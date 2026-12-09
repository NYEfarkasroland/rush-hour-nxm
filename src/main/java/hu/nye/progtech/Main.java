package hu.nye.progtech;

import hu.nye.progtech.command.CommandRegistry;
import hu.nye.progtech.command.ExitCommand;
import hu.nye.progtech.command.HighScoreCommand;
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
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * A Rush Hour alkalmazás belépési pontja.
 */
public class Main {

  public static void main(String[] args) {
    MapFileService mapFileService = new MapFileService();
    Board board = mapFileService.loadMapFromResource("map.txt");
    BoardService boardService = new BoardService(board);
    BoardRenderer boardRenderer = new BoardRenderer();
    GameState gameState = new GameState(board);
    HighScoreRepository highScoreRepository =
        new JdbcHighScoreRepository(DatabaseConfig.getInstance());

    CommandRegistry commandRegistry = new CommandRegistry(List.of(
        new MoveCommand(boardService),
        new PrintCommand(boardRenderer),
        new SaveCommand(mapFileService),
        new HighScoreCommand(highScoreRepository),
        new ExitCommand()));

    Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);
    Player aiPlayer = new RandomAiPlayer(new Random());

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
