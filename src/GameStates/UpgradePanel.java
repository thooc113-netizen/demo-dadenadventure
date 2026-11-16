package GameStates;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import entities.Playertest;
import items.Equipment;
import items.Item;
import main.gamepanel;

public class UpgradePanel {

    public static int MAX_UPGRADE_LEVEL = 15;
    public static int DOWNGRADE_PENALTY_START_LEVEL = 7;

    // Tỷ lệ thành công gốc (%) từ +0->+1 cho tới +14->+15 (15 mốc)
    public static final int[] BASE_SUCCESS_RATES = {
        100, 100, 100, 100, 100,
        85,  75,  65,
        55,  45,  35,  28,
        22,  18,  15
    };

    public static int EXTRA_RATE_PER_BONUS_STONE = 5;
    public static int MAX_BONUS_STONES = 5;
    public static int PITY_BONUS_PER_FAIL = 5;
    public static int BASE_COIN_MULTIPLIER = 25;
    public static int SYNC_COIN_PER_LEVEL = 80;
    public static int LEVELS_PER_SOUL_CORE = 5;

    public static final int MAT_IRON_SCRAP     = 53;
    public static final int MAT_ENHANCE_STONE  = 54;
    public static final int MAT_SOUL_CORE      = 57;
    public static final int MAT_PROTECT_SCROLL = 58;

    private static final int LEFT_BOX_X = 85,   LEFT_BOX_Y = 96,  LEFT_BOX_W = 620, LEFT_BOX_H = 544;
    private static final int GRID_START_X = 115, GRID_START_Y = 154, SLOT_SIZE = 60, SLOT_GAP = 70, GRID_COLS = 6;
    private static final int RIGHT_BOX_X = 730, RIGHT_BOX_Y = 96, RIGHT_BOX_W = 465, RIGHT_BOX_H = 544;

    private final Playertest player;
    private final gamepanel gp;
    private final UITheme theme;

    private Equipment selectedEquip = null;
    private boolean useProtectionScroll = false;
    private int bonusStones = 0;
    private int targetSyncLevel = 1;
    private int pityBonusRate = 0;

    private String statusMessage = "Select an equipment to customize Enhancement or Level Up.";
    private Color statusColor = new Color(210, 215, 225);

    private final Rectangle btnStoneMinus, btnStonePlus;
    private final Rectangle btnLvMinus5, btnLvMinus1, btnLvPlus1, btnLvPlus5, btnLvMax;
    private final Rectangle btnToggleScroll;
    private final Rectangle btnEnhance, btnLevelSync;

    public UpgradePanel(Playertest player, gamepanel gp, UITheme theme) {
        this.player = player;
        this.gp = gp;
        this.theme = theme;

        int rx = RIGHT_BOX_X + 25;
        btnStoneMinus   = new Rectangle(rx + 280, 324, 40, 28);
        btnStonePlus    = new Rectangle(rx + 375, 324, 40, 28);

        btnLvMinus5     = new Rectangle(rx + 185, 360, 42, 28);
        btnLvMinus1     = new Rectangle(rx + 231, 360, 38, 28);
        btnLvPlus1      = new Rectangle(rx + 273, 360, 38, 28);
        btnLvPlus5      = new Rectangle(rx + 315, 360, 42, 28);
        btnLvMax        = new Rectangle(rx + 361, 360, 54, 28);

        btnToggleScroll = new Rectangle(rx, 398, 415, 36);
        btnEnhance      = new Rectangle(rx, 446, 202, 46);
        btnLevelSync    = new Rectangle(rx + 213, 446, 202, 46);
    }

    public void update(int mx, int my) {
        if (selectedEquip != null) {
            int minLv = Math.min(selectedEquip.level + 1, player.stats.level);
            if (targetSyncLevel < minLv) targetSyncLevel = minLv;
            if (targetSyncLevel > player.stats.level) targetSyncLevel = player.stats.level;
        }
    }

    private List<Equipment> getAllPlayerEquips() {
        List<Equipment> list = new ArrayList<>();
        Equipment[] eqs = {
            player.inventory.currentWeapon, player.inventory.currentArmor,
            player.inventory.currentHelmet, player.inventory.currentShield,
            player.inventory.currentGloves, player.inventory.currentBoots,
            player.inventory.currentRing, player.inventory.currentArtifact
        };
        for (Equipment e : eqs) {
            if (e != null) list.add(e);
        }
        for (Item it : player.inventory.items) {
            if (it instanceof Equipment eq) list.add(eq);
        }
        return list;
    }

