package GameStates;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import entities.Playertest;
import entities.StatModifier;
import entities.StatModifier.StatType;
import items.Equipment;
import items.Item;
import main.gamepanel;

public class ReforgePanel {

    public static int BASE_DUST_COST              = 1;
    public static int DUST_PER_RARITY_TIER        = 1;
    public static int FOCUSED_POOL_EXTRA_DUST     = 2;
    public static int BASE_COIN_MULTIPLIER        = 60;
    public static int CRYSTALS_PER_LOCKED_LINE    = 1;

    public static final int MAT_MAGIC_DUST        = 55;
    public static final int MAT_LOCK_CRYSTAL      = 56;

    public static final String[] POOL_LABELS      = { "ALL", "OFFENSE", "DEFENSE", "UTILITY" };

    public static final StatType[] OFFENSE_POOL = {
        StatType.DAMAGE, StatType.HASTE, StatType.ARMOR_PENETRATION,
        StatType.CRITICAL_RATE, StatType.CRITICAL_SEVERITY,
        StatType.SKILL_RECOVERY, StatType.CONTROL_POWER
    };

    public static final StatType[] DEFENSE_POOL = {
        StatType.HEALTH, StatType.ENERGY_SHIELD, StatType.HEALTH_REGEN,
        StatType.DEFENSE, StatType.BLOCK_RATE, StatType.BLOCK_SEVERITY,
        StatType.CONTROL_RESISTANCE
    };

    public static final StatType[] UTILITY_POOL = {
        StatType.MANA, StatType.STAMINA_REGEN, StatType.MOBILITY, StatType.EXP_GAIN, StatType.SOUL_ENERGY
    };

    private static final int LEFT_BOX_X = 85,   LEFT_BOX_Y = 96,  LEFT_BOX_W = 620, LEFT_BOX_H = 544;
    private static final int GRID_START_X = 115, GRID_START_Y = 154, SLOT_SIZE = 60, SLOT_GAP = 70, GRID_COLS = 6;
    private static final int RIGHT_BOX_X = 730, RIGHT_BOX_Y = 96, RIGHT_BOX_W = 465, RIGHT_BOX_H = 544;

    private final Playertest player;
    private final gamepanel gp;
    private final UITheme theme;

    private Equipment selectedEquip = null;
    private final boolean[] lockedSubstats = new boolean[5];
    private int selectedPoolIndex = 0;

    private String statusMessage = "Select an equipment to customize Substat Reforging.";
    private Color statusColor = new Color(210, 215, 225);

    private final Rectangle[] btnPoolFilters = new Rectangle[4];
    private final Rectangle btnUnlockAll;
    private final Rectangle btnReforgeTypes;
    private final Rectangle btnDivineValues;

    public ReforgePanel(Playertest player, gamepanel gp, UITheme theme) {
        this.player = player;
        this.gp = gp;
        this.theme = theme;

        int rx = RIGHT_BOX_X + 25;

        btnUnlockAll = new Rectangle(rx + 310, 160, 105, 26);

        for (int i = 0; i < 4; i++) {
            btnPoolFilters[i] = new Rectangle(rx + 103 + i * 79, 388, 75, 28);
        }

        btnReforgeTypes = new Rectangle(rx, 448, 202, 46);
        btnDivineValues = new Rectangle(rx + 213, 448, 202, 46);
    }

    public void update(int mx, int my) {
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
            int sx = GRID_START_X + (i % GRID_COLS) * SLOT_GAP;
            int sy = GRID_START_Y + (i / GRID_COLS) * SLOT_GAP;
            Rectangle r = new Rectangle(sx, sy, SLOT_SIZE, SLOT_SIZE);
            if (r.contains(mx, my)) {
                selectedEquip = allEqs.get(i);
                for (int k = 0; k < 5; k++) lockedSubstats[k] = false;
                gp.playSound(entities.SoundURL.UI_CLICK);
                return;
            }
        }

        if (selectedEquip == null) return;

        if (btnUnlockAll.contains(mx, my)) {
            for (int k = 0; k < 5; k++) lockedSubstats[k] = false;
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }

