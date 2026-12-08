import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class xoxpanel extends JPanel {
    private static final int BOARD_SIZE = 3;
    private static final int[][] WINNING_LINES = {
        {0, 1, 2}, {3, 4, 5}, {6, 7, 8},
        {0, 3, 6}, {1, 4, 7}, {2, 5, 8},
        {0, 4, 8}, {2, 4, 6}
    };

    private final JButton[] cells = new JButton[BOARD_SIZE * BOARD_SIZE];
    private final char[] board = new char[BOARD_SIZE * BOARD_SIZE];
    private final JLabel status = new JLabel("Player X's turn", SwingConstants.CENTER);
    private final JLabel score = new JLabel("X wins: 0    O wins: 0", SwingConstants.CENTER);
    private final JComboBox<String> modeSelector = new JComboBox<>(
        new String[] {"Two Players", "Vs Computer - Easy", "Vs Computer - Smart"}
    );
    private final Timer computerTimer = new Timer(350, e -> playComputerTurn());
    private final Random random = new Random();

    private char currentPlayer = 'X';
    private int xWins;
    private int oWins;
    private int[] winningLine;
    private boolean gameOver;
    private boolean computerThinking;

    public xoxpanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        computerTimer.setRepeats(false);

        JLabel title = new JLabel("Tic Tac Toe");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(title);
        add(Box.createVerticalStrut(8));

        JPanel modePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        modePanel.setBackground(Theme.BACKGROUND);
        JLabel modeLabel = new JLabel("Mode:");
        modeLabel.setForeground(Theme.MUTED_TEXT);
        modePanel.add(modeLabel);
        modeSelector.setBackground(Theme.SURFACE);
        modeSelector.setForeground(Theme.TEXT);
        modePanel.add(modeSelector);
        modePanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(modePanel);
        add(Box.createVerticalStrut(6));

        status.setFont(new Font("SansSerif", Font.BOLD, 20));
        status.setForeground(Theme.TEXT);
        status.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(status);
        add(Box.createVerticalStrut(6));

        score.setFont(new Font("SansSerif", Font.PLAIN, 16));
        score.setForeground(Theme.MUTED_TEXT);
        score.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(score);
        add(Box.createVerticalStrut(12));

        JPanel boardPanel = new JPanel(new GridLayout(BOARD_SIZE, BOARD_SIZE, 6, 6));
        boardPanel.setBackground(Theme.BACKGROUND);
        boardPanel.setPreferredSize(new Dimension(320, 320));
        boardPanel.setMaximumSize(new Dimension(320, 320));
        boardPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        for (int i = 0; i < cells.length; i++) {
            final int cellIndex = i;
            JButton cell = new JButton("");
            cell.setFont(new Font("SansSerif", Font.BOLD, 58));
            cell.setFocusPainted(false);
            cell.setOpaque(true);
            cell.setBorderPainted(false);
            cell.addActionListener(e -> playMove(cellIndex));
            cells[i] = cell;
            boardPanel.add(cell);
        }
        add(boardPanel);
        add(Box.createVerticalStrut(12));

        JButton resetButton = new JButton("New Game");
        resetButton.setBackground(Theme.ACCENT);
        resetButton.setForeground(Theme.BACKGROUND);
        resetButton.setFocusPainted(false);
        resetButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        resetButton.addActionListener(e -> resetGame());
        add(resetButton);

        modeSelector.addActionListener(e -> resetGame());
        resetGame();
    }

    private void playMove(int index) {
        if (gameOver || computerThinking || board[index] != '\0') {
            return;
        }

        makeMove(index, currentPlayer);
        if (gameOver) {
            return;
        }

        if (isComputerMode() && currentPlayer == 'X') {
            computerThinking = true;
            status.setText("Computer is thinking...");
            computerTimer.restart();
        } else {
            currentPlayer = currentPlayer == 'X' ? 'O' : 'X';
            updateTurnStatus();
        }
    }

    private void playComputerTurn() {
        computerThinking = false;
        if (gameOver) {
            return;
        }

        int move = isSmartComputer() ? chooseSmartMove() : chooseRandomMove();
        if (move >= 0) {
            makeMove(move, 'O');
        }
        if (!gameOver) {
            currentPlayer = 'X';
            updateTurnStatus();
        }
    }

    private void makeMove(int index, char player) {
        board[index] = player;
        cells[index].setText(String.valueOf(player));
        cells[index].setForeground(player == 'X' ? Theme.X_MARK : Theme.O_MARK);

        if (hasWinner()) {
            if (player == 'X') {
                xWins++;
            } else {
                oWins++;
            }
            score.setText("X wins: " + xWins + "    O wins: " + oWins);
            status.setText(isComputerMode() && player == 'O' ? "Computer wins!" : "Player " + player + " wins!");
            gameOver = true;
            computerThinking = false;
            highlightWinningLine();
        } else if (isBoardFull()) {
            status.setText("It's a draw!");
            gameOver = true;
            computerThinking = false;
        }
    }

    private boolean hasWinner() {
        winningLine = null;
        for (int[] line : WINNING_LINES) {
            char mark = board[line[0]];
            if (mark != '\0' && mark == board[line[1]] && mark == board[line[2]]) {
                winningLine = line;
                return true;
            }
        }
        return false;
    }

    private void highlightWinningLine() {
        if (winningLine == null) {
            return;
        }
        for (int index : winningLine) {
            cells[index].setBackground(Theme.WIN_HIGHLIGHT);
        }
    }

    private boolean isBoardFull() {
        for (char mark : board) {
            if (mark == '\0') {
                return false;
            }
        }
        return true;
    }

    private int chooseRandomMove() {
        List<Integer> available = getEmptyCells();
        if (available.isEmpty()) {
            return -1;
        }
        return available.get(random.nextInt(available.size()));
    }

    private int chooseSmartMove() {
        int winningMove = findWinningMove('O');
        if (winningMove >= 0) {
            return winningMove;
        }

        int blockingMove = findWinningMove('X');
        if (blockingMove >= 0) {
            return blockingMove;
        }

        if (board[4] == '\0') {
            return 4;
        }

        List<Integer> corners = new ArrayList<>();
        for (int index : new int[] {0, 2, 6, 8}) {
            if (board[index] == '\0') {
                corners.add(index);
            }
        }
        if (!corners.isEmpty()) {
            return corners.get(random.nextInt(corners.size()));
        }
        return chooseRandomMove();
    }

    private int findWinningMove(char player) {
        for (int i = 0; i < board.length; i++) {
            if (board[i] != '\0') {
                continue;
            }
            board[i] = player;
            boolean wins = hasLineFor(player);
            board[i] = '\0';
            if (wins) {
                return i;
            }
        }
        return -1;
    }

    private boolean hasLineFor(char player) {
        for (int[] line : WINNING_LINES) {
            if (board[line[0]] == player && board[line[1]] == player && board[line[2]] == player) {
                return true;
            }
        }
        return false;
    }

    private List<Integer> getEmptyCells() {
        List<Integer> available = new ArrayList<>();
        for (int i = 0; i < board.length; i++) {
            if (board[i] == '\0') {
                available.add(i);
            }
        }
        return available;
    }

    private boolean isComputerMode() {
        return modeSelector.getSelectedIndex() != 0;
    }

    private boolean isSmartComputer() {
        return modeSelector.getSelectedIndex() == 2;
    }

    private void updateTurnStatus() {
        if (isComputerMode()) {
            status.setText(currentPlayer == 'X' ? "Your turn (X)" : "Computer's turn (O)");
        } else {
            status.setText("Player " + currentPlayer + "'s turn");
        }
    }

    private void resetGame() {
        computerTimer.stop();
        for (int i = 0; i < cells.length; i++) {
            board[i] = '\0';
            cells[i].setText("");
            cells[i].setForeground(Theme.TEXT);
            cells[i].setBackground(Theme.SURFACE);
        }
        currentPlayer = 'X';
        winningLine = null;
        gameOver = false;
        computerThinking = false;
        updateTurnStatus();
    }
}
