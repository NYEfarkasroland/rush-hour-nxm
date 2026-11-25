package hu.nye.progtech.model;

/**
 * A játék futásidejű állapotát tároló osztály a parancsok számára.
 */
public class GameState {

  private Board board;
  private GamePhase phase = GamePhase.PLAYING;
  private boolean exitRequested = false;
  private String playerName = "Játékos";
  private boolean lastMoveSuccessful = false;

  public GameState(Board board) {
    this.board = board;
  }

  public Board getBoard() {
    return board;
  }

  public void setBoard(Board board) {
    this.board = board;
  }

  public GamePhase getPhase() {
    return phase;
  }

  public void setPhase(GamePhase phase) {
    this.phase = phase;
  }

  public boolean isExitRequested() {
    return exitRequested;
  }

  public void setExitRequested(boolean exitRequested) {
    this.exitRequested = exitRequested;
  }

  public String getPlayerName() {
    return playerName;
  }

  public void setPlayerName(String playerName) {
    this.playerName = playerName;
  }

  public boolean isLastMoveSuccessful() {
    return lastMoveSuccessful;
  }

  public void setLastMoveSuccessful(boolean lastMoveSuccessful) {
    this.lastMoveSuccessful = lastMoveSuccessful;
  }
}
