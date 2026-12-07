package GameStates;

import java.awt.*;
import java.awt.image.BufferedImage;

import entities.Playertest;
import items.Equipment;
import items.Item;
import items.ItemRegistry;
import main.gamepanel;

public class BiomeCraftPanel {
    private static final int MAT_IRON_SCRAP    = 53;
    private static final int MAT_ENHANCE_STONE = 54;
    private static final int MAT_SOUL_CORE     = 57;

    private static final int[] BIOME_MAT_IDS = { 231, 232, 233, 234 };
    private static final String[] BIOME_NAMES = { "THE BOTANE", "SUNSET VALLEY", "ROCKY PASS", "SPOREWOOD" };
    private static final String[] BIOME_MAT_NAMES = {
        "Botane Moss Core", "Solar Ember Shard", "Rocky Obsidian Ore", "Sporewood Heart"
    };
    private static final Color[] BIOME_COLORS = {
        new Color(110, 235, 145),
        new Color(255, 175, 85),
        new Color(115, 205, 255),
        new Color(225, 130, 255)
    };

    private static final class Recipe {
        final int itemId;
        final int biomeMatQty;
        final int coinCost;
        final int extraMatId;
        final int extraMatQty;
        final int coreCost;

        Recipe(int itemId, int biomeMatQty, int coinCost, int extraMatId, int extraMatQty, int coreCost) {
            this.itemId = itemId;
            this.biomeMatQty = biomeMatQty;
            this.coinCost = coinCost;
            this.extraMatId = extraMatId;
            this.extraMatQty = extraMatQty;
            this.coreCost = coreCost;
        }
    }

    private static final Recipe[][] BIOME_RECIPES = {
        {
            new Recipe(11, 4, 260, MAT_IRON_SCRAP, 4, 0),
            new Recipe(12, 3, 220, MAT_IRON_SCRAP, 4, 0),
            new Recipe(13, 3, 220, MAT_IRON_SCRAP, 4, 0),
            new Recipe(15, 4, 280, MAT_IRON_SCRAP, 3, 0),
            new Recipe(90, 5, 340, MAT_IRON_SCRAP, 5, 0),
            new Recipe(92, 5, 360, MAT_IRON_SCRAP, 5, 0)
        },

        {
            new Recipe(17, 5, 560, MAT_ENHANCE_STONE, 3, 0),
            new Recipe(19, 5, 540, MAT_ENHANCE_STONE, 3, 0),
            new Recipe(20, 4, 480, MAT_ENHANCE_STONE, 2, 0),
            new Recipe(23, 5, 580, MAT_ENHANCE_STONE, 3, 0),
            new Recipe(93, 6, 680, MAT_ENHANCE_STONE, 4, 0),
            new Recipe(95, 6, 700, MAT_ENHANCE_STONE, 4, 0)
        },

        {
            new Recipe(79, 6, 1050, MAT_ENHANCE_STONE, 4, 0),
            new Recipe(81, 6, 1000, MAT_ENHANCE_STONE, 4, 0),
            new Recipe(84, 5, 950,  MAT_ENHANCE_STONE, 4, 0),
            new Recipe(86, 6, 1100, MAT_ENHANCE_STONE, 4, 0),
            new Recipe(97, 8, 1300, MAT_ENHANCE_STONE, 5, 0),
            new Recipe(98, 8, 1350, MAT_ENHANCE_STONE, 5, 0)
        },

        {
            new Recipe(25,  7, 1800, MAT_ENHANCE_STONE, 5, 0),
            new Recipe(27,  7, 1750, MAT_ENHANCE_STONE, 5, 0),
            new Recipe(33, 10, 2600, MAT_ENHANCE_STONE, 6, 1),
            new Recipe(35,  9, 2400, MAT_ENHANCE_STONE, 6, 1),
            new Recipe(40,  9, 2500, MAT_ENHANCE_STONE, 6, 1),
            new Recipe(104,10, 2800, MAT_ENHANCE_STONE, 6, 1)
        }
    };

    private final Playertest player;
    private final gamepanel gp;
    private final UITheme theme;
    private final ItemTooltip tooltip;

    private final Rectangle leftBox  = new Rectangle(85, 96, 620, 544);
    private final Rectangle rightBox = new Rectangle(730, 96, 465, 544);
    private final Rectangle btnCraft = new Rectangle(760, 558, 405, 50);

