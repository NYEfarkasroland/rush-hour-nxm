package hu.nye.progtech.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class GameStateTest {

  private Board initialBoard;
  private GameState gameState;

  @BeforeEach
  void setUp() {
    initialBoard = new Board(6, 6);
    gameState = new GameState(initialBoard);
  }

  @Test
  @DisplayName("Konstruktor helyesen beállítja az alapértékeket")
  void testConstructor() {
    assertEquals(initialBoard, gameState.getBoard());
    assertEquals(GamePhase.PLAYING, gameState.getPhase());
    assertFalse(gameState.isExitRequested());
    assertEquals("Játékos", gameState.getPlayerName());
    assertFalse(gameState.isLastMoveSuccessful());
  }

  @Test
  @DisplayName("Setterek megfelelően módosítják a mezőket")
  void testSetters() {
    Board newBoard = new Board(6, 12);
    gameState.setBoard(newBoard);
    assertEquals(newBoard, gameState.getBoard());

    gameState.setPhase(GamePhase.GAME_ENDED);
    assertEquals(GamePhase.GAME_ENDED, gameState.getPhase());

    gameState.setExitRequested(true);
    assertTrue(gameState.isExitRequested());

    gameState.setPlayerName("Roland");
    assertEquals("Roland", gameState.getPlayerName());

    gameState.setLastMoveSuccessful(true);
    assertTrue(gameState.isLastMoveSuccessful());
  }

  @Test
  @DisplayName("GamePhase enum értékek léteznek")
  void testGamePhaseValues() {
    assertEquals(3, GamePhase.values().length);
    assertEquals(GamePhase.PLAYING, GamePhase.valueOf("PLAYING"));
    assertEquals(GamePhase.GAME_ENDED, GamePhase.valueOf("GAME_ENDED"));
    assertEquals(GamePhase.EXITED, GamePhase.valueOf("EXITED"));
  }
}