        if (selectedEquip.substats != null) {
            int rx = RIGHT_BOX_X + 25;
            for (int i = 0; i < selectedEquip.substats.size() && i < 5; i++) {
                Rectangle rowRect = new Rectangle(rx, 192 + i * 37, 415, 33);
                if (rowRect.contains(mx, my)) {
                    lockedSubstats[i] = !lockedSubstats[i];
                    gp.playSound(entities.SoundURL.UI_CLICK);
                    return;
                }
            }
        }

        for (int i = 0; i < 4; i++) {
            if (btnPoolFilters[i].contains(mx, my)) {
                selectedPoolIndex = i;
                gp.playSound(entities.SoundURL.UI_CLICK);
                return;
            }
        }

        if (btnReforgeTypes.contains(mx, my)) {
            executeReforge(selectedEquip, false);
            return;
        }

        if (btnDivineValues.contains(mx, my)) {
            executeReforge(selectedEquip, true);
        }
    }

    private StatType[] getActiveStatPool() {
        return switch (selectedPoolIndex) {
            case 1 -> OFFENSE_POOL;
            case 2 -> DEFENSE_POOL;
            case 3 -> UTILITY_POOL;
            default -> StatType.values();
        };
    }

    private int getLockedCount(Equipment eq) {
        if (eq == null || eq.substats == null) return 0;
        int count = 0;
        for (int i = 0; i < eq.substats.size() && i < 5; i++) {
            if (lockedSubstats[i]) count++;
        }
        return count;
    }

    private int getDustCost(Equipment eq) {
        int base = BASE_DUST_COST + eq.rarestatus.rare.ordinal() * DUST_PER_RARITY_TIER;
        int focusExtra = (selectedPoolIndex > 0) ? FOCUSED_POOL_EXTRA_DUST : 0;
        return base + focusExtra;
    }

    private int getCoinCost(Equipment eq) {
        return BASE_COIN_MULTIPLIER * (eq.rarestatus.rare.ordinal() + 1);
    }

    private void executeReforge(Equipment eq, boolean valuesOnlyMode) {
        if (eq.substats == null || eq.substats.isEmpty()) {
            eq.rollSubstats();
        }

        int lockedCount = getLockedCount(eq);
        if (lockedCount >= eq.substats.size()) {
            statusMessage = "All substats are locked! Unlock at least 1 line first.";
            statusColor = new Color(255, 225, 100);
            return;
        }

        int dustCost = getDustCost(eq);
        int lockCrystalCost = lockedCount * CRYSTALS_PER_LOCKED_LINE;
        int coinCost = getCoinCost(eq);

        if (player.inventory.coin < coinCost
                || player.inventory.getMaterialCount(MAT_MAGIC_DUST) < dustCost
                || player.inventory.getMaterialCount(MAT_LOCK_CRYSTAL) < lockCrystalCost) {
            statusMessage = String.format(java.util.Locale.ROOT, "Need %d Coin, %d Magic Dust & %d Lock Crystal!",
                    coinCost, dustCost, lockCrystalCost);
            statusColor = new Color(255, 95, 95);
            return;
        }

        player.inventory.coin -= coinCost;
        player.inventory.consumeMaterial(MAT_MAGIC_DUST, dustCost);
        if (lockCrystalCost > 0) {
            player.inventory.consumeMaterial(MAT_LOCK_CRYSTAL, lockCrystalCost);
        }

        int oldGs = eq.gearScore;
        StatType[] pool = getActiveStatPool();

        for (int i = 0; i < eq.substats.size() && i < 5; i++) {
            if (!lockedSubstats[i]) {
                if (valuesOnlyMode) {
                    StatModifier currentMod = eq.substats.get(i);
                    currentMod.RandomSubstats();
                } else {
                    StatType randomType = pool[(int) (Math.random() * pool.length)];
                    StatModifier newMod = new StatModifier(player, randomType, eq);
                    newMod.RandomSubstats();
                    eq.substats.set(i, newMod);
                }
            }
        }

        eq.calculateStats();
        player.stats.updatePlayerStats(player);
        gp.playSound(entities.SoundURL.BLACKSMITH_FORGE);

        int diffGs = eq.gearScore - oldGs;
        String sign = diffGs >= 0 ? "+" : "";
        String modeName = valuesOnlyMode ? "Divined Values!" : ("Reforged (" + POOL_LABELS[selectedPoolIndex] + ")!");
        statusMessage = String.format(java.util.Locale.ROOT, "%s New Gear Score: %d (%s%d)", modeName, eq.gearScore, sign, diffGs);
        statusColor = diffGs >= 0 ? new Color(110, 255, 140) : new Color(210, 150, 255);
    }

    private int getRollQualityPercent(StatModifier mod) {
        if (mod == null || mod.type == null) return 0;
        float min = 0f, max = 1f;
        switch (mod.type) {
            case DAMAGE ->            { min = 2f;    max = 6f; }
            case HASTE ->             { min = 0.02f; max = 0.06f; }
            case ARMOR_PENETRATION -> { min = 0.03f; max = 0.08f; }
            case CRITICAL_RATE ->     { min = 0.02f; max = 0.05f; }
            case CRITICAL_SEVERITY -> { min = 0.08f; max = 0.20f; }
            case SKILL_RECOVERY ->    { min = 0.03f; max = 0.08f; }
            case CONTROL_POWER ->     { min = 0.04f; max = 0.10f; }
            case HEALTH ->            { min = 15f;   max = 40f; }
            case ENERGY_SHIELD ->     { min = 10f;   max = 30f; }
            case HEALTH_REGEN ->      { min = 1.0f;  max = 3.5f; }
            case DEFENSE ->           { min = 2f;    max = 5f; }
            case BLOCK_RATE ->        { min = 0.02f; max = 0.06f; }
            case BLOCK_SEVERITY ->    { min = 0.05f; max = 0.12f; }
            case CONTROL_RESISTANCE ->{ min = 0.04f; max = 0.10f; }
            case MANA ->              { min = 10f;   max = 25f; }
            case STAMINA_REGEN ->     { min = 1.0f;  max = 3.5f; }
            case MOBILITY ->          { min = 0.02f; max = 0.06f; }
            case EXP_GAIN ->          { min = 0.03f; max = 0.10f; }
            case SOUL_ENERGY ->       { min = 5f;    max = 15f; }
        }
        float ratio = (mod.baseRollValue - min) / Math.max(0.0001f, max - min);
        return Math.max(0, Math.min(100, Math.round(ratio * 100f)));
    }

    private String getQualityGrade(int pct) {
        if (pct >= 90) return "S";
        if (pct >= 75) return "A";
        if (pct >= 50) return "B";
        return "C";
    }

    private Color getQualityColor(int pct) {
        if (pct >= 90) return new Color(255, 220, 65);
        if (pct >= 75) return new Color(205, 120, 255);
        if (pct >= 50) return new Color(95, 230, 135);
        return new Color(200, 205, 220);
    }

    private String formatSubstatLine(StatModifier mod) {
        if (mod == null || mod.type == null) return "Empty Slot";
        return switch (mod.type) {
            case DAMAGE -> "+" + (int) mod.damage + " Attack Damage";
            case DEFENSE -> "+" + (int) mod.defense + " Defense";
            case HEALTH -> "+" + (int) mod.maxHp + " Max Health";
            case ENERGY_SHIELD -> "+" + (int) mod.maxEnergyShield + " Energy Shield";
            case MANA -> "+" + (int) mod.maxMana + " Max Stamina";
            case STAMINA_REGEN -> String.format(java.util.Locale.ROOT, "+%.1f Stamina Regen/s", mod.staminaRegen);
            case SOUL_ENERGY -> "+" + (int) mod.maxSoulEnergy + " Max Soul Energy";
            case HEALTH_REGEN -> String.format(java.util.Locale.ROOT, "+%.1f HP Regen/s", mod.hpRegen);
            case HASTE -> String.format(java.util.Locale.ROOT, "+%.1f%% Attack Haste", mod.haste * 100);
            case ARMOR_PENETRATION -> String.format(java.util.Locale.ROOT, "+%.1f%% Armor Penetration", mod.armorPen * 100);
            case CRITICAL_RATE -> String.format(java.util.Locale.ROOT, "+%.1f%% Critical Rate", mod.critRate * 100);
            case CRITICAL_SEVERITY -> String.format(java.util.Locale.ROOT, "+%.1f%% Crit Severity", mod.critSeverity * 100);
            case SKILL_RECOVERY -> String.format(java.util.Locale.ROOT, "+%.1f%% Cooldown Recovery", mod.skillRecovery * 100);
            case CONTROL_POWER -> String.format(java.util.Locale.ROOT, "+%.1f%% Control Power", mod.controlPower * 100);
            case BLOCK_RATE -> String.format(java.util.Locale.ROOT, "+%.1f%% Block Rate", mod.blockRate * 100);
            case BLOCK_SEVERITY -> String.format(java.util.Locale.ROOT, "+%.1f%% Block Mitigation", mod.blockSeverity * 100);
            case CONTROL_RESISTANCE -> String.format(java.util.Locale.ROOT, "+%.1f%% Control Resist", mod.controlResist * 100);
            case MOBILITY -> String.format(java.util.Locale.ROOT, "+%.1f%% Move Speed", mod.mobility * 100);
            case EXP_GAIN -> String.format(java.util.Locale.ROOT, "+%.1f%% Bonus EXP", mod.expGain * 100);
        };
    }

    public void draw(Graphics2D g2d, int mx, int my) {
        // Khung bên trái: Danh sách trang bị
        RepairSalvagePanel.drawSectionBox(g2d, theme, LEFT_BOX_X, LEFT_BOX_Y, LEFT_BOX_W, LEFT_BOX_H,
                "SELECT EQUIPMENT TO REFORGE");

        List<Equipment> allEqs = getAllPlayerEquips();
        for (int i = 0; i < 36; i++) {
            int sx = GRID_START_X + (i % GRID_COLS) * SLOT_GAP;
            int sy = GRID_START_Y + (i / GRID_COLS) * SLOT_GAP;
            Rectangle r = new Rectangle(sx, sy, SLOT_SIZE, SLOT_SIZE);
            Equipment eq = (i < allEqs.size()) ? allEqs.get(i) : null;
            RepairSalvagePanel.drawEquipSlot(g2d, theme, r, eq, eq != null && eq == selectedEquip, r.contains(mx, my), false);
        }

        // Khung bên phải: Bàn Tẩy luyện tùy biến
        RepairSalvagePanel.drawSectionBox(g2d, theme, RIGHT_BOX_X, RIGHT_BOX_Y, RIGHT_BOX_W, RIGHT_BOX_H,
                "CUSTOM ENCHANT: SUBSTAT REFORGE");
        int rx = RIGHT_BOX_X + 25;

        if (selectedEquip != null) {
            if (theme.forgePedestal != null) {
                g2d.drawImage(theme.forgePedestal, rx, 146, 44, 44, null);
            }
            if (selectedEquip.image != null) {
                g2d.drawImage(selectedEquip.image, rx + 8, 154, 28, 28, null);
            }

            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 14f));
            theme.drawStylizedText(g2d, selectedEquip.name + " (GS: " + selectedEquip.gearScore + ")",
                    rx + 50, 162, RepairSalvagePanel.getRarityColor(selectedEquip.rarestatus.rare), 2);

            g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 12f));
            theme.drawStylizedText(g2d, "Click line to LOCK/UNLOCK (S/A/B/C = Perfection):",
                    rx + 50, 182, new Color(205, 210, 225), 1);
            RepairSalvagePanel.drawActionButton(g2d, theme, btnUnlockAll, "UNLOCK ALL",
                    mx, my, theme.btnRed, Color.WHITE, 11f);

            // Vẽ danh sách 1 -> 5 dòng Substats bằng khung 9-slice
            for (int i = 0; i < selectedEquip.substats.size() && i < 5; i++) {
                boolean locked = lockedSubstats[i];
                StatModifier mod = selectedEquip.substats.get(i);
                int qualityPct = getRollQualityPercent(mod);
                String grade = getQualityGrade(qualityPct);
                Color qualCol = getQualityColor(qualityPct);

                Rectangle rowRect = new Rectangle(rx, 192 + i * 37, 415, 33);
                BufferedImage rowImg = locked ? theme.btnAmber : theme.btnDarkWide;
                if (rowImg != null) {
                    theme.draw9Slice(g2d, rowImg, rowRect.x, rowRect.y, rowRect.width, rowRect.height, 8);
                } else {
                    g2d.setColor(locked ? new Color(75, 45, 95, 230) : new Color(28, 30, 42, 225));
                    g2d.fillRoundRect(rowRect.x, rowRect.y, rowRect.width, rowRect.height, 6, 6);
                }

                // Thanh tiến trình độ hoàn hảo của dòng roll
                g2d.setColor(new Color(qualCol.getRed(), qualCol.getGreen(), qualCol.getBlue(), 65));
                g2d.fillRoundRect(rowRect.x + 8, rowRect.y + rowRect.height - 6,
                        (int) ((rowRect.width - 16) * (qualityPct / 100.0)), 3, 2, 2);

                g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 12f));
                String prefix = locked ? "[LOCK] " : "[OPEN] ";
                Color textCol = locked ? new Color(255, 245, 165) : qualCol;
                theme.drawStylizedText(g2d, prefix + formatSubstatLine(mod),
                        rowRect.x + 14, rowRect.y + 21, textCol, 2);

                String gradeStr = String.format(java.util.Locale.ROOT, "[%s %d%%]", grade, qualityPct);
                int gw = g2d.getFontMetrics().stringWidth(gradeStr);
                theme.drawStylizedText(g2d, gradeStr, rowRect.x + rowRect.width - gw - 14, rowRect.y + 21, qualCol, 2);
            }

            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
            theme.drawStylizedText(g2d, "Target Pool:", rx, 407, new Color(190, 215, 255), 1);
            for (int i = 0; i < 4; i++) {
                boolean activePool = (i == selectedPoolIndex);
                BufferedImage poolImg = activePool ? theme.btnAmber : theme.btnDark;
                Color poolTxt = activePool ? new Color(255, 245, 160) : Color.WHITE;
                RepairSalvagePanel.drawActionButton(g2d, theme, btnPoolFilters[i], POOL_LABELS[i], mx, my, poolImg, poolTxt, 11f);
            }

            int dustCost = getDustCost(selectedEquip);
            int coinCost = getCoinCost(selectedEquip);
            int lockCost = getLockedCount(selectedEquip) * CRYSTALS_PER_LOCKED_LINE;
            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 12f));
            theme.drawStylizedText(g2d, String.format(java.util.Locale.ROOT, "Cost: %d Coin  |  %d Magic Dust  |  %d Lock Crystal",
                    coinCost, dustCost, lockCost), rx, 437, new Color(230, 210, 255), 1);
        } else {
            if (theme.forgePedestal != null) {
                g2d.drawImage(theme.forgePedestal, rx + 40, 168, 96, 96, null);
            }
            if (theme.anvilImg != null) {
                g2d.drawImage(theme.anvilImg, rx + 165, 174, 175, 90, null);
            }
            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
            theme.drawStylizedText(g2d, "Click an equipment on the left to inspect substats.",
                    rx + 25, 295, new Color(185, 190, 205), 1);
        }

        RepairSalvagePanel.drawActionButton(g2d, theme, btnReforgeTypes,
                "REFORGE (" + POOL_LABELS[selectedPoolIndex] + ")", mx, my,
                theme.btnRedWide != null ? theme.btnRedWide : theme.btnRed, new Color(255, 235, 160), 13f);
        RepairSalvagePanel.drawActionButton(g2d, theme, btnDivineValues,
                "DIVINE VALUES", mx, my, theme.btnGreen, Color.WHITE, 13f);

        RepairSalvagePanel.drawStatusBannerAndAnvil(g2d, theme, rx, 504, 415, statusMessage, statusColor);
    }
}   