    private int activeBiome = 0;
    private int selectedRecipeIdx = 0;
    private int hoverRecipeIdx = -1;
    private int cachedPreviewLevel = -1;
    private final Item[][] previewCache = new Item[BIOME_RECIPES.length][6];
    private final Item[] matTemplateCache = new Item[BIOME_MAT_IDS.length];
    private String statusMessage = "Select a Biome recipe to forge gear at your current level.";
    private Color statusColor = new Color(215, 220, 235);

    private void ensurePreviewCache(int craftLv) {
        if (cachedPreviewLevel == craftLv) return;
        cachedPreviewLevel = craftLv;
        for (int b = 0; b < BIOME_RECIPES.length; b++) {
            matTemplateCache[b] = ItemRegistry.createItem(BIOME_MAT_IDS[b], 1);
            for (int i = 0; i < BIOME_RECIPES[b].length; i++) {
                Item it = ItemRegistry.createItem(BIOME_RECIPES[b][i].itemId, craftLv);
                if (it instanceof Equipment eq) {
                    if (eq.substats != null) eq.substats.clear();
                    eq.calculateStats();
                }
                previewCache[b][i] = it;
            }
        }
    }

    public BiomeCraftPanel(Playertest player, gamepanel gp, UITheme theme) {
        this.player = player;
        this.gp = gp;
        this.theme = theme;
        this.tooltip = new ItemTooltip(gp, theme);
    }

    private Rectangle getBiomeTabRect(int idx) {
        int w = 140;
        int gap = 8;
        return new Rectangle(leftBox.x + 18 + idx * (w + gap), leftBox.y + 46, w, 34);
    }

    private Rectangle getRecipeCardRect(int idx) {
        int col = idx % 2;
        int row = idx / 2;
        int w = 284;
        int h = 118;
        int gapX = 16;
        int gapY = 14;
        return new Rectangle(leftBox.x + 18 + col * (w + gapX), leftBox.y + 128 + row * (h + gapY), w, h);
    }

    public void update(int mx, int my) {
        hoverRecipeIdx = -1;
        Recipe[] list = BIOME_RECIPES[activeBiome];
        for (int i = 0; i < list.length; i++) {
            if (getRecipeCardRect(i).contains(mx, my)) {
                hoverRecipeIdx = i;
                return;
            }
        }
    }

    public void handleMouseClick(int mx, int my) {
        for (int b = 0; b < BIOME_NAMES.length; b++) {
            if (getBiomeTabRect(b).contains(mx, my)) {
                if (activeBiome != b) {
                    activeBiome = b;
                    selectedRecipeIdx = 0;
                    statusMessage = "Viewing " + BIOME_NAMES[b] + " forge blueprints.";
                    statusColor = BIOME_COLORS[b];
                }
                gp.playSound(entities.SoundURL.UI_CLICK);
                return;
            }
        }

        Recipe[] list = BIOME_RECIPES[activeBiome];
        for (int i = 0; i < list.length; i++) {
            if (getRecipeCardRect(i).contains(mx, my)) {
                selectedRecipeIdx = i;
                gp.playSound(entities.SoundURL.UI_CLICK);
                return;
            }
        }

        if (btnCraft.contains(mx, my)) {
            attemptCraft();
        }
    }

    private boolean canAfford(Recipe r, int biomeMatId) {
        if (player == null || player.inventory == null) return false;
        if (player.inventory.coin < r.coinCost) return false;
        if (player.inventory.getMaterialCount(biomeMatId) < r.biomeMatQty) return false;
        if (r.extraMatId > 0 && player.inventory.getMaterialCount(r.extraMatId) < r.extraMatQty) return false;
        if (r.coreCost > 0 && player.inventory.getMaterialCount(MAT_SOUL_CORE) < r.coreCost) return false;
        return true;
    }

