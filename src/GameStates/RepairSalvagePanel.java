package GameStates;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import entities.Playertest;
import items.Equipment;
import items.Item;
import items.ItemRegistry;
import items.Rarity.rarity;
import main.gamepanel;

public class RepairSalvagePanel {

    // =========================================================================
    // 1. BẢNG CẤU HÌNH TÙY BIẾN (BALANCE & LAYOUT)
    // =========================================================================
    public static double REPAIR_COIN_PER_DURABILITY = 0.6;
    public static int DURABILITY_PER_IRON_SCRAP     = 40;

    public static int BASE_SCRAP_YIELD              = 2;
    public static int SCRAP_PER_RARITY_TIER         = 2;
    public static int SCRAP_REFUND_PER_PLUS         = 1;
    public static int STONE_REFUND_DIVISOR          = 2;

    public static final double[] REPAIR_RATIOS      = { 0.25, 0.50, 0.75, 1.00 };
    public static final String[] REPAIR_LABELS      = { "25%", "50%", "75%", "MAX" };

    public static final int MAT_IRON_SCRAP          = 53;
    public static final int MAT_ENHANCE_STONE       = 54;
    public static final int MAT_MAGIC_DUST          = 55;
    public static final int MAT_SOUL_CORE           = 57;

    // Tọa độ Layout chuẩn xác (không chồng chữ, căn lề đối xứng)
    private static final int LEFT_BOX_X = 85,    LEFT_BOX_Y = 96,  LEFT_BOX_W = 620, LEFT_BOX_H = 544;
    private static final int EQUIP_START_X = 115, EQUIP_START_Y = 172, EQUIP_COLS = 4;
    private static final int BAG_START_X = 115,   BAG_START_Y = 334,   BAG_COLS = 6, MAX_BAG_SLOTS = 24;
    private static final int SLOT_SIZE = 60,      SLOT_GAP = 68;
    private static final int RIGHT_BOX_X = 730,  RIGHT_BOX_Y = 96, RIGHT_BOX_W = 465, RIGHT_BOX_H = 544;

    // =========================================================================
    // 2. BIẾN TRẠNG THÁI (STATE VARIABLES)
    // =========================================================================
    private final Playertest player;
    private final gamepanel gp;
    private final UITheme theme;

    private Equipment selectedEquip = null;
    private boolean selectedFromEquipped = false;

    private int repairRatioIndex = 3;
    private int maxBulkRarityIndex = 1;
    private boolean protectEnhancedInBulk = true;

    private String statusMessage = "Select an equipment to customize Repair or Smelt.";
    private Color statusColor = new Color(210, 215, 225);

    private final Rectangle[] btnRepairSteps = new Rectangle[4];
    private final Rectangle btnBulkTierMinus, btnBulkTierPlus;
    private final Rectangle btnToggleProtectPlus;
    private final Rectangle btnRepairSingle, btnRepairAll;
    private final Rectangle btnSalvage, btnBulkSalvage;

    public RepairSalvagePanel(Playertest player, gamepanel gp, UITheme theme) {
        this.player = player;
        this.gp = gp;
        this.theme = theme;

        int rx = RIGHT_BOX_X + 25;

        for (int i = 0; i < 4; i++) {
            btnRepairSteps[i] = new Rectangle(rx + 151 + i * 66, 286, 62, 28);
        }

        btnBulkTierMinus     = new Rectangle(rx + 275, 324, 40, 28);
        btnBulkTierPlus      = new Rectangle(rx + 375, 324, 40, 28);

        btnToggleProtectPlus = new Rectangle(rx, 362, 415, 36);

        btnRepairSingle      = new Rectangle(rx, 410, 202, 44);
        btnRepairAll         = new Rectangle(rx + 213, 410, 202, 44);
        btnSalvage           = new Rectangle(rx, 464, 202, 44);
        btnBulkSalvage       = new Rectangle(rx + 213, 464, 202, 44);
    }

    public void update(int mx, int my) {
    }

    private List<Equipment> getEquippedList() {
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
        return list;
    }

    private List<Equipment> getBagEquipments() {
        List<Equipment> list = new ArrayList<>();
        for (Item it : player.inventory.items) {
            if (it instanceof Equipment eq) list.add(eq);
        }
        return list;
    }

