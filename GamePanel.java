// File: GamePanel.java
// Local 2-player snake game panel (single window, no networking).

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.Random;

public class GamePanel extends JPanel implements KeyListener {
    private static final int SCREEN_WIDTH = 600;
    private static final int SCREEN_HEIGHT = 600;
    private static final int UNIT_SIZE = 20;
    private static final int GAME_DELAY_MS = 100;

    private final Random random = new Random();

    private Snake player1Snake; // Arrow keys
    private Snake player2Snake; // WASD
    private Point food;
    private int player1Score;
    private int player2Score;
    private boolean gameOver;
    private boolean started;
    private boolean paused;

    private GameThread gameThread;

    public GamePanel() {
        this.setPreferredSize(new Dimension(SCREEN_WIDTH, SCREEN_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(this);

        startGame();
    }

    private void startGame() {
        // Two players in one window:
        // P1 (green): Arrow keys, starts left moving right.
        // P2 (red): WASD, starts right moving left.
        player1Snake = new Snake(140, 300, 4, 'R', UNIT_SIZE);
        player2Snake = new Snake(460, 300, 4, 'L', UNIT_SIZE);
        player1Score = 0;
        player2Score = 0;
        gameOver = false;
        started = false;
        paused = false;

        spawnFood();

        if (gameThread != null) {
            gameThread.shutdown();
        }
        gameThread = new GameThread(this, GAME_DELAY_MS);
        gameThread.start();

        // Force focus so controls work after start/restart.
        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    public void gameTick() {
        // One thread updates both snakes and repaints.
        if (!started || paused || gameOver) {
            repaint();
            return;
        }

        player1Snake.move(UNIT_SIZE);
        player2Snake.move(UNIT_SIZE);

        checkFoodFor(player1Snake, true);
        checkFoodFor(player2Snake, false);
        checkCollisions();
        repaint();
    }

    private void checkFoodFor(Snake snake, boolean isPlayer1) {
        if (!snake.isAlive()) {
            return;
        }
        Point head = snake.getHead();
        if (head.equals(food)) {
            snake.grow();
            if (isPlayer1) {
                player1Score++;
            } else {
                player2Score++;
            }
            spawnFood();
        }
    }

    private void spawnFood() {
        // Random food spawning aligned to the game grid.
        while (true) {
            int x = random.nextInt(SCREEN_WIDTH / UNIT_SIZE) * UNIT_SIZE;
            int y = random.nextInt(SCREEN_HEIGHT / UNIT_SIZE) * UNIT_SIZE;
            Point candidate = new Point(x, y);

            boolean onPlayer1 = player1Snake.occupies(candidate);
            boolean onPlayer2 = player2Snake.occupies(candidate);
            if (!onPlayer1 && !onPlayer2) {
                food = candidate;
                return;
            }
        }
    }

    private void checkCollisions() {
        checkSnakeDeath(player1Snake, player2Snake);
        checkSnakeDeath(player2Snake, player1Snake);
        gameOver = !player1Snake.isAlive() && !player2Snake.isAlive();
    }

    private void checkSnakeDeath(Snake current, Snake other) {
        if (!current.isAlive()) {
            return;
        }
        Point head = current.getHead();
        boolean wallHit = head.x < 0 || head.x >= SCREEN_WIDTH || head.y < 0 || head.y >= SCREEN_HEIGHT;
        boolean selfHit = current.hitsItself();
        boolean otherHit = false;

        for (Point part : other.getBodyCopy()) {
            if (head.equals(part)) {
                otherHit = true;
                break;
            }
        }
        if (wallHit || selfHit || otherHit) {
            current.setAlive(false);
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        drawFood(g);
        player1Snake.draw(g, Color.GREEN, UNIT_SIZE);
        player2Snake.draw(g, Color.RED, UNIT_SIZE);
        drawScores(g);

        if (!started && !gameOver) {
            drawStartMenu(g);
        }
        if (paused && started && !gameOver) {
            drawPaused(g);
        }
        if (gameOver) {
            drawGameOver(g);
        }
    }

    private void drawFood(Graphics g) {
        g.setColor(Color.WHITE);
        g.fillOval(food.x, food.y, UNIT_SIZE, UNIT_SIZE);
    }

    private void drawScores(Graphics g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("P1 (Arrows): " + player1Score, 20, 30);
        g.drawString("P2 (WASD): " + player2Score, 380, 30);
        g.setColor(Color.LIGHT_GRAY);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString("Controls: P1=Arrows, P2=WASD, Start=Enter, Pause=P, Restart=R", 20, 560);
    }

    private void drawStartMenu(Graphics g) {
        g.setColor(Color.CYAN);
        g.setFont(new Font("Arial", Font.BOLD, 34));
        g.drawString("Two Player Snake", 150, 240);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Press ENTER to Start", 200, 285);
    }

    private void drawPaused(Graphics g) {
        g.setColor(Color.ORANGE);
        g.setFont(new Font("Arial", Font.BOLD, 34));
        g.drawString("Paused", 240, 285);
        g.setFont(new Font("Arial", Font.BOLD, 18));
        g.drawString("Press P to Resume", 220, 320);
    }

    private void drawGameOver(Graphics g) {
        g.setColor(Color.YELLOW);
        g.setFont(new Font("Arial", Font.BOLD, 36));
        g.drawString("Game Over", 190, 260);
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.drawString("Press R to Restart", 210, 300);
        g.drawString("P1 Alive: " + player1Snake.isAlive() + " | P2 Alive: " + player2Snake.isAlive(), 130, 340);
    }

    @Override
    public void keyTyped(KeyEvent e) {
        // Not used.
    }

    @Override
    public void keyPressed(KeyEvent e) {
        switch (e.getKeyCode()) {
            case KeyEvent.VK_ENTER:
                if (!started) {
                    started = true;
                }
                break;
            case KeyEvent.VK_P:
                if (started && !gameOver) {
                    paused = !paused;
                }
                break;
            case KeyEvent.VK_UP:
                if (started && !paused && player1Snake.isAlive()) {
                    player1Snake.setDirection('U');
                }
                break;
            case KeyEvent.VK_DOWN:
                if (started && !paused && player1Snake.isAlive()) {
                    player1Snake.setDirection('D');
                }
                break;
            case KeyEvent.VK_LEFT:
                if (started && !paused && player1Snake.isAlive()) {
                    player1Snake.setDirection('L');
                }
                break;
            case KeyEvent.VK_RIGHT:
                if (started && !paused && player1Snake.isAlive()) {
                    player1Snake.setDirection('R');
                }
                break;
            case KeyEvent.VK_W:
                if (started && !paused && player2Snake.isAlive()) {
                    player2Snake.setDirection('U');
                }
                break;
            case KeyEvent.VK_S:
                if (started && !paused && player2Snake.isAlive()) {
                    player2Snake.setDirection('D');
                }
                break;
            case KeyEvent.VK_A:
                if (started && !paused && player2Snake.isAlive()) {
                    player2Snake.setDirection('L');
                }
                break;
            case KeyEvent.VK_D:
                if (started && !paused && player2Snake.isAlive()) {
                    player2Snake.setDirection('R');
                }
                break;
            case KeyEvent.VK_R:
                if (gameOver) {
                    startGame();
                }
                break;
            default:
                break;
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        // Not used.
    }
}
