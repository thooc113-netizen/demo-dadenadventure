package GameStates;

import main.MP3Player;
import main.MusicManager;
import main.gamepanel;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.io.InputStream;
import java.awt.Font;
public class SpotifyState extends GameState {
    public MP3Player mp3Player;
    private MusicManager musicManager;
    private String searchInput = "";
    private int selectedIndex = 0;
    Font gameFont;

    public SpotifyState(StateManager sm, gamepanel gp) {
        super(sm, gp);
        mp3Player = new MP3Player();
        musicManager = new MusicManager("Music");
        if (gameFont == null) {
            try {

                InputStream is = getClass().getResourceAsStream("/font/upheavtt.ttf");

                Font baseFont = Font.createFont(Font.TRUETYPE_FONT, is);

                gameFont = baseFont.deriveFont(Font.PLAIN, 32f);

            } catch (Exception e) {
                System.out.println();
            }
        }
    }

    @Override
    public void update() {
    }

    @Override
    public void draw(Graphics g) {
        g.setColor(new Color(20, 20, 20, 240));
        g.fillRect(50, 50, gp.width - 100, gp.height - 100);

        g.setColor(new Color(30, 215, 96));
        g.setFont(gameFont.deriveFont(Font.PLAIN , 20));
        g.drawString("Music Library", 80, 100);

        g.setColor(Color.WHITE);
        g.setFont(gameFont.deriveFont(Font.PLAIN , 20));
        g.drawString("Search: " + searchInput + "_", 80, 150);
        g.setColor(Color.GRAY);
        g.drawLine(80, 170, gp.width - 80, 170);

        int maxDisplay = Math.min(10, musicManager.searchResults.size());
        g.setFont(gameFont.deriveFont(Font.PLAIN , 20));
        
        for (int i = 0; i < maxDisplay; i++) {
            int yPos = 210 + (i * 35);
            if (i == selectedIndex) {
                g.setColor(new Color(30, 215, 96));
                g.drawString("> " + musicManager.trackLabel(musicManager.searchResults.get(i)), 80, yPos);
            } else {
                g.setColor(Color.LIGHT_GRAY);
                g.drawString("  " + musicManager.trackLabel(musicManager.searchResults.get(i)), 80, yPos);
            }
        }
    }

    public void handleTyping(int keyCode, char keyChar) {
        if (keyCode == KeyEvent.VK_BACK_SPACE && searchInput.length() > 0) {
            searchInput = searchInput.substring(0, searchInput.length() - 1);
            musicManager.search(searchInput);
            selectedIndex = 0;
        } else if (keyCode == KeyEvent.VK_ENTER) {
            if (!musicManager.searchResults.isEmpty()) {
                String path = musicManager.searchResults.get(selectedIndex).getAbsolutePath();
                mp3Player.play(path);
            }
        } else if (keyCode == KeyEvent.VK_UP) {
            if (selectedIndex > 0) selectedIndex--;
        } else if (keyCode == KeyEvent.VK_DOWN) {
            if (selectedIndex < Math.min(10, musicManager.searchResults.size()) - 1) selectedIndex++;
        } else if (Character.isLetterOrDigit(keyChar) || keyChar == ' ') {
            searchInput += keyChar;
            musicManager.search(searchInput);
            selectedIndex = 0;
        }
    }
}