    public void handleMouseClick(int mx, int my) {
        List<Equipment> allEqs = getAllPlayerEquips();
        for (int i = 0; i < allEqs.size() && i < 36; i++) {
            int slotX = GRID_START_X + (i % GRID_COLS) * SLOT_GAP;
            int slotY = GRID_START_Y + (i / GRID_COLS) * SLOT_GAP;
            Rectangle r = new Rectangle(slotX, slotY, SLOT_SIZE, SLOT_SIZE);
            if (r.contains(mx, my)) {
                selectedEquip = allEqs.get(i);
                bonusStones = 0;
                targetSyncLevel = Math.max(selectedEquip.level, player.stats.level);
                gp.playSound(entities.SoundURL.UI_CLICK);
                return;
            }
        }

        if (selectedEquip == null) return;

        if (btnStoneMinus.contains(mx, my)) {
            bonusStones = Math.max(0, bonusStones - 1);
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }
        if (btnStonePlus.contains(mx, my)) {
            bonusStones = Math.min(MAX_BONUS_STONES, bonusStones + 1);
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }

        int minTarget = Math.min(selectedEquip.level + 1, player.stats.level);
        int maxTarget = Math.max(selectedEquip.level, player.stats.level);
        if (btnLvMinus5.contains(mx, my)) {
            targetSyncLevel = Math.max(minTarget, targetSyncLevel - 5);
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }
        if (btnLvMinus1.contains(mx, my)) {
            targetSyncLevel = Math.max(minTarget, targetSyncLevel - 1);
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }
        if (btnLvPlus1.contains(mx, my)) {
            targetSyncLevel = Math.min(maxTarget, targetSyncLevel + 1);
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }
        if (btnLvPlus5.contains(mx, my)) {
            targetSyncLevel = Math.min(maxTarget, targetSyncLevel + 5);
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }
        if (btnLvMax.contains(mx, my)) {
            targetSyncLevel = maxTarget;
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }

        if (btnToggleScroll.contains(mx, my)) {
            useProtectionScroll = !useProtectionScroll;
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }

        if (btnEnhance.contains(mx, my)) {
            attemptEnhance(selectedEquip);
            return;
        }

        if (btnLevelSync.contains(mx, my)) {
            attemptCustomLevelSync(selectedEquip);
        }
    }

    public int getFinalSuccessRate(int currentPlus) {
        int idx = Math.max(0, Math.min(BASE_SUCCESS_RATES.length - 1, currentPlus));
        int base = BASE_SUCCESS_RATES[idx];
        int total = base + (bonusStones * EXTRA_RATE_PER_BONUS_STONE) + pityBonusRate;
        return Math.min(100, total);
    }

    private int getEnhanceCoinCost(Equipment eq) {
        int nextPlus = eq.upgradelevel + 1;
        return (nextPlus * nextPlus * 8 + nextPlus * BASE_COIN_MULTIPLIER) * (eq.rarestatus.rare.ordinal() + 1);
    }

    private int getTotalStoneCost(Equipment eq) {
        int baseStone = 1 + ((eq.upgradelevel + 1) / 3);
        return baseStone + bonusStones;
    }

    private int getScrapCost(Equipment eq) {
        return (eq.upgradelevel + 1) * 2;
    }

