package GameStates;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;

import entities.Playertest;
import main.gamepanel;

public class JeweryState extends GameState {
    public enum JeweryTabState {
        SOCKET_GEM,
        FUSE_GEM
    }

    public JeweryTabState state = JeweryTabState.SOCKET_GEM;

    private final Playertest player;
    private final UITheme theme;
    private final GemSocketPanel gemSocketPanel;
    private final GemFusionPanel gemFusionPanel;

    public BufferedImage jewelerFrameBg;
    private BufferedImage customBg;
    public BufferedImage jewelerPedestal;
    public BufferedImage jewelerWorkbench;
    public BufferedImage gemSocketSlotImg;

    private int mx, my;
    private boolean antidoubleclick = false;

    private final Rectangle tabSocketRect = new Rectangle(124, 56, 236, 48);
    private final Rectangle tabFuseRect   = new Rectangle(376, 56, 236, 48);

    public JeweryState(StateManager sm, gamepanel gp) {
        this(sm, gp, ((PlayState) sm.playstate).player);
    }

    public JeweryState(StateManager sm, gamepanel gp, Playertest player) {
        super(sm, gp);
        this.player = player;
        this.theme = new UITheme();
        loadJewelerAssets();
        this.gemSocketPanel = new GemSocketPanel(player, gp, theme, this);
        this.gemFusionPanel = new GemFusionPanel(player, gp, theme, this);
    }

    private void loadJewelerAssets() {
        jewelerFrameBg   = loadAsset("jewery_image_1.png");
        jewelerPedestal  = loadAsset("jewery_image_2.png");
        jewelerWorkbench = loadAsset("jewery_image_3.png");
        gemSocketSlotImg = loadAsset("jewery_image_4.png");
        customBg         = null;
    }

