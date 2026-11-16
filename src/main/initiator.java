package main;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class initiator {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            gamepanel window = new gamepanel();
            JFrame frame = new JFrame("DaDenAdventure");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(window);
            frame.pack();
            frame.setResizable(false);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
            window.requestFocusInWindow();
            new Thread(window, "daden-game-loop").start();
        });
    }
}
