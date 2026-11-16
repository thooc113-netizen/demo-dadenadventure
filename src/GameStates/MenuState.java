package GameStates;

import main.gamepanel;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;

public class MenuState extends GameState {

    // Tự chỉnh đường dẫn asset theo thư mục res của bạn
    private static final String BG_PATH           = "/Menu/menu_bg.png";
    private static final String BTN_NAVY_PATH     = "/Menu/btn_navy_idle.png";
    private static final String BTN_GOLD_PATH     = "/Menu/btn_gold_selected.png";
    private static final String BTN_EMERALD_PATH  = "/Menu/btn_emerald_play.png";
    private static final String BTN_AMETHYST_PATH = "/Menu/btn_amethyst_music.png";
    private static final String BTN_CRIMSON_PATH  = "/Menu/btn_crimson_quit.png";

    private final String[] mainOptions = { "PLAY", "NEW GAME", "SETTINGS", "MUSIC", "QUIT" };
    private int selected = 0;

    private boolean inSettings = false;
    private int settingsSelected = 0;
    public int volume = 70;
    public boolean showFPS = false;
    public boolean screenShake = true;

    private Font titleFont;
    private Font subFont;
    private Font itemFont;
    private Font hintFont;

    private BufferedImage bgImg;
    private BufferedImage btnNavyImg;
    private BufferedImage btnGoldImg;
    private BufferedImage btnEmeraldImg;
    private BufferedImage btnAmethystImg;
    private BufferedImage btnCrimsonImg;

    private int tick = 0;
    private boolean antidoubleclick = false;

    private static final int MENU_X = 88;
    private static final int BTN_W = 350;
    private static final int BTN_H = 52;
    private static final int BTN_START_Y = 285;
    private static final int BTN_GAP = 66;

    private final double[][] pixelMotes = new double[22][5];

    public MenuState(StateManager smg, gamepanel gp) {
        super(smg, gp);
        loadFonts();
        loadAssets();
        initMotes();
    }

    private void loadFonts() {
        try (InputStream is = getClass().getResourceAsStream("/font/upheavtt.ttf")) {
            Font base = Font.createFont(Font.TRUETYPE_FONT, is);
            titleFont = base.deriveFont(Font.PLAIN, 64f);
            subFont   = base.deriveFont(Font.PLAIN, 24f);
            itemFont  = base.deriveFont(Font.PLAIN, 25f);
            hintFont  = base.deriveFont(Font.PLAIN, 15f);
        } catch (Exception e) {
            titleFont = new Font("Monospaced", Font.BOLD, 56);
            subFont   = new Font("Monospaced", Font.BOLD, 22);
            itemFont  = new Font("Monospaced", Font.BOLD, 24);
            hintFont  = new Font("Monospaced", Font.PLAIN, 14);
        }
    }

    private void loadAssets() {
        bgImg          = loadSafe(BG_PATH);
        btnNavyImg     = loadSafe(BTN_NAVY_PATH);
        btnGoldImg     = loadSafe(BTN_GOLD_PATH);
        btnEmeraldImg  = loadSafe(BTN_EMERALD_PATH);
        btnAmethystImg = loadSafe(BTN_AMETHYST_PATH);
        btnCrimsonImg  = loadSafe(BTN_CRIMSON_PATH);
    }

    private BufferedImage loadSafe(String path) {
        try (InputStream is = getClass().getResourceAsStream(path)) {
            if (is != null) return ImageIO.read(is);
        } catch (Exception ignored) {}
        return null;
    }

    private void initMotes() {
        for (int i = 0; i < pixelMotes.length; i++) {
            pixelMotes[i][0] = Math.random() * gp.width;
            pixelMotes[i][1] = Math.random() * gp.height;
            pixelMotes[i][2] = 0.25 + Math.random() * 0.40;
            pixelMotes[i][3] = Math.random() * Math.PI * 2;
            pixelMotes[i][4] = (i % 2 == 0) ? 4 : 2;
        }
    }

    @Override
    public void enter() {
        inSettings = false;
        selected = 0;
        mainOptions[0] = smg.canResume() ? "CONTINUE" : "PLAY";
        antidoubleclick = gp.mouseHandler.mouseClicked;
    }

