package hu.nye.progtech.persistence;

import java.util.List;

/**
 * A játékosok győzelmeit kezelő adattárolási interfész.
 */
public interface HighScoreRepository {

  void recordWin(String playerName);

  List<PlayerScore> findAllSorted();
}