    private BufferedImage loadAsset(String fileName) {
        String[] paths = {
            "/jewery_image/" + fileName,
            "/UI/jewery_image/" + fileName,
            "/Inventory/" + fileName,
            "/" + fileName
        };
        for (String p : paths) {
            try (InputStream is = getClass().getResourceAsStream(p)) {
                if (is != null) {
                    return ImageIO.read(is);
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    @Override
    public void enter() {
        gemSocketPanel.onEnter();
        gemFusionPanel.onEnter();
    }

    @Override
    public void update() {
        if (gp.keyHandler.esc || gp.keyHandler.inventory) {
            gp.keyHandler.esc = false;
            gp.keyHandler.inventory = false;
            gp.playSound(entities.SoundURL.UI_CLOSE);
            if (smg.playstate instanceof PlayState ps) {
                save.SaveManager.save(ps);
            }
            smg.changeState(smg.playstate);
            return;
        }

        mx = gp.mouseHandler.mouseX;
        my = gp.mouseHandler.mouseY;

        if (state == JeweryTabState.SOCKET_GEM) {
            gemSocketPanel.update(mx, my);
        } else if (state == JeweryTabState.FUSE_GEM) {
            gemFusionPanel.update(mx, my);
        }

        if (gp.mouseHandler.mouseClicked && gp.mouseHandler.mouseClicked != antidoubleclick) {
            handleMouseClick(mx, my);
        }
        antidoubleclick = gp.mouseHandler.mouseClicked;
    }

    private void handleMouseClick(int mx, int my) {
        if (tabSocketRect.contains(mx, my)) {
            state = JeweryTabState.SOCKET_GEM;
            gemSocketPanel.onEnter();
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }
        if (tabFuseRect.contains(mx, my)) {
            state = JeweryTabState.FUSE_GEM;
            gemFusionPanel.onEnter();
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }

        if (state == JeweryTabState.SOCKET_GEM) {
            gemSocketPanel.handleMouseClick(mx, my);
        } else if (state == JeweryTabState.FUSE_GEM) {
            gemFusionPanel.handleMouseClick(mx, my);
        }
    }

    @Override
    public void draw(Graphics g) {
        if (smg.playstate != null) {
            smg.playstate.draw(g);
        }

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2d.setColor(new Color(10, 12, 20, 242));
        g2d.fillRect(0, 0, gp.width, gp.height);

        if (customBg != null) {
            g2d.drawImage(customBg, 0, 0, gp.width, gp.height, null);
        }

        if (jewelerFrameBg != null) {
            g2d.drawImage(jewelerFrameBg, 0, 0, gp.width, gp.height, null);
        }

        BufferedImage activeTabImg = (theme.btnRedWide != null) ? theme.btnRedWide : theme.button1;
        BufferedImage idleTabImg   = (theme.btnDarkWide != null) ? theme.btnDarkWide : theme.button1;
        drawTabButton(g2d, tabSocketRect, "GEM SOCKETING", state == JeweryTabState.SOCKET_GEM,
        state == JeweryTabState.SOCKET_GEM ? activeTabImg : idleTabImg);
        drawTabButton(g2d, tabFuseRect, "GEM FUSION", state == JeweryTabState.FUSE_GEM,
        state == JeweryTabState.FUSE_GEM ? activeTabImg : idleTabImg);

        g2d.setFont(theme.fontGothic.deriveFont(Font.BOLD, 24f));
        String npcTitle = "ELARA THE GEMCRAFTER";
        int titleW = g2d.getFontMetrics().stringWidth(npcTitle);
        theme.drawStylizedText(g2d, npcTitle, gp.width - titleW - 124-30, 77, new Color(205, 165, 255), 4);

        if (state == JeweryTabState.SOCKET_GEM) {
            gemSocketPanel.draw(g2d, mx, my);
        } else if (state == JeweryTabState.FUSE_GEM) {
            gemFusionPanel.draw(g2d, mx, my);
        }

        drawResourceFooter(g2d);
    }

    private void drawTabButton(Graphics2D g2d, Rectangle rect, String text, boolean active, BufferedImage slot) {
        boolean hovered = rect.contains(mx, my);
        Color textColor = active ? new Color(255, 235, 130) : (hovered ? Color.WHITE : new Color(205, 210, 220));
        if (slot != null) {
            theme.draw9Slice(g2d, slot, rect.x, rect.y, rect.width, rect.height, 8);
        }
        g2d.setFont(theme.fontCursed.deriveFont(Font.BOLD, 17f));
        FontMetrics fm = g2d.getFontMetrics();
        int tw = fm.stringWidth(text);
        int tx = rect.x + (rect.width - tw) / 2;
        int ty = rect.y + (rect.height + fm.getAscent() - fm.getDescent()) / 2 - 1;
        theme.drawStylizedText(g2d, text, tx, ty, textColor, 4);
    }

    private void drawResourceFooter(Graphics2D g2d) {
        int barX = 115;
        int barY = 636;
        int barW = gp.width - 230;
        int barH = 42;

        if (theme.btnDarkWide != null) {
            theme.draw9Slice(g2d, theme.btnDarkWide, barX, barY, barW, barH, 10);
        } else {
            g2d.setColor(new Color(18, 20, 30, 235));
            g2d.fillRoundRect(barX, barY, barW, barH, 8, 8);
        }

        BufferedImage[] icons = {
            theme.iconCoin,
            theme.iconGem,
            theme.iconIronScrap,
            theme.iconEnhanceStone,
            theme.iconMagicDust,
            theme.iconLockCrystal,
            theme.iconSoulCore
        };
        String[] labels = {
            "COIN: " + player.inventory.coin,
            "GEM: " + player.inventory.gem,
            "SCRAP: " + player.inventory.getMaterialCount(53),
            "STONE: " + player.inventory.getMaterialCount(54),
            "DUST: " + player.inventory.getMaterialCount(55),
            "CRYSTAL: " + player.inventory.getMaterialCount(56),
            "CORE: " + player.inventory.getMaterialCount(57)
        };
        Color[] colors = {
            new Color(255, 225, 95),
            new Color(115, 200, 255),
            new Color(215, 220, 230),
            new Color(255, 195, 110),
            new Color(220, 140, 255),
            new Color(110, 240, 240),
            new Color(255, 130, 105)
        };

        g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 12f));
        int step = (barW - 36) / labels.length;
        int startX = barX + 20;
        int textY = barY + 25;

        for (int i = 0; i < labels.length; i++) {
            int itemX = startX + i * step;
            if (icons[i] != null) {
                g2d.drawImage(icons[i], itemX, barY + 10, 22, 22, null);
                theme.drawStylizedText(g2d, labels[i], itemX + 26, textY, colors[i], 1);
            } else {
                theme.drawStylizedText(g2d, labels[i], itemX, textY, colors[i], 1);
            }
        }
    }
}