    @Override
    public void update() {
        tick++;

        for (int i = 0; i < pixelMotes.length; i++) {
            pixelMotes[i][1] -= pixelMotes[i][2];
            if (pixelMotes[i][1] < -8) {
                pixelMotes[i][1] = gp.height + 8;
                pixelMotes[i][0] = Math.random() * gp.width;
            }
        }

        int mx = gp.mouseHandler.mouseX;
        int my = gp.mouseHandler.mouseY;
        String[] opts = inSettings ? settingsOptions() : mainOptions;

        for (int i = 0; i < opts.length; i++) {
            Rectangle r = getButtonRect(i, false);
            if (r.contains(mx, my)) {
                if (inSettings) settingsSelected = i;
                else selected = i;
                break;
            }
        }

        if (gp.mouseHandler.mouseClicked && !antidoubleclick) {
            for (int i = 0; i < opts.length; i++) {
                if (getButtonRect(i, false).contains(mx, my)) {
                    activateOption(i);
                    break;
                }
            }
        }
        antidoubleclick = gp.mouseHandler.mouseClicked;
    }

    private Rectangle getButtonRect(int index, boolean isSelected) {
        int xOffset = isSelected ? 10 : 0;
        return new Rectangle(MENU_X + xOffset, BTN_START_Y + index * BTN_GAP, BTN_W, BTN_H);
    }

    public void handleKey(int code) {
        boolean up      = code == KeyEvent.VK_W || code == KeyEvent.VK_UP;
        boolean down    = code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN;
        boolean left    = code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT;
        boolean right   = code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT;
        boolean confirm = code == KeyEvent.VK_ENTER || code == KeyEvent.VK_SPACE;
        boolean back    = code == KeyEvent.VK_ESCAPE;

        if (inSettings) {
            String[] opts = settingsOptions();
            if (up) {
                settingsSelected = (settingsSelected - 1 + opts.length) % opts.length;
                gp.playSound(entities.SoundURL.UI_CLICK);
            }
            if (down) {
                settingsSelected = (settingsSelected + 1) % opts.length;
                gp.playSound(entities.SoundURL.UI_CLICK);
            }
            if (settingsSelected == 0) {
                if (left)  { volume = Math.max(0, volume - 10); gp.playSound(entities.SoundURL.UI_CLICK); }
                if (right) { volume = Math.min(100, volume + 10); gp.playSound(entities.SoundURL.UI_CLICK); }
            } else if ((left || right) && (settingsSelected == 1 || settingsSelected == 2)) {
                activateOption(settingsSelected);
            }
            if (confirm) activateOption(settingsSelected);
            if (back) {
                inSettings = false;
                gp.playSound(entities.SoundURL.UI_CLICK);
            }
            return;
        }

        if (up) {
            selected = (selected - 1 + mainOptions.length) % mainOptions.length;
            gp.playSound(entities.SoundURL.UI_CLICK);
        }
        if (down) {
            selected = (selected + 1) % mainOptions.length;
            gp.playSound(entities.SoundURL.UI_CLICK);
        }
        if (confirm) activateOption(selected);
        if (back && smg.canResume()) smg.resume();
    }

    private void activateOption(int index) {
        gp.playSound(entities.SoundURL.UI_CLICK);
        if (inSettings) {
            switch (index) {
                case 0 -> volume = (volume + 10) % 110;
                case 1 -> showFPS = !showFPS;
                case 2 -> screenShake = !screenShake;
                case 3 -> smg.changeState(smg.inventoryState);
                case 4 -> inSettings = false;
            }
            return;
        }

        switch (index) {
            case 0 -> { if (smg.canResume()) smg.resume(); else smg.newGame(); }
            case 1 -> smg.newGame();
            case 2 -> { inSettings = true; settingsSelected = 0; }
            case 3 -> smg.changeState(smg.spotifyState);
            case 4 -> System.exit(0);
        }
    }

    private String[] settingsOptions() {
        return new String[] {
            "VOLUME  < " + volume + "% >",
            "SHOW FPS: " + (showFPS ? "ON" : "OFF"),
            "SCREEN SHAKE: " + (screenShake ? "ON" : "OFF"),
            "INVENTORY",
            "BACK"
        };
    }

