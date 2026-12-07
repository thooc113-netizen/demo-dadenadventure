package GameStates;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import entities.Playertest;
import items.Gem;
import items.Item;
import items.ItemRegistry;
import items.Rarity;
import main.gamepanel;

public class GemFusionPanel {
    private static final int MAT_MAGIC_DUST = 55;
    private static final int MAT_SOUL_CORE  = 57;
    private static final int GEMS_REQUIRED  = 3;

    private final Playertest player;
    private final gamepanel gp;
    private final UITheme theme;
    private final JeweryState parent;
    private final ItemTooltip tooltip;

    private final Rectangle leftBoxRect  = new Rectangle(120, 124, 490, 496);
    private final Rectangle rightBoxRect = new Rectangle(636, 124, 524, 496);

    private final Rectangle btnFuseOne;
    private final Rectangle btnFuseAll;

    private Gem selectedGem = null;
    private Gem hoverGem = null;
    private String statusMessage = "Select a Gem stack (3x) on the left to fuse into a higher tier.";
    private Color statusColor = new Color(215, 220, 235);

    public GemFusionPanel(Playertest player, gamepanel gp, UITheme theme, JeweryState parent) {
        this.player = player;
        this.gp = gp;
        this.theme = theme;
        this.parent = parent;
        this.tooltip = new ItemTooltip(gp, theme);

        int rx = rightBoxRect.x + 28;
        this.btnFuseOne = new Rectangle(rx, 540, 224, 46);
        this.btnFuseAll = new Rectangle(rx + 244, 540, 224, 46);
    }

    public void onEnter() {
        if (selectedGem != null && (selectedGem.count <= 0 || !player.inventory.items.contains(selectedGem))) {
            selectedGem = null;
        }
        statusMessage = "Select a Gem stack (3x) on the left to fuse into a higher tier.";
        statusColor = new Color(215, 220, 235);
    }

    private List<Gem> getBagGems() {
        List<Gem> list = new ArrayList<>();
        if (player == null || player.inventory == null || player.inventory.items == null) return list;
        for (Item it : player.inventory.items) {
            if (it instanceof Gem g && g.count > 0) {
                list.add(g);
            }
        }
        return list;
    }

    private Rectangle getGemSlotRect(int idx) {
        int cols = 6;
        int size = 64;
        int gap = 12;
        int startX = leftBoxRect.x + 24;
        int startY = leftBoxRect.y + 58;
        int col = idx % cols;
        int row = idx / cols;
        return new Rectangle(startX + col * (size + gap), startY + row * (size + gap), size, size);
    }

    public static int getNextTierGemId(Gem gem) {
        if (gem == null) return -1;
        int id = gem.id;

        if ((id >= 59 && id <= 62) || (id >= 64 && id <= 67)
        || (id >= 69 && id <= 72) || (id >= 74 && id <= 77)) {
            return id + 1;
        }
        return -1;
    }

    private int getFuseCoinCost(Gem gem) {
        if (gem == null || gem.rarestatus == null) return 0;
        return switch (gem.rarestatus.rare) {
            case COMMON   -> 150;
            case UNCOMMON -> 350;
            case RARE     -> 750;
            case EPIC     -> 1500;
            default       -> 2500;
        };
    }

    private int getFuseDustCost(Gem gem) {
        if (gem == null || gem.rarestatus == null) return 0;
        return switch (gem.rarestatus.rare) {
            case COMMON   -> 1;
            case UNCOMMON -> 2;
            case RARE     -> 4;
            case EPIC     -> 8;
            default       -> 12;
        };
    }

    private int getFuseCoreCost(Gem gem) {
        if (gem == null || gem.rarestatus == null) return 0;
        return (gem.rarestatus.rare == Rarity.rarity.EPIC) ? 1 : 0;
    }

    private Gem previewNextGem(Gem gem) {
        int nextId = getNextTierGemId(gem);
        if (nextId < 0) return null;
        Item it = ItemRegistry.createItem(nextId, 1);
        return (it instanceof Gem g) ? g : null;
    }

    public void update(int mx, int my) {
        hoverGem = null;
        List<Gem> gems = getBagGems();
        for (int i = 0; i < gems.size() && i < 30; i++) {
            if (getGemSlotRect(i).contains(mx, my)) {
                hoverGem = gems.get(i);
                return;
            }
        }
    }

    public void handleMouseClick(int mx, int my) {
        List<Gem> gems = getBagGems();
        for (int i = 0; i < gems.size() && i < 30; i++) {
            if (getGemSlotRect(i).contains(mx, my)) {
                selectedGem = gems.get(i);
                gp.playSound(entities.SoundURL.UI_CLICK);
                int nextId = getNextTierGemId(selectedGem);
                if (nextId < 0) {
                    statusMessage = selectedGem.name + " is already at Maximum Tier!";
                    statusColor = new Color(255, 210, 105);
                } else {
                    statusMessage = "Ready to fuse 3x " + selectedGem.name + ".";
                    statusColor = new Color(180, 235, 255);
                }
                return;
            }
        }

        if (btnFuseOne.contains(mx, my)) {
            attemptFuse(1);
            return;
        }
        if (btnFuseAll.contains(mx, my)) {
            attemptFuse(99);
        }
    }

