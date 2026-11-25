package hu.nye.progtech.command;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import hu.nye.progtech.model.Board;
import hu.nye.progtech.model.GameState;
import hu.nye.progtech.ui.BoardRenderer;
import java.util.regex.Matcher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PrintCommandTest {

  @Mock
  private BoardRenderer boardRenderer;

  private PrintCommand printCommand;
  private Board board;
  private GameState state;

  @BeforeEach
  void setUp() {
    printCommand = new PrintCommand(boardRenderer);
    board = new Board(6, 12);
    state = new GameState(board);
  }

  @Test
  @DisplayName("match metódus felismeri a print parancsot")
  void testMatch() {
    assertNotNull(printCommand.match("print"));
    assertNotNull(printCommand.match("PRINT"));
    assertNull(printCommand.match("print board"));
  }

  @Test
  @DisplayName("apply metódus kirajzoltatja az aktuális táblát a BoardRenderer-rel")
  void testApply() {
    when(boardRenderer.render(board)).thenReturn("teszt tabla\n");

    Matcher matcher = printCommand.match("print");
    printCommand.apply(state, matcher);

    verify(boardRenderer).render(board);
  }
}
