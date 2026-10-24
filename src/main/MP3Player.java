package main;

import javazoom.jl.player.Player;
import java.io.FileInputStream;

public class MP3Player {
    private Player player;
    private Thread playerThread;

    public void play(String filePath) {
        stop();
        
        playerThread = new Thread(() -> {
            try {
                FileInputStream fis = new FileInputStream(filePath);
                player = new Player(fis);
                player.play();
            } catch (Exception e) {
                System.out.println("Lỗi phát nhạc: " + e.getMessage());
            }
        });
        playerThread.start();
    }

    public void stop() {
        if (player != null) {
            player.close();
            player = null;
        }
        if (playerThread != null) {
            playerThread.interrupt();
            playerThread = null;
        }
    }
}