    private void attemptEnhance(Equipment eq) {
        if (eq.upgradelevel >= MAX_UPGRADE_LEVEL) {
            statusMessage = "Equipment has reached Maximum Enhancement (+" + MAX_UPGRADE_LEVEL + ")!";
            statusColor = new Color(255, 225, 100);
            return;
        }

        int coinCost  = getEnhanceCoinCost(eq);
        int stoneCost = getTotalStoneCost(eq);
        int scrapCost = getScrapCost(eq);

        if (player.inventory.coin < coinCost
                || player.inventory.getMaterialCount(MAT_ENHANCE_STONE) < stoneCost
                || player.inventory.getMaterialCount(MAT_IRON_SCRAP) < scrapCost) {
            statusMessage = "Insufficient Coin, Enhancement Stone, or Iron Scrap!";
            statusColor = new Color(255, 95, 95);
            return;
        }

        if (useProtectionScroll && player.inventory.getMaterialCount(MAT_PROTECT_SCROLL) < 1) {
            statusMessage = "You do not have any Protection Scrolls (ID 58)!";
            statusColor = new Color(255, 95, 95);
            return;
        }

        player.inventory.coin -= coinCost;
        player.inventory.consumeMaterial(MAT_ENHANCE_STONE, stoneCost);
        player.inventory.consumeMaterial(MAT_IRON_SCRAP, scrapCost);
        if (useProtectionScroll) {
            player.inventory.consumeMaterial(MAT_PROTECT_SCROLL, 1);
        }

        int rate = getFinalSuccessRate(eq.upgradelevel);
        if (Math.random() * 100 < rate) {
            eq.upgradelevel++;
            pityBonusRate = 0;
            eq.calculateStats();
            player.stats.updatePlayerStats(player);
            gp.playSound(entities.SoundURL.BLACKSMITH_FORGE);
            statusMessage = "SUCCESS! " + eq.name + " enhanced to +" + eq.upgradelevel + "!";
            statusColor = new Color(110, 255, 140);
        } else {
            pityBonusRate += PITY_BONUS_PER_FAIL;
            if (!useProtectionScroll && eq.upgradelevel >= DOWNGRADE_PENALTY_START_LEVEL) {
                eq.upgradelevel--;
                eq.calculateStats();
                player.stats.updatePlayerStats(player);
                statusMessage = "FAILED! Dropped to +" + eq.upgradelevel + " (Pity Bonus +" + pityBonusRate + "%).";
            } else {
                statusMessage = "FAILED! Gear safe (Pity Bonus +" + pityBonusRate + "%).";
            }
            gp.playSound(entities.SoundURL.UI_ERROR);
            statusColor = new Color(255, 115, 95);
        }
    }

    private void attemptCustomLevelSync(Equipment eq) {
        if (eq.level >= player.stats.level) {
            statusMessage = "Item level is already >= your Player Level (" + player.stats.level + ")!";
            statusColor = new Color(255, 225, 100);
            return;
        }

        int levelsToGain = Math.max(1, targetSyncLevel - eq.level);
        int coinCost = levelsToGain * SYNC_COIN_PER_LEVEL;
        int coreCost = Math.max(1, (int) Math.ceil((double) levelsToGain / LEVELS_PER_SOUL_CORE));

        if (player.inventory.coin < coinCost || player.inventory.getMaterialCount(MAT_SOUL_CORE) < coreCost) {
            statusMessage = String.format(java.util.Locale.ROOT, "Need %d Soul Core & %d Coin to upgrade to Lv.%d!", coreCost, coinCost, targetSyncLevel);
            statusColor = new Color(255, 95, 95);
            return;
        }

        player.inventory.coin -= coinCost;
        player.inventory.consumeMaterial(MAT_SOUL_CORE, coreCost);
        eq.level = targetSyncLevel;
        targetSyncLevel = Math.max(eq.level, player.stats.level);
        eq.calculateStats();
        player.stats.updatePlayerStats(player);
        gp.playSound(entities.SoundURL.BLACKSMITH_FORGE);
        statusMessage = "LEVEL UP! " + eq.name + " upgraded to Level " + eq.level + "!";
        statusColor = new Color(120, 235, 255);
    }