    private BufferedImage getButtonSprite(int index, boolean isSelected) {
        if (isSelected && btnGoldImg != null) return btnGoldImg;

        if (!inSettings) {
            return switch (index) {
                case 0 -> (btnEmeraldImg != null) ? btnEmeraldImg : btnNavyImg;
                case 1 -> btnNavyImg;
                case 3 -> (btnAmethystImg != null) ? btnAmethystImg : btnNavyImg;
                case 4 -> (btnCrimsonImg != null) ? btnCrimsonImg : btnNavyImg;
                default -> btnNavyImg;
            };
        } else {
            return switch (index) {
                case 0, 3 -> btnNavyImg;
                case 1, 2 -> (btnAmethystImg != null) ? btnAmethystImg : btnNavyImg;
                case 4 -> (btnCrimsonImg != null) ? btnCrimsonImg : btnNavyImg;
                default -> btnNavyImg;
            };
        }
    }

    @Override
    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        if (bgImg != null) {
            g2.drawImage(bgImg, 0, 0, gp.width, gp.height, null);
        } else {
            g2.setColor(new Color(22, 26, 56));
            g2.fillRect(0, 0, gp.width, gp.height);
        }

        drawPixelMotes(g2);

        int bobY = (int) (Math.sin(tick * 0.04) * 3);
        String mainTitle = inSettings ? "SETTINGS" : "DA DEN";
        String subTitle  = inSettings ? "GAME OPTIONS" : "ADVENTURE";

        g2.setFont(titleFont);
        drawPixelText(g2, mainTitle, MENU_X, 148 + bobY, new Color(225, 235, 255));

        g2.setFont(subFont);
        drawPixelText(g2, subTitle, MENU_X + 4, 186 + bobY, new Color(245, 200, 95));

        g2.setColor(new Color(245, 200, 95));
        g2.fillRect(MENU_X, 208, 220, 4);

        String[] opts = inSettings ? settingsOptions() : mainOptions;
        int sel = inSettings ? settingsSelected : selected;

        g2.setFont(itemFont);
        FontMetrics fm = g2.getFontMetrics();

        for (int i = 0; i < opts.length; i++) {
            boolean isSel = (i == sel);
            Rectangle r = getButtonRect(i, isSel);
            BufferedImage btnImg = getButtonSprite(i, isSel);

            if (btnImg != null) {
                g2.drawImage(btnImg, r.x, r.y, r.width, r.height, null);
            } else {
                g2.setColor(isSel ? new Color(30, 55, 120) : new Color(16, 22, 42));
                g2.fillRect(r.x, r.y, r.width, r.height);
                g2.setColor(isSel ? new Color(245, 200, 95) : new Color(110, 125, 160));
                g2.drawRect(r.x, r.y, r.width, r.height);
            }

            String label = isSel ? ("> " + opts[i] + " <") : opts[i];
            int tw = fm.stringWidth(label);
            int tx = r.x + (r.width - tw) / 2;
            int ty = r.y + (r.height - fm.getHeight()) / 2 + fm.getAscent();

            Color textCol = isSel ? new Color(255, 230, 120) : new Color(215, 225, 245);
            drawPixelText(g2, label, tx, ty, textCol);
        }

        g2.setFont(hintFont);
        String hint = inSettings
                ? "W/S or Mouse: Select  |  A/D: Change  |  ESC: Back"
                : "W/S or Mouse: Select  |  ENTER / Click: Confirm";
        drawPixelText(g2, hint, MENU_X, gp.height - 32, new Color(185, 200, 230));
    }

    private void drawPixelMotes(Graphics2D g2) {
        Composite oldComp = g2.getComposite();
        for (int i = 0; i < pixelMotes.length; i++) {
            float alpha = 0.25f + 0.35f * (float) (0.5 + 0.5 * Math.sin(tick * 0.05 + pixelMotes[i][3]));
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2.setColor((i % 3 == 0) ? new Color(255, 225, 130) : new Color(185, 215, 255));
            int sz = (int) pixelMotes[i][4];
            g2.fillRect((int) pixelMotes[i][0], (int) pixelMotes[i][1], sz, sz);
        }
        g2.setComposite(oldComp);
    }

    private void drawPixelText(Graphics2D g2, String text, int x, int y, Color color) {
        g2.setColor(Color.BLACK);
        g2.drawString(text, x + 2, y + 2);
        g2.drawString(text, x - 1, y);
        g2.drawString(text, x + 1, y);
        g2.drawString(text, x, y - 1);
        g2.drawString(text, x, y + 1);
        g2.setColor(color);
        g2.drawString(text, x, y);
    }
}
