package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Random;

/**
 * Модель игрового поля. Полностью независима от GUI.
 */
public class GameBoard {
    private final int rows, cols, totalMines;
    private final Cell[][] grid;
    private GameState state = GameState.READY;
    private int flagsPlaced = 0;
    private int openedSafeCells = 0; // для проверки победы
    private final Random random = new Random();

    public GameBoard(int rows, int cols, int totalMines) {
        if (rows < 5 || rows > 30 || cols < 5 || cols > 30)
            throw new IllegalArgumentException("Размер 5..30");
        if (totalMines <= 0 || totalMines > (int)(rows * cols * 0.8))
            throw new IllegalArgumentException("Мин 1..80% клеток");
        this.rows = rows; this.cols = cols; this.totalMines = totalMines;
        grid = new Cell[rows][cols];
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                grid[r][c] = new Cell();
    }

    // ---------- геттеры ----------
    public int getRows() { return rows; }
    public int getCols() { return cols; }
    public int getTotalMines() { return totalMines; }
    public int getFlagsPlaced() { return flagsPlaced; }
    public int getMinesLeft() { return totalMines - flagsPlaced; }
    public GameState getState() { return state; }
    public Cell getCell(int r, int c) { return grid[r][c]; }
    public boolean inBounds(int r, int c) {
        return r >= 0 && r < rows && c >= 0 && c < cols;
    }

    /**
     * Генерация мин ПОСЛЕ первого клика.
     * Безопасная зона — сама клетка (можно расширить на 3x3).
     * Collections.shuffle гарантирует отсутствие дублей.
     */
    private void placeMines(int safeRow, int safeCol) {
        List<int[]> positions = new ArrayList<>();
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++) {
                // безопасная зона 3x3 вокруг первого клика
                if (Math.abs(r - safeRow) <= 1 && Math.abs(c - safeCol) <= 1) continue;
                positions.add(new int[]{r, c});
            }
        Collections.shuffle(positions, random);
        for (int i = 0; i < totalMines; i++) {
            int[] p = positions.get(i);
            grid[p[0]][p[1]].setMine(true);
        }
        // пересчёт чисел
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                grid[r][c].setNeighborMines(countNeighborMines(r, c));
    }

    /** Считает мины в 8 соседях. */
    public int countNeighborMines(int r, int c) {
        int count = 0;
        for (int dr = -1; dr <= 1; dr++)
            for (int dc = -1; dc <= 1; dc++) {
                if (dr == 0 && dc == 0) continue;
                int nr = r + dr, nc = c + dc;
                if (inBounds(nr, nc) && grid[nr][nc].isMine()) count++;
            }
        return count;
    }

    /**
     * Открытие клетки. Первый клик генерирует поле (безопасно).
     * Возвращает true, если ход корректен.
     */
    public boolean openCell(int r, int c) {
        if (!inBounds(r, c) || state == GameState.WON || state == GameState.LOST)
            return false;
        Cell cell = grid[r][c];
        // защита от повторного открытия и от флажка
        if (cell.isOpen() || cell.isFlagged()) return false;

        if (state == GameState.READY) {
            placeMines(r, c); // первый клик безопасен!
            state = GameState.PLAYING;
        }

        if (cell.isMine()) {
            cell.setOpen(true);
            state = GameState.LOST;
            return true;
        }

        // раскрытие через BFS — без рекурсии, без StackOverflow
        revealBFS(r, c);
        checkWin();
        return true;
    }

    /** Итеративное (в ширину) раскрытие пустых областей. */
    private void revealBFS(int startR, int startC) {
        Queue<int[]> queue = new LinkedList<>();
        queue.add(new int[]{startR, startC});
        boolean[][] visited = new boolean[rows][cols];
        visited[startR][startC] = true;

        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            int r = cur[0], c = cur[1];
            Cell cell = grid[r][c];
            if (cell.isOpen() || cell.isFlagged()) continue;

            cell.setOpen(true);
            if (!cell.isMine()) openedSafeCells++;

            // если пустая (0 мин вокруг) — добавляем соседей
            if (cell.getNeighborMines() == 0 && !cell.isMine()) {
                for (int dr = -1; dr <= 1; dr++)
                    for (int dc = -1; dc <= 1; dc++) {
                        int nr = r + dr, nc = c + dc;
                        if (inBounds(nr, nc) && !visited[nr][nc]) {
                            visited[nr][nc] = true;
                            queue.add(new int[]{nr, nc});
                        }
                    }
            }
        }
    }

    /** Переключение флажка (правый клик). */
    public boolean toggleFlag(int r, int c) {
        if (!inBounds(r, c) || state == GameState.WON || state == GameState.LOST) return false;
        Cell cell = grid[r][c];
        if (cell.isOpen()) return false;
        cell.setFlagged(!cell.isFlagged());
        flagsPlaced += cell.isFlagged() ? 1 : -1;
        return true;
    }

    private void checkWin() {
        int safeTotal = rows * cols - totalMines;
        if (openedSafeCells >= safeTotal) state = GameState.WON;
    }

    /** Для тестов и отладки. */
    public int countMines() {
        int n = 0;
        for (int r = 0; r < rows; r++)
            for (int c = 0; c < cols; c++)
                if (grid[r][c].isMine()) n++;
        return n;
    }
    public int getOpenedSafeCells() { return openedSafeCells; }
}