    private List<String> buildDynamicStatPreview(Equipment eq, int previewPlus) {
        List<String> lines = new ArrayList<>();
        int origPlus = eq.upgradelevel;

        int curGs  = eq.gearScore;
        int curAtk = eq.finalatkBonus;
        int curDef = eq.finaldefBonus;
        int curHp  = eq.finalhpBonus;
        double curHaste = eq.finalHasteBonus;
        double curCrit  = eq.finalCritRateBonus;
        double curBlock = eq.finalBlockRateBonus;
        double curMob   = eq.finalMobilityBonus;

        eq.upgradelevel = previewPlus;
        eq.calculateStats();

        lines.add(String.format(java.util.Locale.ROOT, "Gear Score:   %d  ->  %d (+%d)", curGs, eq.gearScore, eq.gearScore - curGs));
        if (curAtk > 0 || eq.finalatkBonus > 0)
            lines.add(String.format(java.util.Locale.ROOT, "Attack:       %d  ->  %d (+%d)", curAtk, eq.finalatkBonus, eq.finalatkBonus - curAtk));
        if (curDef > 0 || eq.finaldefBonus > 0)
            lines.add(String.format(java.util.Locale.ROOT, "Defense:      %d  ->  %d (+%d)", curDef, eq.finaldefBonus, eq.finaldefBonus - curDef));
        if (curHp > 0 || eq.finalhpBonus > 0)
            lines.add(String.format(java.util.Locale.ROOT, "Max Health:   %d  ->  %d (+%d)", curHp, eq.finalhpBonus, eq.finalhpBonus - curHp));
        if (curHaste > 0 || eq.finalHasteBonus > 0)
            lines.add(String.format(java.util.Locale.ROOT, "Attack Haste: %.1f%% -> %.1f%%", curHaste * 100, eq.finalHasteBonus * 100));
        if (curCrit > 0 || eq.finalCritRateBonus > 0)
            lines.add(String.format(java.util.Locale.ROOT, "Crit Rate:    %.1f%% -> %.1f%%", curCrit * 100, eq.finalCritRateBonus * 100));
        if (curBlock > 0 || eq.finalBlockRateBonus > 0)
            lines.add(String.format(java.util.Locale.ROOT, "Block Rate:   %.1f%% -> %.1f%%", curBlock * 100, eq.finalBlockRateBonus * 100));
        if (curMob > 0 || eq.finalMobilityBonus > 0)
            lines.add(String.format(java.util.Locale.ROOT, "Move Speed:   %.1f%% -> %.1f%%", curMob * 100, eq.finalMobilityBonus * 100));

        eq.upgradelevel = origPlus;
        eq.calculateStats();
        return lines;
    }

    public void draw(Graphics2D g2d, int mx, int my) {
        // Khung bên trái: Lưới trang bị
        RepairSalvagePanel.drawSectionBox(g2d, theme, LEFT_BOX_X, LEFT_BOX_Y, LEFT_BOX_W, LEFT_BOX_H,
                "ALL EQUIPMENT (EQUIPPED & BAG)");

        List<Equipment> allEqs = getAllPlayerEquips();
        for (int i = 0; i < 36; i++) {
            int slotX = GRID_START_X + (i % GRID_COLS) * SLOT_GAP;
            int slotY = GRID_START_Y + (i / GRID_COLS) * SLOT_GAP;
            Rectangle r = new Rectangle(slotX, slotY, SLOT_SIZE, SLOT_SIZE);
            Equipment eq = (i < allEqs.size()) ? allEqs.get(i) : null;
            RepairSalvagePanel.drawEquipSlot(g2d, theme, r, eq, eq != null && eq == selectedEquip, r.contains(mx, my), false);
        }

        // Khung bên phải: Bàn rèn cường hóa & nâng cấp
        RepairSalvagePanel.drawSectionBox(g2d, theme, RIGHT_BOX_X, RIGHT_BOX_Y, RIGHT_BOX_W, RIGHT_BOX_H,
                "CUSTOM FORGE: ENHANCE & LEVEL UP");
        int rx = RIGHT_BOX_X + 25;

        if (selectedEquip != null) {
            int curPlus = selectedEquip.upgradelevel;
            int nextPlus = Math.min(MAX_UPGRADE_LEVEL, curPlus + 1);

            if (theme.forgePedestal != null) {
                g2d.drawImage(theme.forgePedestal, rx, 148, 76, 76, null);
            }
            if (selectedEquip.image != null) {
                g2d.drawImage(selectedEquip.image, rx + 18, 166, 40, 40, null);
            }

            int infoX = rx + 86;
            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 15f));
            theme.drawStylizedText(g2d, selectedEquip.name + " [+" + curPlus + " -> +" + nextPlus + "]",
                    infoX, 164, RepairSalvagePanel.getRarityColor(selectedEquip.rarestatus.rare), 2);