    private void attemptFuse(int maxTimes) {
        if (selectedGem == null || selectedGem.count <= 0) {
            gp.playSound(entities.SoundURL.UI_ERROR);
            statusMessage = "Select a Gem from your bag first!";
            statusColor = new Color(255, 110, 110);
            return;
        }

        int nextId = getNextTierGemId(selectedGem);
        if (nextId < 0) {
            gp.playSound(entities.SoundURL.UI_ERROR);
            statusMessage = "This Gem is already at Maximum Tier!";
            statusColor = new Color(255, 210, 105);
            return;
        }

        int coinPer = getFuseCoinCost(selectedGem);
        int dustPer = getFuseDustCost(selectedGem);
        int corePer = getFuseCoreCost(selectedGem);

        int maxByGems = selectedGem.count / GEMS_REQUIRED;
        int maxByCoin = (coinPer > 0) ? (player.inventory.coin / coinPer) : maxTimes;
        int maxByDust = (dustPer > 0) ? (player.inventory.getMaterialCount(MAT_MAGIC_DUST) / dustPer) : maxTimes;
        int maxByCore = (corePer > 0) ? (player.inventory.getMaterialCount(MAT_SOUL_CORE) / corePer) : maxTimes;

        int times = Math.min(maxTimes, Math.min(Math.min(maxByGems, maxByCoin), Math.min(maxByDust, maxByCore)));
        if (times <= 0) {
            gp.playSound(entities.SoundURL.UI_ERROR);
            if (selectedGem.count < GEMS_REQUIRED) {
                statusMessage = "Need at least 3x " + selectedGem.name + " to fuse!";
            } else {
                statusMessage = String.format("Need %d Coin, %d Dust%s!",
                coinPer, dustPer, corePer > 0 ? (" & " + corePer + " Soul Core") : "");
            }
            statusColor = new Color(255, 105, 105);
            return;
        }

        Item created = ItemRegistry.createItem(nextId, 1);
        if (!(created instanceof Gem resultGem)) return;
        resultGem.count = times;

        if (!player.inventory.hasSpaceFor(resultGem)) {
            gp.playSound(entities.SoundURL.UI_ERROR);
            statusMessage = "Materials tab is full!";
            statusColor = new Color(255, 105, 105);
            return;
        }

        player.inventory.coin -= coinPer * times;
        if (dustPer > 0) player.inventory.consumeMaterial(MAT_MAGIC_DUST, dustPer * times);
        if (corePer > 0) player.inventory.consumeMaterial(MAT_SOUL_CORE, corePer * times);

        selectedGem.count -= GEMS_REQUIRED * times;
        if (selectedGem.count <= 0) {
            player.inventory.removeItem(selectedGem);
            selectedGem = null;
        }

        player.inventory.addItem(resultGem);
        gp.playSound(entities.SoundURL.BLACKSMITH_FORGE);
        statusMessage = String.format("Fused %dx [%s]!", times, resultGem.name);
        statusColor = new Color(125, 245, 175);
    }

