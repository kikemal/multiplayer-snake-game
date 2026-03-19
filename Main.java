// File: Main.java
// Entry point for local 2-player snake (single window, no UDP).

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(GameFrame::new);
    }
}
