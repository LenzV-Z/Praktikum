import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.Random;
import java.util.prefs.Preferences;

public class flappypanel extends JPanel {
    private static final int BIRD_X = 92;
    private static final int BIRD_RADIUS = 14;
    private static final int PIPE_WIDTH = 62;
    private static final int PIPE_GAP = 158;
    private static final int PIPE_SPACING = 215;
    private static final int GROUND_HEIGHT = 36;

    private final GameView gameView = new GameView();
    private final JLabel instructions = new JLabel("Space / Up Arrow: flap    R: restart");
    private final Timer gameTimer;
    private final Random random = new Random();
    private final ArrayList<Pipe> pipes = new ArrayList<>();
    private final Preferences preferences = Preferences.userNodeForPackage(flappypanel.class);

    private GameState gameState = GameState.READY;
    private double birdY;
    private double birdVelocity;
    private int score;
    private int bestScore;

    public flappypanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Theme.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(10, 12, 8, 12));
        bestScore = preferences.getInt("flappy.best", 0);

        gameView.setPreferredSize(new Dimension(440, 500));
        gameView.setMaximumSize(new Dimension(440, 500));
        gameView.setBackground(Theme.BACKGROUND);
        gameView.setAlignmentX(Component.CENTER_ALIGNMENT);
        add(gameView);
        add(Box.createVerticalStrut(6));

        instructions.setAlignmentX(Component.CENTER_ALIGNMENT);
        instructions.setForeground(Theme.MUTED_TEXT);
        add(instructions);
        add(Box.createVerticalStrut(6));

        JButton restartButton = new JButton("Restart");
        restartButton.setBackground(Theme.ACCENT);
        restartButton.setForeground(Theme.BACKGROUND);
        restartButton.setFocusPainted(false);
        restartButton.setAlignmentX(Component.CENTER_ALIGNMENT);
        restartButton.addActionListener(e -> resetGame());
        add(restartButton);

        gameTimer = new Timer(20, e -> updateGame());
        installKeyBindings();
        resetGame();

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                SwingUtilities.invokeLater(() -> gameView.requestFocusInWindow());
                if (gameState == GameState.PLAYING) {
                    gameTimer.start();
                }
            }

            @Override
            public void componentHidden(ComponentEvent e) {
                gameTimer.stop();
            }
        });
    }

    private void installKeyBindings() {
        InputMap inputMap = gameView.getInputMap(JComponent.WHEN_FOCUSED);
        ActionMap actionMap = gameView.getActionMap();

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "flap");
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_UP, 0), "flap");
        actionMap.put("flap", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                flap();
            }
        });

        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_R, 0), "restart");
        actionMap.put("restart", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetGame();
            }
        });
    }

    private void flap() {
        if (gameState == GameState.GAME_OVER) {
            resetGame();
        }
        if (gameState == GameState.READY) {
            gameState = GameState.PLAYING;
            gameTimer.start();
        }
        birdVelocity = -7.4;
        gameView.repaint();
    }

    private void resetGame() {
        gameTimer.stop();
        gameState = GameState.READY;
        score = 0;
        birdVelocity = 0;
        birdY = gameView.getPreferredSize().height / 2.0;
        pipes.clear();
        pipes.add(createPipe(gameView.getPreferredSize().width + 36));
        pipes.add(createPipe(gameView.getPreferredSize().width + 36 + PIPE_SPACING));
        gameView.repaint();
        SwingUtilities.invokeLater(() -> gameView.requestFocusInWindow());
    }

    private Pipe createPipe(double x) {
        int groundY = gameView.getHeight() > 0
            ? gameView.getHeight() - GROUND_HEIGHT
            : gameView.getPreferredSize().height - GROUND_HEIGHT;
        int minGapTop = 48;
        int maxGapTop = Math.max(minGapTop, groundY - PIPE_GAP - 48);
        int gapTop = minGapTop + random.nextInt(maxGapTop - minGapTop + 1);
        return new Pipe(x, gapTop);
    }

    private void updateGame() {
        if (gameState != GameState.PLAYING) {
            return;
        }

        birdVelocity += 0.42;
        birdY += birdVelocity;

        Iterator<Pipe> iterator = pipes.iterator();
        while (iterator.hasNext()) {
            Pipe pipe = iterator.next();
            pipe.x -= 3.2;
            if (!pipe.passed && pipe.x + PIPE_WIDTH < BIRD_X) {
                pipe.passed = true;
                score++;
            }
            if (pipe.x + PIPE_WIDTH < 0) {
                iterator.remove();
            }
        }

        if (pipes.isEmpty() || pipes.get(pipes.size() - 1).x < gameView.getWidth() - PIPE_SPACING) {
            double nextX = pipes.isEmpty()
                ? gameView.getWidth()
                : pipes.get(pipes.size() - 1).x + PIPE_SPACING;
            pipes.add(createPipe(nextX));
        }

        if (hasCollision()) {
            gameState = GameState.GAME_OVER;
            gameTimer.stop();
            if (score > bestScore) {
                bestScore = score;
                preferences.putInt("flappy.best", bestScore);
            }
        }
        gameView.repaint();
    }

    private boolean hasCollision() {
        int groundY = gameView.getHeight() - GROUND_HEIGHT;
        if (birdY - BIRD_RADIUS < 0 || birdY + BIRD_RADIUS >= groundY) {
            return true;
        }

        Rectangle bird = new Rectangle(
            BIRD_X - BIRD_RADIUS,
            (int) birdY - BIRD_RADIUS,
            BIRD_RADIUS * 2,
            BIRD_RADIUS * 2
        );
        for (Pipe pipe : pipes) {
            Rectangle upperPipe = new Rectangle((int) pipe.x, 0, PIPE_WIDTH, pipe.gapTop);
            int lowerPipeY = pipe.gapTop + PIPE_GAP;
            Rectangle lowerPipe = new Rectangle(
                (int) pipe.x,
                lowerPipeY,
                PIPE_WIDTH,
                Math.max(0, groundY - lowerPipeY)
            );
            if (bird.intersects(upperPipe) || bird.intersects(lowerPipe)) {
                return true;
            }
        }
        return false;
    }

    private final class GameView extends JPanel {
        private GameView() {
            setFocusable(true);
            setBackground(Theme.BACKGROUND);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int groundY = getHeight() - GROUND_HEIGHT;
            paintPipes(g, groundY);
            paintGround(g, groundY);
            paintBird(g);
            paintScore(g);
            paintMessage(g);
            g.dispose();
        }

        private void paintPipes(Graphics2D g, int groundY) {
            g.setColor(Theme.ACCENT);
            for (Pipe pipe : pipes) {
                int x = (int) pipe.x;
                int lowerY = pipe.gapTop + PIPE_GAP;
                g.fillRoundRect(x, -10, PIPE_WIDTH, pipe.gapTop + 10, 8, 8);
                g.fillRoundRect(x - 5, pipe.gapTop - 18, PIPE_WIDTH + 10, 20, 6, 6);
                g.fillRoundRect(x, lowerY, PIPE_WIDTH, groundY - lowerY + 10, 8, 8);
                g.fillRoundRect(x - 5, lowerY, PIPE_WIDTH + 10, 20, 6, 6);
            }
        }

        private void paintGround(Graphics2D g, int groundY) {
            g.setColor(Theme.SURFACE);
            g.fillRect(0, groundY, getWidth(), GROUND_HEIGHT);
            g.setColor(Theme.ACCENT);
            g.fillRect(0, groundY, getWidth(), 7);
        }

        private void paintBird(Graphics2D g) {
            int y = (int) birdY;
            g.setColor(Theme.ACCENT);
            g.fillOval(BIRD_X - BIRD_RADIUS, y - BIRD_RADIUS, BIRD_RADIUS * 2, BIRD_RADIUS * 2);
            g.setColor(Theme.SURFACE);
            g.fillOval(BIRD_X - 9, y + 2, 13, 8);
            g.setColor(Theme.TEXT);
            g.fillOval(BIRD_X + 3, y - 7, 9, 9);
            g.setColor(Theme.BACKGROUND);
            g.fillOval(BIRD_X + 7, y - 4, 3, 3);
            g.setColor(Theme.ACCENT);
            int[] beakX = {BIRD_X + 12, BIRD_X + 22, BIRD_X + 12};
            int[] beakY = {y - 1, y + 3, y + 6};
            g.fillPolygon(beakX, beakY, 3);
        }

        private void paintScore(Graphics2D g) {
            g.setFont(new Font("SansSerif", Font.BOLD, 34));
            String scoreText = String.valueOf(score);
            FontMetrics metrics = g.getFontMetrics();
            int x = (getWidth() - metrics.stringWidth(scoreText)) / 2;
            g.setColor(new Color(0, 0, 0, 100));
            g.drawString(scoreText, x + 2, 48);
            g.setColor(Theme.TEXT);
            g.drawString(scoreText, x, 46);

            String bestText = "Best: " + bestScore;
            g.setFont(new Font("SansSerif", Font.BOLD, 16));
            metrics = g.getFontMetrics();
            g.setColor(Theme.TEXT);
            g.drawString(bestText, (getWidth() - metrics.stringWidth(bestText)) / 2, 70);
        }

        private void paintMessage(Graphics2D g) {
            if (gameState == GameState.PLAYING) {
                return;
            }

            String message = gameState == GameState.READY ? "Press SPACE to fly" : "Game over";
            g.setFont(new Font("SansSerif", Font.BOLD, 25));
            FontMetrics metrics = g.getFontMetrics();
            int x = (getWidth() - metrics.stringWidth(message)) / 2;
            int y = getHeight() / 2;
            g.setColor(new Color(0, 0, 0, 150));
            g.fillRoundRect(x - 18, y - 38, metrics.stringWidth(message) + 36, 54, 14, 14);
            g.setColor(Theme.TEXT);
            g.drawString(message, x, y);
            if (gameState == GameState.GAME_OVER) {
                String restart = "Press SPACE to retry";
                g.setFont(new Font("SansSerif", Font.PLAIN, 16));
                metrics = g.getFontMetrics();
                g.drawString(restart, (getWidth() - metrics.stringWidth(restart)) / 2, y + 27);
            }
        }
    }

    private static final class Pipe {
        private double x;
        private final int gapTop;
        private boolean passed;

        private Pipe(double x, int gapTop) {
            this.x = x;
            this.gapTop = gapTop;
        }
    }

    private enum GameState {
        READY,
        PLAYING,
        GAME_OVER
    }
}