    public void handleMouseClick(int mx, int my) {
        List<Equipment> equipped = getEquippedList();
        for (int i = 0; i < equipped.size(); i++) {
            int sx = EQUIP_START_X + (i % EQUIP_COLS) * SLOT_GAP;
            int sy = EQUIP_START_Y + (i / EQUIP_COLS) * SLOT_GAP;
            Rectangle r = new Rectangle(sx, sy, SLOT_SIZE, SLOT_SIZE);
            if (r.contains(mx, my)) {
                selectedEquip = equipped.get(i);
                selectedFromEquipped = true;
                gp.playSound(entities.SoundURL.UI_CLICK);
                return;
            }
        }

        List<Equipment> bagEqs = getBagEquipments();
        for (int i = 0; i < bagEqs.size() && i < MAX_BAG_SLOTS; i++) {
            int sx = BAG_START_X + (i % BAG_COLS) * SLOT_GAP;
            int sy = BAG_START_Y + (i / BAG_COLS) * SLOT_GAP;
            Rectangle r = new Rectangle(sx, sy, SLOT_SIZE, SLOT_SIZE);
            if (r.contains(mx, my)) {
                selectedEquip = bagEqs.get(i);
                selectedFromEquipped = false;
                gp.playSound(entities.SoundURL.UI_CLICK);
                return;
            }
        }

        for (int i = 0; i < 4; i++) {
            if (btnRepairSteps[i].contains(mx, my)) {
                repairRatioIndex = i;
                gp.playSound(entities.SoundURL.UI_CLICK);
                return;
            }
        }

        if (btnBulkTierMinus.contains(mx, my)) {
            maxBulkRarityIndex = Math.max(0, maxBulkRarityIndex - 1);
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }
        if (btnBulkTierPlus.contains(mx, my)) {
            maxBulkRarityIndex = Math.min(rarity.values().length - 2, maxBulkRarityIndex + 1);
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }

        if (btnToggleProtectPlus.contains(mx, my)) {
            protectEnhancedInBulk = !protectEnhancedInBulk;
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }

        if (btnRepairSingle.contains(mx, my) && selectedEquip != null) {
            repairEquipmentCustom(selectedEquip, REPAIR_RATIOS[repairRatioIndex]);
            return;
        }

        if (btnRepairAll.contains(mx, my)) {
            repairAllEquipped();
            return;
        }

        if (btnSalvage.contains(mx, my) && selectedEquip != null) {
            if (selectedFromEquipped) {
                statusMessage = "Cannot smelt equipped gear! Unequip it first.";
                statusColor = new Color(255, 95, 95);
            } else {
                int[] yield = getSalvageYield(selectedEquip);
                salvageSingleEquipment(selectedEquip);
                selectedEquip = null;
                gp.playSound(entities.SoundURL.BLACKSMITH_REPAIR);
                statusMessage = String.format(java.util.Locale.ROOT, "Smelted! +%d Coin, +%d Scrap, +%d Stone, +%d Dust, +%d Core",
                        yield[4], yield[0], yield[1], yield[2], yield[3]);
                statusColor = new Color(120, 235, 255);
            }
            return;
        }

        if (btnBulkSalvage.contains(mx, my)) {
            bulkSalvageCustom();
        }
    }

    private int getPointsToRepair(Equipment eq, double ratio) {
        int missing = Math.max(0, eq.MaxDurability - eq.Durability);
        if (missing == 0) return 0;
        return Math.max(1, (int) Math.ceil(missing * ratio));
    }

    private int getRepairCoinCost(Equipment eq, int pointsToRestore) {
        if (pointsToRestore <= 0) return 0;
        return (int) Math.ceil(pointsToRestore * REPAIR_COIN_PER_DURABILITY * eq.rarestatus.rarityMultiplier());
    }

    private int getRepairScrapCost(int pointsToRestore) {
        if (pointsToRestore <= 0) return 0;
        return Math.max(1, (int) Math.ceil((double) pointsToRestore / DURABILITY_PER_IRON_SCRAP));
    }

