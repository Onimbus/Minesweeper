package view;

import model.GameBoard;
import model.GameState;
import records.ScoreManager;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {
    private GameBoard board;
    private BoardPanel boardPanel;
    private JLabel timerLabel, minesLabel;
    private Timer timer;
    private int seconds = 0;
    private String difficulty = "Средняя";

    public MainFrame() {
        setTitle("Сапёр");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setJMenuBar(createMenu());
        startNewGame(16, 16, 40, "Средняя");
        setLocationRelativeTo(null);
        pack();
        // F2 — новая игра
        getRootPane().registerKeyboardAction(
                e -> newGameWithConfirm(),
                KeyStroke.getKeyStroke("F2"),
                JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private JMenuBar createMenu() {
        JMenuBar bar = new JMenuBar();

        JMenu game = new JMenu("Игра");
        JMenuItem newGame = new JMenuItem("Новая игра (F2)");
        newGame.addActionListener(e -> newGameWithConfirm());
        game.add(newGame);

        JMenu diff = new JMenu("Сложность");
        diff.add(item("Новичок (9x9, 10)", () -> startNewGame(9, 9, 10, "Новичок")));
        diff.add(item("Средняя (16x16, 40)", () -> startNewGame(16, 16, 40, "Средняя")));
        diff.add(item("Эксперт (16x30, 99)", () -> startNewGame(16, 30, 99, "Эксперт")));
        diff.add(item("Произвольная...", this::customGame));
        game.add(diff);

        JMenuItem records = new JMenuItem("Рекорды");
        records.addActionListener(e -> showRecords());
        game.add(records);

        game.addSeparator();
        JMenuItem exit = new JMenuItem("Выход");
        exit.addActionListener(e -> System.exit(0));
        game.add(exit);

        bar.add(game);
        return bar;
    }

    private JMenuItem item(String text, Runnable action) {
        JMenuItem mi = new JMenuItem(text);
        mi.addActionListener(e -> action.run());
        return mi;
    }

    private void startNewGame(int rows, int cols, int mines, String diff) {
        if (timer != null) timer.stop();
        this.difficulty = diff;
        this.seconds = 0;
        this.board = new GameBoard(rows, cols, mines);

        if (boardPanel != null) remove(boardPanel);
        boardPanel = new BoardPanel(board, v -> startTimer(), this::updateStatus);

        // панель статуса
        JPanel status = new JPanel(new BorderLayout());
        timerLabel = new JLabel("Время: 0");
        minesLabel = new JLabel("Мин осталось: " + mines);
        status.add(timerLabel, BorderLayout.WEST);
        status.add(minesLabel, BorderLayout.EAST);

        getContentPane().removeAll();
        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(status, BorderLayout.NORTH);
        getContentPane().add(boardPanel, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
        updateStatus();
    }

    private void startTimer() {
        if (timer != null) timer.stop();
        timer = new Timer(1000, e -> {
            seconds++;
            timerLabel.setText("Время: " + seconds);
        });
        timer.start();
    }

    private void updateStatus() {
        minesLabel.setText("Мин осталось: " + board.getMinesLeft());
        if (board.getState() == GameState.WON || board.getState() == GameState.LOST) {
            if (timer != null) timer.stop();
            if (board.getState() == GameState.WON) {
                boardPanel.refresh();
                String name = JOptionPane.showInputDialog(this,
                        "Победа! Время: " + seconds + "с\nВведите имя:", "Победа",
                        JOptionPane.INFORMATION_MESSAGE);
                if (name != null && !name.isBlank())
                    ScoreManager.addRecord(name.trim(), seconds, difficulty);
                JOptionPane.showMessageDialog(this, "Игра окончена!");
            } else {
                boardPanel.refresh();
                JOptionPane.showMessageDialog(this, "Вы подорвались! 💣");
            }
        }
    }

    private void newGameWithConfirm() {
        if (board != null && board.getState() == GameState.PLAYING) {
            int res = JOptionPane.showConfirmDialog(this,
                    "Игра не завершена. Начать заново?", "Подтверждение",
                    JOptionPane.YES_NO_OPTION);
            if (res != JOptionPane.YES_OPTION) return;
        }
        startNewGame(board.getRows(), board.getCols(), board.getTotalMines(), difficulty);
    }

    private void customGame() {
        try {
            int r = Integer.parseInt(JOptionPane.showInputDialog("Строк (5..30):"));
            int c = Integer.parseInt(JOptionPane.showInputDialog("Столбцов (5..30):"));
            int m = Integer.parseInt(JOptionPane.showInputDialog("Мин:"));
            startNewGame(r, c, m, "Своя " + r + "x" + c);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Неверные данные: " + ex.getMessage());
        }
    }

    private void showRecords() {
        List<ScoreManager.Record> top = ScoreManager.getTop10(difficulty);
        StringBuilder sb = new StringBuilder("Топ-10: " + difficulty + "\n\n");
        if (top.isEmpty()) sb.append("Пока нет рекордов.");
        else for (var rec : top) sb.append(rec).append("\n");
        JOptionPane.showMessageDialog(this, sb.toString(), "Рекорды", JOptionPane.INFORMATION_MESSAGE);
    }
}