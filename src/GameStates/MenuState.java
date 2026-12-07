package GameStates;

import font.Fonts;
import main.gamepanel;
import save.SaveManager;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;

public class MenuState extends GameState {
    private static final String BG_PATH = "/Menu/menu_bg.png";

    private static final String[] OPTIONS_NO_SAVE   = { "Play", "Settings", "Quit" };
    private static final String[] OPTIONS_WITH_SAVE = { "Continue", "New Game", "Settings", "Quit" };
    private int selected = 0;

    private boolean inSettings = false;
    private int settingsSelected = 0;
    public int volume = 70;
    public int musicVolume = 40;
    public boolean showFPS = false;
    public boolean screenShake = true;

    private Font titleFont;
    private Font subFont;
    private Font itemFont;
    private Font hintFont;

    private BufferedImage bgImg;

    private int tick = 0;
    private boolean antidoubleclick = false;

    private static final int MENU_X = 72;
    private static final int TITLE_Y = 162;
    private static final int SUB_Y = 202;
    private static final int ITEM_START_Y = 268;
    private static final int ITEM_GAP = 44;

    private final double[][] pixelMotes = new double[22][5];

    public MenuState(StateManager smg, gamepanel gp) {
        super(smg, gp);
        loadFonts();
        loadAssets();
        initMotes();
    }

    private void loadFonts() {
        Fonts.loadFonts();
        titleFont = Fonts.get(Fonts.font6, Font.PLAIN, 92f);
        subFont   = Fonts.get(Fonts.font2, Font.PLAIN, 26f);
        itemFont  = Fonts.get(Fonts.font4, Font.PLAIN, 28f);
        hintFont  = Fonts.get(Fonts.font1, Font.PLAIN, 14f);
    }

    private void loadAssets() {
        bgImg = loadSafe(BG_PATH);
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

    private String[] currentMainOptions() {
        return SaveManager.hasSave() ? OPTIONS_WITH_SAVE : OPTIONS_NO_SAVE;
    }

    @Override
    public void enter() {
        inSettings = false;
        selected = 0;
        antidoubleclick = gp.mouseHandler.mouseClicked;
        gp.bgmPlayer.setVolume(musicVolume);
        gp.bgmPlayer.playLoop("/Music/menu.mp3");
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

        if (smg.isTransitioning()) {
            antidoubleclick = gp.mouseHandler.mouseClicked;
            return;
        }

        int mx = gp.mouseHandler.mouseX;
        int my = gp.mouseHandler.mouseY;
        String[] opts = inSettings ? settingsOptions() : currentMainOptions();

        for (int i = 0; i < opts.length; i++) {
            Rectangle r = getOptionHitbox(i);
            if (r.contains(mx, my)) {
                if (inSettings) settingsSelected = i;
                else selected = i;
                break;
            }
        }

        if (gp.mouseHandler.mouseClicked && !antidoubleclick) {
            for (int i = 0; i < opts.length; i++) {
                if (getOptionHitbox(i).contains(mx, my)) {
                    activateOption(i);
                    break;
                }
            }
        }
        antidoubleclick = gp.mouseHandler.mouseClicked;
    }

    private Rectangle getOptionHitbox(int index) {
        int baselineY = ITEM_START_Y + index * ITEM_GAP;
        return new Rectangle(MENU_X - 8, baselineY - 28, 340, 36);
    }

    public void handleKey(int code) {
        if (smg.isTransitioning()) return;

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
            } else if (settingsSelected == 1) {
                if (left)  { musicVolume = Math.max(0, musicVolume - 10); gp.bgmPlayer.setVolume(musicVolume); gp.playSound(entities.SoundURL.UI_CLICK); }
                if (right) { musicVolume = Math.min(100, musicVolume + 10); gp.bgmPlayer.setVolume(musicVolume); gp.playSound(entities.SoundURL.UI_CLICK); }
            } else if ((left || right) && (settingsSelected == 2 || settingsSelected == 3)) {
                activateOption(settingsSelected);
            }
            if (confirm) activateOption(settingsSelected);
            if (back) {
                inSettings = false;
                gp.playSound(entities.SoundURL.UI_CLICK);
            }
            return;
        }

