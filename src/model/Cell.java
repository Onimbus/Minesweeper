package model;

/**
 * Одна клетка игрового поля.
 * НЕ знает ничего про Swing — только данные.
 */
public class Cell {
    private boolean mine;          // мина?
    private boolean open;          // открыта?
    private boolean flagged;       // стоит флажок?
    private int neighborMines;     // сколько мин вокруг (0..8)

    public boolean isMine() { return mine; }
    public void setMine(boolean mine) { this.mine = mine; }

    public boolean isOpen() { return open; }
    public void setOpen(boolean open) { this.open = open; }

    public boolean isFlagged() { return flagged; }
    public void setFlagged(boolean flagged) { this.flagged = flagged; }

    public int getNeighborMines() { return neighborMines; }
    public void setNeighborMines(int n) { this.neighborMines = n; }

    public void reset() {
        mine = false; open = false; flagged = false; neighborMines = 0;
    }
}