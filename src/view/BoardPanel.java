package view;

import model.GameBoard;
import model.GameState;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Consumer;

/** Панель с сеткой клеток. Только отображение + передача кликов в модель. */
public class BoardPanel extends JPanel {
    private final GameBoard board;
    private final JButton[][] buttons;
    private final Consumer<Void> firstClickCallback; // для таймера
    private final Runnable updateCallback;          // обновить статус
    private boolean firstClickDone = false;

    public BoardPanel(GameBoard board, Consumer<Void> firstClick, Runnable updateStatus) {
        this.board = board;
        this.firstClickCallback = firstClick;
        this.updateCallback = updateStatus;
        setLayout(new GridLayout(board.getRows(), board.getCols()));
        buttons = new JButton[board.getRows()][board.getCols()];

        for (int r = 0; r < board.getRows(); r++)
            for (int c = 0; c < board.getCols(); c++) {
                JButton btn = new JButton();
                btn.setFont(new Font("Arial", Font.BOLD, 14));
                btn.setMargin(new Insets(0, 0, 0, 0));
                btn.setPreferredSize(new Dimension(28, 28));
                final int rr = r, cc = c;

                btn.addMouseListener(new MouseAdapter() {
                    @Override public void mouseClicked(MouseEvent e) {
                        if (SwingUtilities.isRightMouseButton(e)) {
                            board.toggleFlag(rr, cc);
                            refresh();
                            updateCallback.run();
                        } else if (SwingUtilities.isLeftMouseButton(e)) {
                            boolean wasReady = board.getState() == GameState.READY;
                            board.openCell(rr, cc);
                            if (wasReady && !firstClickDone) {
                                firstClickDone = true;
                                firstClickCallback.accept(null);
                            }
                            refresh();
                            updateCallback.run();
                        }
                    }
                });
                buttons[r][c] = btn;
                add(btn);
            }
    }

    public void refresh() {
        for (int r = 0; r < board.getRows(); r++)
            for (int c = 0; c < board.getCols(); c++) {
                var cell = board.getCell(r, c);
                JButton b = buttons[r][c];
                if (cell.isOpen()) {
                    if (cell.isMine()) { b.setText("💣"); b.setBackground(Color.RED); }
                    else {
                        b.setText(cell.getNeighborMines() == 0 ? "" : String.valueOf(cell.getNeighborMines()));
                        b.setBackground(Color.LIGHT_GRAY);
                    }
                    b.setEnabled(false);
                } else {
                    b.setText(cell.isFlagged() ? "🚩" : "");
                    b.setBackground(null);
                }
            }
        // подсветка роковой клетки и ошибочных флажков
        if (board.getState() == GameState.LOST) {
            for (int r = 0; r < board.getRows(); r++)
                for (int c = 0; c < board.getCols(); c++) {
                    var cell = board.getCell(r, c);
                    if (cell.isMine() && !cell.isFlagged() && !cell.isOpen())
                        buttons[r][c].setText("💣");
                    if (!cell.isMine() && cell.isFlagged())
                        buttons[r][c].setText("❌");
                }
        }
    }
}