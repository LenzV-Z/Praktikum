import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.prefs.Preferences;

public class memorypanel extends JPanel {
    private static final String[] SYMBOLS = {
        "☺️", "❤️", "👻", "🐮", "👾", "🎲", "😤", "🍄", "⭐", "🐸", "🍓", "😏", "🐯", "🐡", "🍀", "🍥", "🐱", "🍎"
    };
    private static final Difficulty[] DIFFICULTIES = {
        new Difficulty("Easy", 3, 2),
        new Difficulty("Medium", 4, 4),
        new Difficulty("Hard", 6, 6)
    };

    private final JComboBox<String> difficultySelector =
        new JComboBox<>(new String[] {"Easy", "Medium", "Hard"});
    private final JLabel timeLabel = new JLabel("Time: 0s");
    private final JLabel bestLabel = new JLabel();
    private final JLabel statusLabel = new JLabel("Find all matching pairs.", SwingConstants.CENTER);
    private final JPanel boardPanel = new JPanel();
    private final Preferences preferences = Preferences.userNodeForPackage(memorypanel.class);
    private final Timer clockTimer;
    private final Timer hideCardsTimer;

    private JButton[] cards = new JButton[0];
    private String[] cardValues = new String[0];
    private boolean[] matchedCards = new boolean[0];
    private int firstCard = -1;
    private int matchedPairs;
    private int elapsedSeconds;
    private boolean boardLocked;

