package hu.nye.progtech.command;

import hu.nye.progtech.model.GamePhase;
import hu.nye.progtech.model.GameState;
import hu.nye.progtech.persistence.HighScoreRepository;
import hu.nye.progtech.persistence.PlayerScore;
import java.util.EnumSet;
import java.util.List;
import java.util.regex.Matcher;

/**
 * A játékosok győzelmi ranglistáját megjelenítő parancs.
 */
public class HighScoreCommand extends Command {

  private final HighScoreRepository highScoreRepository;

  public HighScoreCommand(HighScoreRepository highScoreRepository) {
    super("highscore", "^(highscore|high-score)$", EnumSet.allOf(GamePhase.class));
    this.highScoreRepository = highScoreRepository;
  }

  @Override
  public void apply(GameState state, Matcher matcher) {
    printScores(highScoreRepository.findAllSorted());
  }

  public static void printScores(List<PlayerScore> scores) {
    if (scores.isEmpty()) {
      System.out.println("Még nincs mentett győzelem a ranglistán.");
      return;
    }
    System.out.println("=== High Score Ranglista ===");
    for (int i = 0; i < scores.size(); i++) {
      PlayerScore score = scores.get(i);
      System.out.println((i + 1) + ". " + score.playerName() + " - " + score.wins() + " győzelem");
    }
  }
}