            g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 13f));
            List<String> statLines = buildDynamicStatPreview(selectedEquip, nextPlus);
            for (int i = 0; i < Math.min(5, statLines.size()); i++) {
                Color c = (i == 0) ? new Color(255, 225, 100) : Color.WHITE;
                theme.drawStylizedText(g2d, statLines.get(i), infoX, 186 + i * 20, c, 1);
            }

            int rate = getFinalSuccessRate(curPlus);
            int coinCost  = getEnhanceCoinCost(selectedEquip);
            int stoneCost = getTotalStoneCost(selectedEquip);
            int scrapCost = getScrapCost(selectedEquip);

            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
            String rateStr = String.format(java.util.Locale.ROOT, "Success Rate: %d%% (Bonus Stone +%d%% | Pity +%d%%)",
                    rate, bonusStones * EXTRA_RATE_PER_BONUS_STONE, pityBonusRate);
            theme.drawStylizedText(g2d, rateStr, rx, 292,
                    rate >= 80 ? new Color(110, 255, 140) : (rate >= 50 ? new Color(255, 195, 80) : new Color(255, 95, 95)), 1);

            g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 13f));
            theme.drawStylizedText(g2d, String.format(java.util.Locale.ROOT, "Enhance Cost: %d Coin | %d Stone | %d Scrap",
                    coinCost, stoneCost, scrapCost), rx, 313, new Color(215, 220, 235), 1);

            // Hàng tùy chỉnh 1: Thêm/bớt Đá Cường Hóa phụ trợ
            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
            theme.drawStylizedText(g2d, "Extra Stone Boost (+" + (bonusStones * EXTRA_RATE_PER_BONUS_STONE) + "%):",
                    rx, 343, new Color(145, 240, 175), 1);
            RepairSalvagePanel.drawActionButton(g2d, theme, btnStoneMinus, "-", mx, my, theme.btnRed, Color.WHITE, 14f);
            theme.drawStylizedText(g2d, "+" + bonusStones, rx + 338, 343, new Color(255, 235, 120), 2);
            RepairSalvagePanel.drawActionButton(g2d, theme, btnStonePlus, "+", mx, my, theme.btnGreen, Color.WHITE, 14f);

            // Hàng tùy chỉnh 2: Chọn mức Level muốn nâng
            int lvGain = Math.max(0, targetSyncLevel - selectedEquip.level);
            int syncCores = lvGain > 0 ? Math.max(1, (int) Math.ceil((double) lvGain / LEVELS_PER_SOUL_CORE)) : 0;
            theme.drawStylizedText(g2d, String.format(java.util.Locale.ROOT, "Target Lv: %d -> %d (%d Core)",
                    selectedEquip.level, targetSyncLevel, syncCores), rx, 379, new Color(130, 225, 255), 1);

            RepairSalvagePanel.drawActionButton(g2d, theme, btnLvMinus5, "-5", mx, my, theme.btnDark, Color.WHITE, 12f);
            RepairSalvagePanel.drawActionButton(g2d, theme, btnLvMinus1, "-1", mx, my, theme.btnDark, Color.WHITE, 12f);
            RepairSalvagePanel.drawActionButton(g2d, theme, btnLvPlus1, "+1", mx, my, theme.btnAmber, Color.WHITE, 12f);
            RepairSalvagePanel.drawActionButton(g2d, theme, btnLvPlus5, "+5", mx, my, theme.btnAmber, Color.WHITE, 12f);
            RepairSalvagePanel.drawActionButton(g2d, theme, btnLvMax, "MAX", mx, my, theme.btnGreen, new Color(255, 245, 160), 12f);
        } else {
            if (theme.forgePedestal != null) {
                g2d.drawImage(theme.forgePedestal, rx + 40, 168, 96, 96, null);
            }
            if (theme.anvilImg != null) {
                g2d.drawImage(theme.anvilImg, rx + 165, 174, 175, 90, null);
            }
            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
            theme.drawStylizedText(g2d, "Click an equipment on the left to start customizing.",
                    rx + 22, 295, new Color(185, 190, 205), 1);
        }

        String scrollTxt = "Protection Scroll: " + (useProtectionScroll ? "ENABLED (Safe on Fail)" : "DISABLED (Click to Toggle)");
        BufferedImage scrollBtnImg = useProtectionScroll ? theme.btnGreen : theme.btnDarkWide;
        RepairSalvagePanel.drawActionButton(g2d, theme, btnToggleScroll, scrollTxt, mx, my,
                scrollBtnImg, useProtectionScroll ? new Color(230, 255, 235) : new Color(210, 215, 225), 13f);

        RepairSalvagePanel.drawActionButton(g2d, theme, btnEnhance, "ENHANCE (+1)", mx, my,
                theme.btnAmber, new Color(255, 245, 180), 13f);
        RepairSalvagePanel.drawActionButton(g2d, theme, btnLevelSync, "UPGRADE LEVEL", mx, my,
                theme.btnGreen, Color.WHITE, 13f);

        RepairSalvagePanel.drawStatusBannerAndAnvil(g2d, theme, rx, 504, 415, statusMessage, statusColor);
    }
}