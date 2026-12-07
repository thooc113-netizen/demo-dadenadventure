package GameStates;

import java.awt.*;
import java.awt.image.BufferedImage;

import entities.Playertest;
import main.gamepanel;

public class BlackSmithState extends GameState {
    public enum BlacksmithTabState {
        REPAIR_SALVAGE,
        UPGRADE,
        REFORGE,
        BIOME_CRAFT
    }

    public BlacksmithTabState state = BlacksmithTabState.REPAIR_SALVAGE;

    private final Playertest player;
    private final UITheme theme;
    private BufferedImage customBg;

    private final RepairSalvagePanel repairSalvagePanel;
    private final UpgradePanel upgradePanel;
    private final ReforgePanel reforgePanel;
    private final BiomeCraftPanel biomeCraftPanel;

    private int mx, my;
    private boolean antidoubleclick = false;

    private final Rectangle tabRepairRect  = new Rectangle(85,  28, 262, 56);
    private final Rectangle tabUpgradeRect = new Rectangle(368, 28, 262, 56);
    private final Rectangle tabReforgeRect = new Rectangle(651, 28, 262, 56);
    private final Rectangle tabCraftRect   = new Rectangle(934, 28, 262, 56);

    public BlackSmithState(StateManager sm, gamepanel gp) {
        this(sm, gp, ((PlayState) sm.playstate).player);
    }

    public BlackSmithState(StateManager sm, gamepanel gp, Playertest player) {
        super(sm, gp);
        this.player = player;
        this.theme = new UITheme();
        try (java.io.InputStream is = getClass().getResourceAsStream("/Inventory/blacksmith_bg.png")) {
            if (is != null) customBg = javax.imageio.ImageIO.read(is);
        } catch (Exception ignored) {}

        this.repairSalvagePanel = new RepairSalvagePanel(player, gp, theme);
        this.upgradePanel = new UpgradePanel(player, gp, theme);
        this.reforgePanel = new ReforgePanel(player, gp, theme);
        this.biomeCraftPanel = new BiomeCraftPanel(player, gp, theme);
    }

    @Override
    public void enter() {
        if (player.inventory.getMaterialCount(53) == 0 && player.inventory.getMaterialCount(54) == 0) {
            player.inventory.addItem(items.ItemRegistry.createItem(53, 25));
            player.inventory.addItem(items.ItemRegistry.createItem(54, 15));
            player.inventory.addItem(items.ItemRegistry.createItem(55, 10));
            player.inventory.addItem(items.ItemRegistry.createItem(56, 3));
            player.inventory.addItem(items.ItemRegistry.createItem(57, 2));
        }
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

        if (state == BlacksmithTabState.REPAIR_SALVAGE) {
            repairSalvagePanel.update(mx, my);
        } else if (state == BlacksmithTabState.UPGRADE) {
            upgradePanel.update(mx, my);
        } else if (state == BlacksmithTabState.REFORGE) {
            reforgePanel.update(mx, my);
        } else if (state == BlacksmithTabState.BIOME_CRAFT) {
            biomeCraftPanel.update(mx, my);
        }

        if (gp.mouseHandler.mouseClicked && gp.mouseHandler.mouseClicked != antidoubleclick) {
            handleMouseClick(mx, my);
        }
        antidoubleclick = gp.mouseHandler.mouseClicked;
    }

