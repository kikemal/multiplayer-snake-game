// File: GameThread.java
// Dedicated game loop thread to update movement and timing independently of UI events.

public class GameThread extends Thread {
    private final GamePanel panel;
    private final int delayMs;
    private volatile boolean running = true;

    public GameThread(GamePanel panel, int delayMs) {
        this.panel = panel;
        this.delayMs = delayMs;
        setName("GameThread");
    }

    @Override
    public void run() {
        // Multithreading note:
        // This thread updates game logic at a fixed rate.
        while (running) {
            panel.gameTick();
            try {
                Thread.sleep(delayMs);
            } catch (InterruptedException e) {
                interrupt();
                break;
            }
        }
    }

    public void shutdown() {
        running = false;
    }
}
