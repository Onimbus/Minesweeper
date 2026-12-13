import model.GameBoard;
import model.GameState;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class GameBoardTest {

    @Test
    void testMineCountAndNoDuplicates() {
        GameBoard b = new GameBoard(16, 16, 40);
        b.openCell(8, 8); // триггерим генерацию
        assertEquals(40, b.countMines());
    }

    @Test
    void testFirstClickSafe() {
        GameBoard b = new GameBoard(16, 16, 40);
        b.openCell(3, 3);
        assertFalse(b.getCell(3, 3).isMine());
        assertNotEquals(GameState.LOST, b.getState());
    }

    @Test
    void testNeighborCount() {
        GameBoard b = new GameBoard(9, 9, 10);
        b.openCell(4, 4);
        // сумма соседей у любой клетки = число мин (косвенно)
        for (int r = 0; r < 9; r++)
            for (int c = 0; c < 9; c++) {
                int n = b.countNeighborMines(r, c);
                assertTrue(n >= 0 && n <= 8);
            }
    }

    @Test
    void testLargeRevealNoStackOverflow() {
        GameBoard b = new GameBoard(30, 30, 50);
        assertDoesNotThrow(() -> b.openCell(15, 15));
    }

    @Test
    void testWinCondition() {
        GameBoard b = new GameBoard(5, 5, 3);
        // открываем все не-минные клетки
        for (int r = 0; r < 5; r++)
            for (int c = 0; c < 5; c++)
                if (!b.getCell(r, c).isMine()) b.openCell(r, c);
        assertEquals(GameState.WON, b.getState());
    }

    @Test
    void testFlagPreventsOpen() {
        GameBoard b = new GameBoard(9, 9, 10);
        b.toggleFlag(0, 0);
        assertFalse(b.openCell(0, 0));
    }
}