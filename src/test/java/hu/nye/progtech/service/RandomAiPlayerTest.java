package hu.nye.progtech.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.Orientation;
import hu.nye.progtech.model.Position;
import hu.nye.progtech.model.Vehicle;
import java.util.Optional;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RandomAiPlayerTest {

  @Test
  @DisplayName("Null Random példány esetén kivételt dob a konstruktor")
  void givenNullRandom_whenConstructed_thenThrowsNullPointerException() {
    assertThrows(NullPointerException.class, () -> new RandomAiPlayer(null));
  }

  @Test
  @DisplayName("Azonos Random seeddel két AI játékos pontosan ugyanazt a lépést választja")
  void givenSameSeed_whenChooseMoveCalled_thenReturnsDeterministicMove() {
    Board board = new Board(4, 5);
    board.addVehicle(new Vehicle("A", 2, Orientation.HORIZONTAL, new Position(1, 1)));
    board.addVehicle(new Vehicle("B", 2, Orientation.HORIZONTAL, new Position(2, 2)));
    board.addVehicle(new Vehicle("1", 2, Orientation.VERTICAL, new Position(0, 0)));
    BoardService boardService = new BoardService(board);

    RandomAiPlayer firstAi = new RandomAiPlayer(new Random(42L));
    RandomAiPlayer secondAi = new RandomAiPlayer(new Random(42L));

    Optional<Move> firstMove = firstAi.chooseMove(boardService);
    Optional<Move> secondMove = secondAi.chooseMove(boardService);

    assertTrue(firstMove.isPresent());
    assertEquals(firstMove, secondMove);
  }

  @Test
  @DisplayName("Ha csak egyetlen járműnek van egyetlen szabad lépése, pontosan azt választja")
  void givenSingleValidMove_whenChooseMoveCalled_thenReturnsThatMove() {
    Board board = new Board(1, 5);
    board.addVehicle(new Vehicle("1", 2, Orientation.HORIZONTAL, new Position(0, 0)));
    board.addVehicle(new Vehicle("2", 2, Orientation.HORIZONTAL, new Position(0, 3)));
    BoardService boardService = new BoardService(board);
    RandomAiPlayer aiPlayer = new RandomAiPlayer(new Random(1L));

    Optional<Move> move = aiPlayer.chooseMove(boardService);

    assertEquals(Optional.of(new Move("2", -1)), move);
  }

  @Test
  @DisplayName("Teljesen beszorult vagy üres táblán végtelen ciklus nélkül üres Optionalt ad vissza")
  void givenBlockedOrEmptyBoard_whenChooseMoveCalled_thenReturnsEmptyImmediately() {
    Board blockedBoard = new Board(1, 4);
    blockedBoard.addVehicle(new Vehicle("1", 2, Orientation.HORIZONTAL, new Position(0, 0)));
    blockedBoard.addVehicle(new Vehicle("2", 2, Orientation.HORIZONTAL, new Position(0, 2)));
    RandomAiPlayer aiPlayer = new RandomAiPlayer(new Random(42L));

    assertEquals(Optional.empty(), aiPlayer.chooseMove(new BoardService(blockedBoard)));
    assertEquals(Optional.empty(), aiPlayer.chooseMove(new BoardService(new Board(4, 4))));
  }
}