    public int[] getSalvageYield(Equipment eq) {
        int tier = eq.rarestatus.rare.ordinal();
        int plus = eq.upgradelevel;

        int scrapGain = BASE_SCRAP_YIELD + (tier * SCRAP_PER_RARITY_TIER) + (plus * SCRAP_REFUND_PER_PLUS);
        int stoneGain = (tier >= 1 ? (1 + tier) : 0) + (plus / STONE_REFUND_DIVISOR);
        int dustGain  = (tier >= 2) ? (tier + (plus / 4)) : 0;
        int coreGain  = (tier >= 4 || plus >= 10) ? 1 : 0;
        int coinGain  = 15 * (tier + 1) + (plus * 25);

        return new int[]{ scrapGain, stoneGain, dustGain, coreGain, coinGain };
    }

    private boolean matchesBulkFilter(Equipment eq) {
        if (eq == null) return false;
        if (protectEnhancedInBulk && eq.upgradelevel > 0) return false;
        return eq.rarestatus.rare.ordinal() <= maxBulkRarityIndex;
    }

    private void repairEquipmentCustom(Equipment eq, double ratio) {
        int pts = getPointsToRepair(eq, ratio);
        if (pts <= 0) {
            statusMessage = "Equipment is already at 100% Durability!";
            statusColor = new Color(255, 225, 100);
            return;
        }

        int coinCost = getRepairCoinCost(eq, pts);
        int scrapCost = getRepairScrapCost(pts);

        if (player.inventory.coin < coinCost || player.inventory.getMaterialCount(MAT_IRON_SCRAP) < scrapCost) {
            statusMessage = "Not enough Coin or Iron Scrap for this repair amount!";
            statusColor = new Color(255, 95, 95);
            return;
        }

        player.inventory.coin -= coinCost;
        player.inventory.consumeMaterial(MAT_IRON_SCRAP, scrapCost);
        eq.Durability = Math.min(eq.MaxDurability, eq.Durability + pts);
        eq.calculateStats();
        player.stats.updatePlayerStats(player);
        gp.playSound(entities.SoundURL.BLACKSMITH_REPAIR);
        statusMessage = String.format(java.util.Locale.ROOT, "Repaired +%d Durability (%d/%d)!", pts, eq.Durability, eq.MaxDurability);
        statusColor = new Color(110, 255, 140);
    }

    private void repairAllEquipped() {
        List<Equipment> equipped = getEquippedList();
        int totalCoin = 0, totalScrap = 0;
        for (Equipment eq : equipped) {
            int pts = getPointsToRepair(eq, 1.0);
            if (pts > 0) {
                totalCoin += getRepairCoinCost(eq, pts);
                totalScrap += getRepairScrapCost(pts);
            }
        }
        if (totalCoin == 0 && totalScrap == 0) {
            statusMessage = "All equipped items are already at 100% Durability!";
            statusColor = new Color(255, 225, 100);
            return;
        }
        if (player.inventory.coin < totalCoin || player.inventory.getMaterialCount(MAT_IRON_SCRAP) < totalScrap) {
            statusMessage = "Need " + totalCoin + " Coin & " + totalScrap + " Iron Scrap to repair all!";
            statusColor = new Color(255, 95, 95);
            return;
        }

        player.inventory.coin -= totalCoin;
        player.inventory.consumeMaterial(MAT_IRON_SCRAP, totalScrap);
        for (Equipment eq : equipped) {
            eq.Durability = eq.MaxDurability;
            eq.calculateStats();
        }
        player.stats.updatePlayerStats(player);
        gp.playSound(entities.SoundURL.BLACKSMITH_REPAIR);
        statusMessage = "Repaired all equipped items to 100% Durability!";
        statusColor = new Color(110, 255, 140);
    }

    private void salvageSingleEquipment(Equipment eq) {
        int[] yield = getSalvageYield(eq);
        player.inventory.removeItem(eq);
        if (yield[0] > 0) player.inventory.addItem(ItemRegistry.createItem(MAT_IRON_SCRAP, yield[0]));
        if (yield[1] > 0) player.inventory.addItem(ItemRegistry.createItem(MAT_ENHANCE_STONE, yield[1]));
        if (yield[2] > 0) player.inventory.addItem(ItemRegistry.createItem(MAT_MAGIC_DUST, yield[2]));
        if (yield[3] > 0) player.inventory.addItem(ItemRegistry.createItem(MAT_SOUL_CORE, yield[3]));
        if (yield[4] > 0) player.inventory.coin += yield[4];
    }