    public void draw(Graphics2D g2d, int mx, int my) {
        drawSectionBox(g2d, leftBoxRect, "GEM BAG (SELECT 3x TO FUSE)");
        drawSectionBox(g2d, rightBoxRect, "ARCANE GEM FUSION");

        List<Gem> gems = getBagGems();
        BufferedImage slotImg = (parent.gemSocketSlotImg != null) ? parent.gemSocketSlotImg : theme.bsSlotNormal;
        for (int i = 0; i < 30; i++) {
            Rectangle r = getGemSlotRect(i);
            if (slotImg != null) {
                g2d.drawImage(slotImg, r.x, r.y, r.width, r.height, null);
            }
            if (i < gems.size()) {
                Gem g = gems.get(i);
                theme.drawItemInSlot(g2d, g, r.x, r.y, r.width);
                if (g == selectedGem) {
                    g2d.setColor(new Color(255, 225, 110));
                    g2d.drawRoundRect(r.x + 1, r.y + 1, r.width - 2, r.height - 2, 8, 8);
                } else if (g == hoverGem) {
                    g2d.setColor(new Color(185, 210, 255, 180));
                    g2d.drawRoundRect(r.x + 1, r.y + 1, r.width - 2, r.height - 2, 8, 8);
                }
            }
        }

        int rx = rightBoxRect.x + 28;
        if (selectedGem != null) {
            Gem nextGem = previewNextGem(selectedGem);
            int slotY = 200;

            Rectangle srcSlot = new Rectangle(rx + 42, slotY, 88, 88);
            if (slotImg != null) g2d.drawImage(slotImg, srcSlot.x, srcSlot.y, srcSlot.width, srcSlot.height, null);
            theme.drawItemInSlot(g2d, selectedGem, srcSlot.x, srcSlot.y, srcSlot.width);

            g2d.setFont(theme.fontTitle.deriveFont(Font.BOLD, 28f));
            theme.drawStylizedText(g2d, "3x  ->", rx + 158, slotY + 54, new Color(255, 225, 115), 2);

            Rectangle dstSlot = new Rectangle(rx + 292, slotY, 88, 88);
            if (slotImg != null) g2d.drawImage(slotImg, dstSlot.x, dstSlot.y, dstSlot.width, dstSlot.height, null);
            if (nextGem != null) {
                theme.drawItemInSlot(g2d, nextGem, dstSlot.x, dstSlot.y, dstSlot.width);
            } else {
                g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 14f));
                theme.drawStylizedText(g2d, "MAX", dstSlot.x + 26, dstSlot.y + 50, new Color(255, 200, 95), 1);
            }

            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 15f));
            theme.drawStylizedText(g2d, selectedGem.name + " (x" + selectedGem.count + ")", rx, 326,
            theme.getRarityColor(selectedGem.rarestatus.rare), 1);
            g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 14f));
            theme.drawStylizedText(g2d, "Current: " + selectedGem.getFormattedBonus(), rx, 352, new Color(215, 220, 235), 1);

            if (nextGem != null) {
                g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 15f));
                theme.drawStylizedText(g2d, "Result: " + nextGem.name, rx, 392,
                theme.getRarityColor(nextGem.rarestatus.rare), 1);
                g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 14f));
                theme.drawStylizedText(g2d, "Upgraded: " + nextGem.getFormattedBonus(), rx, 418, new Color(135, 245, 175), 1);

                int coinCost = getFuseCoinCost(selectedGem);
                int dustCost = getFuseDustCost(selectedGem);
                int coreCost = getFuseCoreCost(selectedGem);
                String costTxt = String.format("Cost / Fuse: 3x Gem | %d Coin | %d Magic Dust%s",
                coinCost, dustCost, coreCost > 0 ? (" | " + coreCost + " Soul Core") : "");
                g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
                theme.drawStylizedText(g2d, costTxt, rx, 464, new Color(255, 220, 120), 1);
            }

            boolean canFuse = nextGem != null
            && selectedGem.count >= GEMS_REQUIRED
            && player.inventory.coin >= getFuseCoinCost(selectedGem)
            && player.inventory.getMaterialCount(MAT_MAGIC_DUST) >= getFuseDustCost(selectedGem)
            && player.inventory.getMaterialCount(MAT_SOUL_CORE) >= getFuseCoreCost(selectedGem);

            BufferedImage oneImg = canFuse ? theme.btnGreen : theme.btnDarkWide;
            BufferedImage allImg = canFuse ? (theme.btnAmber != null ? theme.btnAmber : theme.btnGreen) : theme.btnDarkWide;
            theme.draw9SliceButton(g2d, btnFuseOne, "FUSE x1", oneImg, btnFuseOne.contains(mx, my), Color.WHITE, 14f, 2);
            theme.draw9SliceButton(g2d, btnFuseAll, "FUSE ALL", allImg, btnFuseAll.contains(mx, my), Color.WHITE, 14f, 2);
        } else {
            if (parent.jewelerPedestal != null) {
                g2d.drawImage(parent.jewelerPedestal, rightBoxRect.x + 190, 210, 140, 140, null);
            }
            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 14f));
            theme.drawStylizedText(g2d, "Combine 3 identical Gems to forge the next tier!", rx + 36, 392, new Color(215, 200, 255), 1);
        }

        g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
        theme.drawStylizedText(g2d, statusMessage, rx, 514, statusColor, 1);

        if (hoverGem != null) {
            tooltip.draw(g2d, hoverGem, null, false, mx, my);
        }
    }

    private void drawSectionBox(Graphics2D g2d, Rectangle rect, String title) {
        BufferedImage bg = (theme.sectionBoxBg != null) ? theme.sectionBoxBg : theme.tooltipBg;
        if (bg != null) {
            theme.draw9Slice(g2d, bg, rect.x, rect.y, rect.width, rect.height, 20);
        } else {
            g2d.setColor(new Color(16, 18, 28, 235));
            g2d.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 10, 10);
        }
        g2d.setFont(theme.fontTitle.deriveFont(Font.BOLD, 16f));
        theme.drawStylizedText(g2d, title, rect.x + 24, rect.y + 34, new Color(225, 190, 255), 2);
    }
}