    private void handleMouseClick(int mx, int my) {
        if (tabRepairRect.contains(mx, my)) {
            state = BlacksmithTabState.REPAIR_SALVAGE;
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }
        if (tabUpgradeRect.contains(mx, my)) {
            state = BlacksmithTabState.UPGRADE;
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }
        if (tabReforgeRect.contains(mx, my)) {
            state = BlacksmithTabState.REFORGE;
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }
        if (tabCraftRect.contains(mx, my)) {
            state = BlacksmithTabState.BIOME_CRAFT;
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }

        if (state == BlacksmithTabState.REPAIR_SALVAGE) {
            repairSalvagePanel.handleMouseClick(mx, my);
        } else if (state == BlacksmithTabState.UPGRADE) {
            upgradePanel.handleMouseClick(mx, my);
        } else if (state == BlacksmithTabState.REFORGE) {
            reforgePanel.handleMouseClick(mx, my);
        } else if (state == BlacksmithTabState.BIOME_CRAFT) {
            biomeCraftPanel.handleMouseClick(mx, my);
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
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        g2d.setColor(new Color(12, 14, 22, 240));
        g2d.fillRect(0, 0, gp.width, gp.height);
        if (customBg != null) {
            g2d.drawImage(customBg, 0, 0, gp.width, gp.height, null);
        }

        BufferedImage activeTabImg = (theme.btnRedWide != null) ? theme.btnRedWide : theme.button1;
        BufferedImage idleTabImg   = (theme.btnDarkWide != null) ? theme.btnDarkWide : theme.button1;

        drawTabButton(g2d, tabRepairRect, "REPAIR & SMELT", state == BlacksmithTabState.REPAIR_SALVAGE,
        state == BlacksmithTabState.REPAIR_SALVAGE ? activeTabImg : idleTabImg);
        drawTabButton(g2d, tabUpgradeRect, "FORGE UPGRADE", state == BlacksmithTabState.UPGRADE,
        state == BlacksmithTabState.UPGRADE ? activeTabImg : idleTabImg);
        drawTabButton(g2d, tabReforgeRect, "REFORGE STATS", state == BlacksmithTabState.REFORGE,
        state == BlacksmithTabState.REFORGE ? activeTabImg : idleTabImg);
        drawTabButton(g2d, tabCraftRect, "BIOME CRAFT", state == BlacksmithTabState.BIOME_CRAFT,
        state == BlacksmithTabState.BIOME_CRAFT ? activeTabImg : idleTabImg);

        drawResourceFooter(g2d);

        if (state == BlacksmithTabState.REPAIR_SALVAGE) {
            repairSalvagePanel.draw(g2d, mx, my);
        } else if (state == BlacksmithTabState.UPGRADE) {
            upgradePanel.draw(g2d, mx, my);
        } else if (state == BlacksmithTabState.REFORGE) {
            reforgePanel.draw(g2d, mx, my);
        } else if (state == BlacksmithTabState.BIOME_CRAFT) {
            biomeCraftPanel.draw(g2d, mx, my);
        }
    }

    private void drawTabButton(Graphics2D g2d, Rectangle rect, String text, boolean active, BufferedImage slot) {
        boolean hovered = rect.contains(mx, my);
        Color textColor = active ? new Color(255, 235, 120) : (hovered ? Color.WHITE : new Color(205, 210, 220));
        theme.draw9SliceButton(g2d, rect, text, slot, hovered, textColor, 15f, active ? 2 : 1);
    }

    private void drawResourceFooter(Graphics2D g2d) {
        int barX = 85;
        int barY = 650;
        int barW = gp.width - 170;
        int barH = 44;

        if (theme.btnDarkWide != null) {
            theme.draw9Slice(g2d, theme.btnDarkWide, barX, barY, barW, barH, 10);
        } else {
            g2d.setColor(new Color(18, 20, 30, 235));
            g2d.fillRoundRect(barX, barY, barW, barH, 8, 8);
            g2d.setColor(new Color(140, 115, 75));
            g2d.drawRoundRect(barX, barY, barW, barH, 8, 8);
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

        g2d.setFont(theme.fontTitle.deriveFont(Font.BOLD, 15f));
        int step = (barW - 40) / labels.length;
        int startX = barX + 24;
        int textY = barY + 27;

        for (int i = 0; i < labels.length; i++) {
            int itemX = startX + i * step;
            if (icons[i] != null) {
                g2d.drawImage(icons[i], itemX, barY + 10, 24, 24, null);
                theme.drawStylizedText(g2d, labels[i], itemX + 28, textY, colors[i], 1);
            } else {
                theme.drawStylizedText(g2d, labels[i], itemX, textY, colors[i], 1);
            }
        }
    }
}