    private void bulkSalvageCustom() {
        List<Equipment> bagEqs = getBagEquipments();
        int count = 0;
        int totalScrap = 0, totalStone = 0, totalDust = 0;

        for (Equipment eq : bagEqs) {
            if (matchesBulkFilter(eq)) {
                int[] y = getSalvageYield(eq);
                totalScrap += y[0];
                totalStone += y[1];
                totalDust  += y[2];
                salvageSingleEquipment(eq);
                if (eq == selectedEquip) selectedEquip = null;
                count++;
            }
        }

        if (count > 0) {
            gp.playSound(entities.SoundURL.BLACKSMITH_REPAIR);
            statusMessage = String.format(java.util.Locale.ROOT, "Bulk Smelted %d items! (+%d Scrap, +%d Stone, +%d Dust)",
                    count, totalScrap, totalStone, totalDust);
            statusColor = new Color(110, 255, 140);
        } else {
            statusMessage = "No bag items matched your current Bulk Smelt filter.";
            statusColor = new Color(255, 225, 100);
        }
    }

    public void draw(Graphics2D g2d, int mx, int my) {
        // Khung bên trái: Danh sách trang bị đang mặc & trong túi
        drawSectionBox(g2d, theme, LEFT_BOX_X, LEFT_BOX_Y, LEFT_BOX_W, LEFT_BOX_H, "EQUIPPED GEAR & INVENTORY BAG");

        g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
        theme.drawStylizedText(g2d, "Currently Equipped (Click to Inspect / Repair):",
                EQUIP_START_X, 162, new Color(255, 220, 115), 1);

        List<Equipment> equipped = getEquippedList();
        for (int i = 0; i < 8; i++) {
            int sx = EQUIP_START_X + (i % EQUIP_COLS) * SLOT_GAP;
            int sy = EQUIP_START_Y + (i / EQUIP_COLS) * SLOT_GAP;
            Rectangle r = new Rectangle(sx, sy, SLOT_SIZE, SLOT_SIZE);
            Equipment eq = (i < equipped.size()) ? equipped.get(i) : null;
            drawEquipSlot(g2d, theme, r, eq, eq != null && eq == selectedEquip, r.contains(mx, my), false);
        }

        g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
        theme.drawStylizedText(g2d, "Bag Equipment (Orange Dot = Matched Bulk Smelt Filter):",
                BAG_START_X, 324, new Color(195, 220, 255), 1);

        List<Equipment> bagEqs = getBagEquipments();
        for (int i = 0; i < MAX_BAG_SLOTS; i++) {
            int sx = BAG_START_X + (i % BAG_COLS) * SLOT_GAP;
            int sy = BAG_START_Y + (i / BAG_COLS) * SLOT_GAP;
            Rectangle r = new Rectangle(sx, sy, SLOT_SIZE, SLOT_SIZE);
            Equipment eq = (i < bagEqs.size()) ? bagEqs.get(i) : null;
            boolean bulkMatch = eq != null && matchesBulkFilter(eq);
            drawEquipSlot(g2d, theme, r, eq, eq != null && eq == selectedEquip, r.contains(mx, my), bulkMatch);
        }

        // Khung bên phải: Bàn rèn sửa chữa & phân rã tùy biến
        drawSectionBox(g2d, theme, RIGHT_BOX_X, RIGHT_BOX_Y, RIGHT_BOX_W, RIGHT_BOX_H, "CUSTOM ANVIL: REPAIR & SMELT");
        int rx = RIGHT_BOX_X + 25;

        if (selectedEquip != null) {
            // Bệ đặt trang bị (Code_Generated_Image (16).png) ở góc trên bên trái khung phải
            if (theme.forgePedestal != null) {
                g2d.drawImage(theme.forgePedestal, rx, 148, 76, 76, null);
            }
            if (selectedEquip.image != null) {
                g2d.drawImage(selectedEquip.image, rx + 18, 166, 40, 40, null);
            }

            int infoX = rx + 86;
            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 15f));
            theme.drawStylizedText(g2d, selectedEquip.name + " +" + selectedEquip.upgradelevel, infoX, 166,
                    getRarityColor(selectedEquip.rarestatus.rare), 2);