        String[] mainOpts = currentMainOptions();
        if (up) {
            selected = (selected - 1 + mainOpts.length) % mainOpts.length;
            gp.playSound(entities.SoundURL.UI_CLICK);
        }
        if (down) {
            selected = (selected + 1) % mainOpts.length;
            gp.playSound(entities.SoundURL.UI_CLICK);
        }
        if (confirm) activateOption(selected);
    }

    private void activateOption(int index) {
        gp.playSound(entities.SoundURL.UI_CLICK);
        if (inSettings) {
            switch (index) {
                case 0 -> volume = (volume + 10) % 110;
                case 1 -> { musicVolume = (musicVolume + 10) % 110; gp.bgmPlayer.setVolume(musicVolume); }
                case 2 -> showFPS = !showFPS;
                case 3 -> screenShake = !screenShake;
                case 4 -> smg.changeState(smg.inventoryState);
                case 5 -> inSettings = false;
            }
            return;
        }

        String[] mainOpts = currentMainOptions();
        if (index < 0 || index >= mainOpts.length) return;
        String chosen = mainOpts[index];

        switch (chosen) {
            case "Continue" -> {
                if (smg.playstate instanceof PlayState ps && !smg.hasActiveSession) {
                    SaveManager.load(ps);
                }
                smg.changeStateWithTransition(smg.playstate, 30, 45);
            }
            case "Play", "New Game" -> {
                if (smg.hasActiveSession) {
                    smg.resetForNewGame();
                }
                smg.changeStateWithTransition(smg.introState, 30, 45);
            }
            case "Settings" -> { inSettings = true; settingsSelected = 0; }
            case "Quit" -> {
                if (smg.hasActiveSession && smg.playstate instanceof PlayState ps) {
                    SaveManager.save(ps);
                }
                System.exit(0);
            }
        }
    }

    private String[] settingsOptions() {
        return new String[] {
            "SFX Volume    < " + volume + "% >",
            "Music Volume  < " + musicVolume + "% >",
            "Show FPS: " + (showFPS ? "On" : "Off"),
            "Screen shake: " + (screenShake ? "On" : "Off"),
            "Inventory",
            "Back"
        };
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
        String subTitle  = inSettings ? "Game options" : "Adventure";

        g2.setFont(titleFont);
        drawBigTitleText(g2, mainTitle, MENU_X, TITLE_Y + bobY, new Color(242, 246, 255));

        g2.setFont(subFont);
        drawPixelText(g2, subTitle, MENU_X + 4, SUB_Y + bobY, new Color(245, 200, 95));

        String[] opts = inSettings ? settingsOptions() : currentMainOptions();
        int sel = inSettings ? settingsSelected : selected;

        g2.setFont(itemFont);
        for (int i = 0; i < opts.length; i++) {
            boolean isSel = (i == sel);
            int tx = MENU_X + (isSel ? 12 : 0);
            int ty = ITEM_START_Y + i * ITEM_GAP;

            String label = opts[i];
            Color textCol = isSel ? new Color(255, 225, 115) : new Color(222, 230, 244);

            if (isSel) {
                drawPixelText(g2, ">", MENU_X - 8, ty, new Color(255, 200, 80));
            }
            drawPixelText(g2, label, tx, ty, textCol);
        }

        g2.setFont(hintFont);
        String hint = inSettings
        ? "W/S or Mouse: Select  |  A/D: Change  |  ESC: Back"
        : "W/S or Mouse: Select  |  ENTER / Click: Confirm";
        drawPixelText(g2, hint, MENU_X, gp.height - 28, new Color(185, 200, 230));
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

    private void drawBigTitleText(Graphics2D g2, String text, int x, int y, Color color) {
        g2.setColor(new Color(10, 12, 20));
        for (int dx = -3; dx <= 3; dx++) {
            for (int dy = -3; dy <= 3; dy++) {
                if (dx != 0 || dy != 0) {
                    g2.drawString(text, x + dx, y + dy);
                }
            }
        }
        g2.drawString(text, x + 4, y + 4);
        g2.setColor(color);
        g2.drawString(text, x, y);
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
