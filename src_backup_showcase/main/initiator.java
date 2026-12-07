package main;

import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import javax.swing.JFrame;

public class initiator {
    static gamepanel window = new gamepanel();
    public static JFrame frame = new JFrame();
    private static boolean isFullscreen = true;

    public static void main(String[] args) {
        Thread thread = new Thread(window);
        frame.setTitle("DaDenAdventure");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                if (window != null && window.smg != null && window.smg.hasActiveSession
                        && window.smg.playstate instanceof GameStates.PlayState ps) {
                    save.SaveManager.save(ps);
                }
                System.exit(0);
            }
        });

        frame.add(window);
        applyWindowMode();
        frame.setVisible(true);
        window.requestFocusInWindow();
        thread.start();
    }

    public static void toggleFullscreen() {
        isFullscreen = !isFullscreen;
        frame.dispose();
        applyWindowMode();
        frame.setVisible(true);
        window.requestFocusInWindow();
    }

    private static void applyWindowMode() {
        if (isFullscreen) {
            frame.setUndecorated(true);
            frame.setResizable(true);
            Rectangle bounds = GraphicsEnvironment
                    .getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice()
                    .getDefaultConfiguration()
                    .getBounds();
            frame.setBounds(bounds);
            frame.setExtendedState(JFrame.MAXIMIZED_BOTH);
        } else {
            frame.setUndecorated(false);
            frame.setExtendedState(JFrame.NORMAL);
            frame.setResizable(false);
            frame.pack();
            frame.setLocationRelativeTo(null);
        }
    }
}