            g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 13f));
            theme.drawStylizedText(g2d, "Item Level: " + selectedEquip.level + "   |   Gear Score: " + selectedEquip.gearScore,
                    infoX, 188, new Color(210, 215, 225), 1);

            // Thanh độ bền trực quan (có viền đen chữ nổi bật dễ đọc)
            int ptsToRestore = getPointsToRepair(selectedEquip, REPAIR_RATIOS[repairRatioIndex]);
            double curRatio = (double) selectedEquip.Durability / Math.max(1, selectedEquip.MaxDurability);
            double afterRatio = (double) Math.min(selectedEquip.MaxDurability, selectedEquip.Durability + ptsToRestore)
                    / Math.max(1, selectedEquip.MaxDurability);

            int barW = 329;
            int barH = 22;
            g2d.setColor(new Color(22, 24, 34, 240));
            g2d.fillRoundRect(infoX, 198, barW, barH, 6, 6);
            if (ptsToRestore > 0) {
                g2d.setColor(new Color(65, 165, 235, 155));
                g2d.fillRoundRect(infoX + 2, 200, Math.max(0, (int) ((barW - 4) * afterRatio)), barH - 4, 4, 4);
            }
            g2d.setColor(curRatio > 0.5 ? new Color(55, 185, 95) : (curRatio > 0.2 ? new Color(215, 140, 35) : new Color(205, 55, 55)));
            g2d.fillRoundRect(infoX + 2, 200, Math.max(0, (int) ((barW - 4) * curRatio)), barH - 4, 4, 4);
            g2d.setColor(new Color(200, 175, 120));
            g2d.drawRoundRect(infoX, 198, barW, barH, 6, 6);

            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 12f));
            String durText = String.format(java.util.Locale.ROOT, "Durability: %d / %d (+%d)",
                    selectedEquip.Durability, selectedEquip.MaxDurability, ptsToRestore);
            int dtw = g2d.getFontMetrics().stringWidth(durText);
            theme.drawStylizedText(g2d, durText, infoX + (barW - dtw) / 2, 214, Color.WHITE, 2);

            int cCost = getRepairCoinCost(selectedEquip, ptsToRestore);
            int sCost = getRepairScrapCost(ptsToRestore);
            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
            theme.drawStylizedText(g2d, String.format(java.util.Locale.ROOT, "Repair Cost (%s): %d Coin  +  %d Iron Scrap",
                    REPAIR_LABELS[repairRatioIndex], cCost, sCost), rx, 246, new Color(255, 220, 110), 1);

            int[] y = getSalvageYield(selectedEquip);
            theme.drawStylizedText(g2d, String.format(java.util.Locale.ROOT, "Smelt Yield: +%d Scrap | +%d Stone | +%d Dust | +%d Core",
                    y[0], y[1], y[2], y[3]), rx, 268, new Color(130, 225, 255), 1);
        } else {
            if (theme.forgePedestal != null) {
                g2d.drawImage(theme.forgePedestal, rx + 40, 156, 92, 92, null);
            }
            if (theme.anvilImg != null) {
                g2d.drawImage(theme.anvilImg, rx + 165, 162, 170, 88, null);
            }
            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
            theme.drawStylizedText(g2d, "Select an equipment on the left to inspect or smelt.",
                    rx + 25, 268, new Color(180, 185, 200), 1);
        }

        // Hàng tùy chỉnh 1: Chọn % Độ bền muốn sửa [25%] [50%] [75%] [MAX]
        g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
        theme.drawStylizedText(g2d, "Repair Amount:", rx, 305, new Color(160, 235, 180), 1);
        for (int i = 0; i < 4; i++) {
            boolean activeStep = (i == repairRatioIndex);
            BufferedImage stepImg = activeStep ? theme.btnGreen : theme.btnDark;
            Color txtCol = activeStep ? new Color(255, 245, 160) : Color.WHITE;
            drawActionButton(g2d, theme, btnRepairSteps[i], REPAIR_LABELS[i], mx, my, stepImg, txtCol, 12f);
        }

        // Hàng tùy chỉnh 2: Chọn bậc Rarity tối đa cho Bulk Smelt
        rarity maxR = rarity.values()[maxBulkRarityIndex];
        int matchCount = 0;
        for (Equipment eq : bagEqs) {
            if (matchesBulkFilter(eq)) matchCount++;
        }
        g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
        theme.drawStylizedText(g2d, "Bulk Smelt Max Tier (" + matchCount + " items):", rx, 343, new Color(255, 195, 135), 1);
        drawActionButton(g2d, theme, btnBulkTierMinus, "-", mx, my, theme.btnRed, Color.WHITE, 14f);

        String tierShort = maxR.name().substring(0, Math.min(5, maxR.name().length()));
        g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
        int tsw = g2d.getFontMetrics().stringWidth(tierShort);
        theme.drawStylizedText(g2d, tierShort, rx + 315 + (60 - tsw) / 2, 343, getRarityColor(maxR), 2);

        drawActionButton(g2d, theme, btnBulkTierPlus, "+", mx, my, theme.btnAmber, Color.WHITE, 14f);

        // Hàng tùy chỉnh 3: Khóa bảo vệ đồ đã cường hóa (+1 trở lên)
        String protTxt = "Protect Enhanced Gear (+1 or higher): " + (protectEnhancedInBulk ? "ON (Safe)" : "OFF");
        BufferedImage protImg = protectEnhancedInBulk ? theme.btnGreen : theme.btnDarkWide;
        drawActionButton(g2d, theme, btnToggleProtectPlus, protTxt, mx, my, protImg,
                protectEnhancedInBulk ? new Color(230, 255, 235) : new Color(210, 215, 225), 13f);

        // 4 Nút hành động chính bằng draw9Slice
        drawActionButton(g2d, theme, btnRepairSingle, "REPAIR (" + REPAIR_LABELS[repairRatioIndex] + ")",
                mx, my, theme.btnGreen, Color.WHITE, 13f);
        drawActionButton(g2d, theme, btnRepairAll, "REPAIR ALL EQUIP",
                mx, my, theme.btnAmber, Color.WHITE, 13f);
        drawActionButton(g2d, theme, btnSalvage, "SMELT SELECTED",
                mx, my, theme.btnRed, Color.WHITE, 13f);
        drawActionButton(g2d, theme, btnBulkSalvage, "BULK SMELT (" + matchCount + ")",
                mx, my, theme.btnRedWide != null ? theme.btnRedWide : theme.btnRed, new Color(255, 235, 150), 13f);

        // Thanh thông báo trạng thái đóng khung 9-slice + Biểu tượng Đe Rèn
        drawStatusBannerAndAnvil(g2d, theme, rx, 520, 415, statusMessage, statusColor);
    }

    // =========================================================================
    // CÁC HÀM VẼ DÙNG CHUNG CHO CẢ 3 PANEL THỢ RÈN (DÙNG ẢNH 9-SLICE & SLOT MỚI)
    // =========================================================================
    static void drawSectionBox(Graphics2D g2d, UITheme theme, int x, int y, int w, int h, String title) {
        if (theme != null && theme.sectionBoxBg != null) {
            theme.draw9Slice(g2d, theme.sectionBoxBg, x, y, w, h, 38);
        } else {
            g2d.setColor(new Color(18, 18, 26, 235));
            g2d.fillRoundRect(x, y, w, h, 10, 10);
            g2d.setColor(new Color(140, 115, 75));
            g2d.drawRoundRect(x, y, w, h, 10, 10);
        }

        // Thanh tiêu đề nổi bên trên khung
        int headerX = x + 22;
        int headerY = y + 14;
        int headerW = w - 44;
        int headerH = 30;
        if (theme != null && theme.btnDarkWide != null) {
            theme.draw9Slice(g2d, theme.btnDarkWide, headerX, headerY, headerW, headerH, 8);
        }
        if (theme != null) {
            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
            FontMetrics fm = g2d.getFontMetrics();
            int tw = fm.stringWidth(title);
            theme.drawStylizedText(g2d, title, headerX + (headerW - tw) / 2,
                    headerY + (headerH - fm.getHeight()) / 2 + fm.getAscent(),
                    new Color(255, 225, 115), 2);
        }
    }

    static void drawEquipSlot(Graphics2D g2d, UITheme theme, Rectangle r, Equipment eq,
                              boolean selected, boolean hovered, boolean bulkMatched) {
        BufferedImage slotFrame = null;
        if (theme != null) {
            if (selected && theme.bsSlotSelected != null) {
                slotFrame = theme.bsSlotSelected;
            } else if (bulkMatched && theme.bsSlotBulkMark != null) {
                slotFrame = theme.bsSlotBulkMark;
            } else if ((hovered || eq != null) && theme.bsSlotGold != null && hovered) {
                slotFrame = theme.bsSlotGold;
            } else if (theme.bsSlotNormal != null) {
                slotFrame = theme.bsSlotNormal;
            }
        }

        if (slotFrame != null) {
            g2d.drawImage(slotFrame, r.x, r.y, r.width, r.height, null);
        } else {
            g2d.setColor(new Color(28, 28, 38, 230));
            g2d.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
        }

        if (eq != null) {
            // Viền mảnh bên trong theo màu phẩm chất Rarity
            Color rc = getRarityColor(eq.rarestatus.rare);
            g2d.setColor(new Color(rc.getRed(), rc.getGreen(), rc.getBlue(), 155));
            g2d.drawRect(r.x + 5, r.y + 5, r.width - 11, r.height - 11);

            if (eq.image != null) {
                g2d.drawImage(eq.image, r.x + 9, r.y + 9, r.width - 18, r.height - 18, null);
            }
            if (eq.upgradelevel > 0 && theme != null) {
                g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 11f));
                theme.drawStylizedText(g2d, "+" + eq.upgradelevel, r.x + 7, r.y + 16, new Color(255, 235, 95), 2);
            }
            // Vạch độ bền nhỏ dưới đáy slot
            double ratio = (double) eq.Durability / Math.max(1, eq.MaxDurability);
            g2d.setColor(new Color(15, 15, 20, 200));
            g2d.fillRect(r.x + 8, r.y + r.height - 8, r.width - 16, 4);
            g2d.setColor(ratio > 0.3 ? new Color(75, 230, 110) : new Color(245, 70, 70));
            g2d.fillRect(r.x + 8, r.y + r.height - 8, (int) ((r.width - 16) * ratio), 4);
        }
    }

    static void drawActionButton(Graphics2D g2d, UITheme theme, Rectangle r, String text,
                                 int mx, int my, BufferedImage btnImg, Color textColor, float fontSize) {
        boolean hover = r.contains(mx, my);
        if (theme != null) {
            theme.draw9SliceButton(g2d, r, text, btnImg, hover, textColor, fontSize, 2);
        }
    }

    static void drawStatusBannerAndAnvil(Graphics2D g2d, UITheme theme, int x, int y, int w,
                                         String message, Color msgColor) {
        if (theme != null && theme.btnDarkWide != null) {
            theme.draw9Slice(g2d, theme.btnDarkWide, x, y, w, 34, 8);
        } else {
            g2d.setColor(new Color(20, 22, 32, 220));
            g2d.fillRoundRect(x, y, w, 34, 6, 6);
        }
        if (theme != null && message != null) {
            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 12f));
            FontMetrics fm = g2d.getFontMetrics();
            int tw = fm.stringWidth(message);
            int tx = x + Math.max(10, (w - tw) / 2);
            theme.drawStylizedText(g2d, message, tx, y + 22, msgColor, 1);

            if (theme.anvilImg != null) {
                g2d.drawImage(theme.anvilImg, x + (w - 92) / 2, y + 40, 92, 47, null);
            }
        }
    }

    static Color getRarityColor(rarity r) {
        if (r == null) return Color.WHITE;
        return switch (r) {
            case COMMON -> new Color(205, 205, 210);
            case UNCOMMON -> new Color(85, 225, 105);
            case RARE -> new Color(80, 170, 255);
            case EPIC -> new Color(195, 95, 255);
            case LEGENDARY -> new Color(255, 185, 45);
            case MYTHIC -> new Color(255, 70, 90);
        };
    }
}