    private void attemptCraft() {
        Recipe r = BIOME_RECIPES[activeBiome][selectedRecipeIdx];
        int biomeMatId = BIOME_MAT_IDS[activeBiome];

        if (!canAfford(r, biomeMatId)) {
            gp.playSound(entities.SoundURL.UI_ERROR);
            statusMessage = "Not enough Coin or " + BIOME_MAT_NAMES[activeBiome] + "!";
            statusColor = new Color(255, 105, 105);
            return;
        }

        int craftLv = Math.max(1, player.stats.level);
        Item forged = ItemRegistry.createItem(r.itemId, craftLv);
        if (forged == null || !player.inventory.hasSpaceFor(forged)) {
            gp.playSound(entities.SoundURL.UI_ERROR);
            statusMessage = "Equipment tab is full!";
            statusColor = new Color(255, 105, 105);
            return;
        }

        player.inventory.coin -= r.coinCost;
        player.inventory.consumeMaterial(biomeMatId, r.biomeMatQty);
        if (r.extraMatId > 0 && r.extraMatQty > 0) {
            player.inventory.consumeMaterial(r.extraMatId, r.extraMatQty);
        }
        if (r.coreCost > 0) {
            player.inventory.consumeMaterial(MAT_SOUL_CORE, r.coreCost);
        }

        player.inventory.addItem(forged);
        gp.playSound(entities.SoundURL.BLACKSMITH_FORGE);
        statusMessage = "Forged Lv." + craftLv + " [" + forged.name + "]!";
        statusColor = new Color(125, 245, 175);
    }

