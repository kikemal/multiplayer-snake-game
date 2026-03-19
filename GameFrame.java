// File: GameFrame.java
// JFrame wrapper for the single-window local multiplayer game.

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class GameFrame extends JFrame {
    public GameFrame() {
        this.setTitle("Multiplayer Snake - Local 2 Player");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setResizable(false);

        GamePanel panel = new GamePanel();
        this.add(panel);
        this.pack();
        this.setLocationRelativeTo(null);
        this.setVisible(true);

        // Ensure key input works immediately in this window.
        SwingUtilities.invokeLater(panel::requestFocusInWindow);
    }
}
