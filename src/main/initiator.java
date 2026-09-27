package main;
import entities.*;
import states.*;
import javax.swing.JFrame;

public class initiator {
    static gamepanel window = new gamepanel();
    static JFrame frame = new JFrame();

    public static void main(String[] args) {
        Thread thread = new Thread(window);
        frame.add(window);
        frame.pack();
        frame.setTitle("DaDenAdventure");
        frame.setDefaultCloseOperation(3);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);
        thread.start();
    }
}