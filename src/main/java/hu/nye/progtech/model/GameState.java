package hu.nye.progtech.model;

/**
 * A játék futásidejű állapotát tároló osztály a parancsok számára.
 */
public class GameState {

  private Board board;
  private GamePhase phase = GamePhase.PLAYING;
  private boolean exitRequested = false;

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
}
