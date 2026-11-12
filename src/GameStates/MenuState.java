package GameStates;

import main.gamepanel;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.io.InputStream;

public class MenuState extends GameState {

    private final String[] mainOptions = { "PLAY", "SETTINGS", "MUSIC", "QUIT" };
    private int selected = 0;

    private boolean inSettings = false;
    private int settingsSelected = 0;
    public int volume = 70;
    public boolean showFPS = false;
    public boolean screenShake = true;

    private Font titleFont;
    private Font itemFont;
    private int tick = 0;

    public MenuState(StateManager smg, gamepanel gp) {
        super(smg, gp);
        try {
            InputStream is = getClass().getResourceAsStream("/font/upheavtt.ttf");
            Font base = Font.createFont(Font.TRUETYPE_FONT, is);
            titleFont = base.deriveFont(Font.PLAIN, 96f);
            itemFont = base.deriveFont(Font.PLAIN, 40f);
        } catch (Exception e) {
            titleFont = new Font("Monospaced", Font.BOLD, 96);
            itemFont = new Font("Monospaced", Font.BOLD, 40);
        }
    }

    @Override
    public void enter() {
        inSettings = false;
    }

    @Override
    public void update() {
        tick++;
    }

    public void handleKey(int code) {
        boolean up = code == KeyEvent.VK_W || code == KeyEvent.VK_UP;
        boolean down = code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN;
        boolean left = code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT;
        boolean right = code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT;
        boolean confirm = code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE;
        boolean back = code == KeyEvent.VK_ESCAPE;

        if (inSettings) {
            String[] opts = settingsOptions();
            if (up) settingsSelected = (settingsSelected - 1 + opts.length) % opts.length;
            if (down) settingsSelected = (settingsSelected + 1) % opts.length;
            switch (settingsSelected) {
                case 0: // volume
                    if (left) volume = Math.max(0, volume - 10);
                    if (right) volume = Math.min(100, volume + 10);
                    break;
                case 1:
                    if (confirm || left || right) showFPS = !showFPS;
                    break;
                case 2:
                    if (confirm || left || right) screenShake = !screenShake;
                    break;
                case 3: // inventory
                    if (confirm) smg.changeState(smg.inventoryState);
                    break;
                case 4:
                    if (confirm) inSettings = false;
                    break;
            }
            if (back) inSettings = false;
            return;
        }

        if (up) selected = (selected - 1 + mainOptions.length) % mainOptions.length;
        if (down) selected = (selected + 1) % mainOptions.length;
        if (confirm) {
            switch (selected) {
                case 0: smg.changeState(smg.playstate); break;
                case 1: inSettings = true; settingsSelected = 0; break;
                case 2: smg.changeState(smg.spotifyState); break;
                case 3: System.exit(0); break;
            }
        }
    }

    private String[] settingsOptions() {
        return new String[] {
            "VOLUME  < " + volume + " >",
            "SHOW FPS  " + (showFPS ? "ON" : "OFF"),
            "SCREEN SHAKE  " + (screenShake ? "ON" : "OFF"),
            "INVENTORY",
            "BACK"
        };
    }

    @Override
    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setPaint(new GradientPaint(0, 0, new Color(15, 10, 30), 0, gp.height, new Color(50, 15, 40)));
        g2.fillRect(0, 0, gp.width, gp.height);

        String title = inSettings ? "SETTINGS" : "DA DEN ADVENTURE";
        g2.setFont(titleFont);
        int titleY = 180 + (int) (Math.sin(tick * 0.05) * 6);
        g2.setColor(new Color(0, 0, 0, 150));
        drawCentered(g2, title, titleY + 5);
        g2.setColor(new Color(230, 200, 120));
        drawCentered(g2, title, titleY);

        String[] opts = inSettings ? settingsOptions() : mainOptions;
        int sel = inSettings ? settingsSelected : selected;
        g2.setFont(itemFont);
        int startY = 340;
        for (int i = 0; i < opts.length; i++) {
            int y = startY + i * 65;
            if (i == sel) {
                g2.setColor(new Color(255, 255, 255, 30));
                g2.fillRoundRect(gp.width / 2 - 220, y - 42, 440, 56, 16, 16);
                g2.setColor(new Color(255, 220, 100));
                drawCentered(g2, "> " + opts[i] + " <", y);
            } else {
                g2.setColor(new Color(180, 180, 200));
                drawCentered(g2, opts[i], y);
            }
        }
        
        g2.setFont(itemFont.deriveFont(18f));
        g2.setColor(new Color(150, 150, 170));
        drawCentered(g2, inSettings ? "W/S: move   A/D: change   ESC: back"
                                    : "W/S: move   ENTER: select", gp.height - 40);
    }

    private void drawCentered(Graphics2D g2, String s, int y) {
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(s, (gp.width - fm.stringWidth(s)) / 2, y);
    }
}