    public memorypanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        JLabel title = new JLabel("Memory Card");
        title.setFont(new Font("SansSerif", Font.BOLD, 26));
        title.setForeground(Theme.TEXT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(title);
        add(Box.createVerticalStrut(10));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 4));
        controls.setBackground(Theme.BACKGROUND);
        JLabel difficultyLabel = new JLabel("Difficulty:");
        difficultyLabel.setForeground(Theme.MUTED_TEXT);
        controls.add(difficultyLabel);
        difficultySelector.setBackground(Theme.SURFACE);
        difficultySelector.setForeground(Theme.TEXT);
        controls.add(difficultySelector);
        timeLabel.setForeground(Theme.TEXT);
        controls.add(timeLabel);
        add(controls);

        bestLabel.setForeground(Theme.ACCENT);
        bestLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(bestLabel);
        add(Box.createVerticalStrut(8));

        boardPanel.setBackground(Theme.BACKGROUND);
        boardPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(boardPanel);
        add(Box.createVerticalStrut(8));

        statusLabel.setForeground(Theme.TEXT);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(statusLabel);
        add(Box.createVerticalStrut(8));

        JButton newGameButton = new JButton("New Game");
        newGameButton.setBackground(Theme.ACCENT);
        newGameButton.setForeground(Theme.BACKGROUND);
        newGameButton.setFocusPainted(false);
        newGameButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        newGameButton.addActionListener(e -> startNewGame());
        add(newGameButton);

        clockTimer = new Timer(1000, e -> {
            elapsedSeconds++;
            updateTimeLabel();
        });
        hideCardsTimer = new Timer(800, e -> hideUnmatchedCards());
        hideCardsTimer.setRepeats(false);
        difficultySelector.addActionListener(e -> startNewGame());
        startNewGame();
    }

    private void startNewGame() {
        clockTimer.stop();
        hideCardsTimer.stop();
        elapsedSeconds = 0;
        firstCard = -1;
        matchedPairs = 0;
        boardLocked = false;
        updateTimeLabel();
        statusLabel.setText("Find all matching pairs.");

        Difficulty difficulty = selectedDifficulty();
        updateBestLabel(difficulty);
        cardValues = createShuffledDeck(difficulty.pairs);
        cards = new JButton[cardValues.length];
        matchedCards = new boolean[cardValues.length];
        boardPanel.removeAll();
        boardPanel.setLayout(new GridLayout(difficulty.rows, difficulty.columns, 6, 6));
        boardPanel.setPreferredSize(new Dimension(difficulty.columns * 64, difficulty.rows * 64));
        boardPanel.setMaximumSize(boardPanel.getPreferredSize());

        for (int i = 0; i < cards.length; i++) {
            final int cardIndex = i;
            JButton card = new JButton("?");
            card.setFont(new Font("SansSerif", Font.BOLD, 22));
            card.setBackground(Theme.SURFACE);
            card.setForeground(Theme.TEXT);
            card.setFocusPainted(false);
            card.setOpaque(true);
            card.addActionListener(e -> revealCard(cardIndex));
            cards[i] = card;
            boardPanel.add(card);
        }

        boardPanel.revalidate();
        boardPanel.repaint();
        revalidate();
        repaint();
    }

    private void revealCard(int index) {
        if (boardLocked || matchedCards[index] || index == firstCard) {
            return;
        }

        if (!clockTimer.isRunning()) {
            clockTimer.start();
        }

        cards[index].setText(cardValues[index]);
        if (firstCard < 0) {
            firstCard = index;
            return;
        }

        if (cardValues[firstCard].equals(cardValues[index])) {
            matchedCards[firstCard] = true;
            matchedCards[index] = true;
            cards[firstCard].setBackground(Theme.MATCHED);
            cards[index].setBackground(Theme.MATCHED);
            cards[firstCard].setForeground(Theme.TEXT);
            cards[index].setForeground(Theme.TEXT);
            firstCard = -1;
            matchedPairs++;
            if (matchedPairs == cardValues.length / 2) {
                finishGame();
            }
        } else {
            boardLocked = true;
            hideCardsTimer.start();
        }
    }

    private void hideUnmatchedCards() {
        for (int i = 0; i < cards.length; i++) {
            if (!matchedCards[i]) {
                cards[i].setText("?");
            }
        }
        firstCard = -1;
        boardLocked = false;
    }

    private void finishGame() {
        clockTimer.stop();
        statusLabel.setText("You matched every pair in " + formatTime(elapsedSeconds) + "!");

        Difficulty difficulty = selectedDifficulty();
        String key = preferenceKey(difficulty);
        int bestTime = preferences.getInt(key, -1);
        if (bestTime < 0 || elapsedSeconds < bestTime) {
            preferences.putInt(key, elapsedSeconds);
            statusLabel.setText("New best time: " + formatTime(elapsedSeconds) + "!");
            updateBestLabel(difficulty);
        }
    }

    private String[] createShuffledDeck(int pairCount) {
        List<String> values = new ArrayList<>();
        for (int i = 0; i < pairCount; i++) {
            values.add(SYMBOLS[i]);
            values.add(SYMBOLS[i]);
        }
        Collections.shuffle(values);
        return values.toArray(new String[0]);
    }

    private Difficulty selectedDifficulty() {
        String selected = (String) difficultySelector.getSelectedItem();
        for (Difficulty difficulty : DIFFICULTIES) {
            if (difficulty.name.equals(selected)) {
                return difficulty;
            }
        }
        return DIFFICULTIES[0];
    }

    private void updateBestLabel(Difficulty difficulty) {
        int bestTime = preferences.getInt(preferenceKey(difficulty), -1);
        bestLabel.setText("Best: " + (bestTime < 0 ? "--" : formatTime(bestTime)));
    }

    private void updateTimeLabel() {
        timeLabel.setText("Time: " + formatTime(elapsedSeconds));
    }

    private String preferenceKey(Difficulty difficulty) {
        return "memory.best." + difficulty.name.toLowerCase();
    }

    private String formatTime(int seconds) {
        int minutes = seconds / 60;
        int remainingSeconds = seconds % 60;
        return minutes == 0 ? remainingSeconds + "s" : minutes + "m " + remainingSeconds + "s";
    }

    private static final class Difficulty {
        private final String name;
        private final int rows;
        private final int columns;
        private final int pairs;

        private Difficulty(String name, int rows, int columns) {
            this.name = name;
            this.rows = rows;
            this.columns = columns;
            this.pairs = rows * columns / 2;
        }
    }
}
