package hu.nye.progtech.service;

import java.util.Optional;

/**
 * A játékosok lépésválasztási stratégiáját meghatározó interfész.
 */
public interface Player {

  Optional<Move> chooseMove(BoardService boardService);
}