    public void draw(Graphics2D g2d, int mx, int my) {
        drawSectionBox(g2d, leftBox, "BIOME FORGE BLUEPRINTS");
        drawSectionBox(g2d, rightBox, "FORGE PREVIEW");

        for (int b = 0; b < BIOME_NAMES.length; b++) {
            Rectangle r = getBiomeTabRect(b);
            boolean act = (b == activeBiome);
            BufferedImage bg = act
            ? (theme.btnAmber != null ? theme.btnAmber : theme.btnRedWide)
            : (theme.btnDarkWide != null ? theme.btnDarkWide : theme.button1);
            theme.draw9SliceButton(g2d, r, BIOME_NAMES[b], bg, r.contains(mx, my),
            act ? new Color(255, 245, 185) : BIOME_COLORS[b], 11f, 1);
        }

        int biomeMatId = BIOME_MAT_IDS[activeBiome];
        int ownedMat = player.inventory.getMaterialCount(biomeMatId);
        int craftLv = Math.max(1, player.stats.level);
        ensurePreviewCache(craftLv);
        Item matTemplate = matTemplateCache[activeBiome];
        if (matTemplate != null && matTemplate.image != null) {
            g2d.drawImage(matTemplate.image, leftBox.x + 20, leftBox.y + 90, 26, 26, null);
        }
        g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
        theme.drawStylizedText(g2d, BIOME_MAT_NAMES[activeBiome] + " in Bag: " + ownedMat,
        leftBox.x + 54, leftBox.y + 108, BIOME_COLORS[activeBiome], 1);

        Recipe[] list = BIOME_RECIPES[activeBiome];
        Item hoveredPreview = null;

        for (int i = 0; i < list.length; i++) {
            Recipe rec = list[i];
            Item preview = previewCache[activeBiome][i];
            if (preview == null) continue;

            Rectangle card = getRecipeCardRect(i);
            boolean sel = (i == selectedRecipeIdx);
            boolean hov = (i == hoverRecipeIdx);
            if (hov) hoveredPreview = preview;

            BufferedImage cBg = sel
            ? (theme.btnAmber != null ? theme.btnAmber : theme.btnRedWide)
            : (theme.btnDarkWide != null ? theme.btnDarkWide : theme.button1);
            theme.draw9Slice(g2d, cBg, card.x, card.y, card.width, card.height, 10);

            if (sel || hov) {
                g2d.setColor(sel ? new Color(255, 225, 110) : new Color(195, 215, 255, 160));
                g2d.drawRoundRect(card.x + 1, card.y + 1, card.width - 2, card.height - 2, 8, 8);
            }

            BufferedImage slotImg = theme.getRaritySlotImage(preview.rarestatus.rare);
            if (slotImg != null) g2d.drawImage(slotImg, card.x + 12, card.y + 24, 64, 64, null);
            if (preview.image != null) g2d.drawImage(preview.image, card.x + 20, card.y + 32, 48, 48, null);

            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
            theme.drawStylizedText(g2d, preview.name, card.x + 86, card.y + 40,
            theme.getRarityColor(preview.rarestatus.rare), 1);

            g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 12f));
            theme.drawStylizedText(g2d, rec.biomeMatQty + "x " + BIOME_MAT_NAMES[activeBiome],
            card.x + 86, card.y + 64, BIOME_COLORS[activeBiome], 1);
            theme.drawStylizedText(g2d, rec.coinCost + " Coin",
            card.x + 86, card.y + 86, new Color(255, 220, 110), 1);
        }

        Recipe selRec = list[selectedRecipeIdx];
        Item selItem = previewCache[activeBiome][selectedRecipeIdx];
        int rx = rightBox.x + 26;
        if (selItem != null) {
            BufferedImage slotImg = theme.getRaritySlotImage(selItem.rarestatus.rare);
            if (slotImg != null) g2d.drawImage(slotImg, rx + 158, 160, 88, 88, null);
            if (selItem.image != null) g2d.drawImage(selItem.image, rx + 170, 172, 64, 64, null);

            g2d.setFont(theme.fontTitle.deriveFont(Font.BOLD, 18f));
            theme.drawStylizedText(g2d, selItem.name, rx, 282, theme.getRarityColor(selItem.rarestatus.rare), 2);

            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
            String meta = "Forges at Lv." + craftLv + "  |  " + selItem.rarestatus.rare.name();
            if (selItem instanceof Equipment eq) {
                meta += "  |  " + eq.equipType.name();
            }
            theme.drawStylizedText(g2d, meta, rx, 308, new Color(215, 220, 235), 1);

            if (selItem instanceof Equipment eq) {
                int sy = 342;
                g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 13f));
                if (eq.finalatkBonus > 0) {
                    theme.drawStylizedText(g2d, "Base ATK: +" + eq.finalatkBonus, rx, sy, new Color(255, 165, 135), 1);
                    sy += 22;
                }
                if (eq.finaldefBonus > 0) {
                    theme.drawStylizedText(g2d, "Base DEF: +" + eq.finaldefBonus, rx, sy, new Color(135, 215, 255), 1);
                    sy += 22;
                }
                if (eq.finalhpBonus > 0) {
                    theme.drawStylizedText(g2d, "Base HP: +" + eq.finalhpBonus, rx, sy, new Color(135, 240, 155), 1);
                    sy += 22;
                }
                theme.drawStylizedText(g2d, "+ Random Substats rolled on forge", rx, sy, new Color(210, 185, 255), 1);
            }

            int cy = 432;
            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
            theme.drawStylizedText(g2d, "REQUIRED MATERIALS:", rx, cy, new Color(255, 225, 125), 1);
            cy += 24;
            g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 13f));
            theme.drawStylizedText(g2d, "- " + BIOME_MAT_NAMES[activeBiome] + ": " + ownedMat + " / " + selRec.biomeMatQty,
            rx, cy, ownedMat >= selRec.biomeMatQty ? new Color(135, 245, 165) : new Color(255, 115, 115), 1);
            cy += 20;
            String extraName = (selRec.extraMatId == MAT_IRON_SCRAP) ? "Iron Scrap" : "Enhancement Stone";
            int ownedExtra = player.inventory.getMaterialCount(selRec.extraMatId);
            theme.drawStylizedText(g2d, "- " + extraName + ": " + ownedExtra + " / " + selRec.extraMatQty,
            rx, cy, ownedExtra >= selRec.extraMatQty ? new Color(135, 245, 165) : new Color(255, 115, 115), 1);
            cy += 20;
            if (selRec.coreCost > 0) {
                int ownedCore = player.inventory.getMaterialCount(MAT_SOUL_CORE);
                theme.drawStylizedText(g2d, "- Ancient Soul Core: " + ownedCore + " / " + selRec.coreCost,
                rx, cy, ownedCore >= selRec.coreCost ? new Color(135, 245, 165) : new Color(255, 115, 115), 1);
                cy += 20;
            }
            theme.drawStylizedText(g2d, "- Coin: " + player.inventory.coin + " / " + selRec.coinCost,
            rx, cy, player.inventory.coin >= selRec.coinCost ? new Color(255, 225, 110) : new Color(255, 115, 115), 1);

            boolean ok = canAfford(selRec, biomeMatId);
            theme.draw9SliceButton(g2d, btnCraft, "FORGE ITEM (Lv." + craftLv + ")",
            ok ? theme.btnGreen : theme.btnDarkWide, btnCraft.contains(mx, my), Color.WHITE, 14f, 2);
        }

        g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 12f));
        theme.drawStylizedText(g2d, statusMessage, rx, 544, statusColor, 1);

        if (hoveredPreview != null) {
            tooltip.draw(g2d, hoveredPreview, null, false, mx, my);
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
        theme.drawStylizedText(g2d, title, rect.x + 20, rect.y + 32, new Color(255, 220, 130), 2);
    }
}
