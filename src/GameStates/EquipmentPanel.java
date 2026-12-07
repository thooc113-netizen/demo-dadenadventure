package GameStates;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import entities.EntityStats;
import entities.Playertest;
import items.Consumable;
import items.Equipment;
import items.Equipment.EquipType;
import items.Item;
import items.Rarity.rarity;
import main.gamepanel;

public class EquipmentPanel {
    private final Playertest player;
    private final gamepanel gp;
    private final UITheme theme;
    private final ItemTooltip tooltip;

    private final int SLOT_SIZE = 64;
    private final int SLOT_GAP = 12;
    private final int COLS = 7;
    private final int GRID_START_X;
    private final int GRID_START_Y = 188;

    private int selectedGridIndex = -1;
    private int hoverGridIndex = -1;
    private EquipType selectedEquipSlot = null;
    private EquipType hoveringEquipSlot = null;
    private int selectedQuickSlot = -1;
    private int hoveringQuickSlot = -1;
    private static final String[] QUICK_SLOT_KEYS = { "Z", "X", "C" };
    private BufferedImage quickSlotFrameImg;
    private final Rectangle[] quickSlotRects = {
        new Rectangle(88, 250, 74, 74),
        new Rectangle(88, 340, 74, 74),
        new Rectangle(88, 430, 74, 74)
    };
    private boolean showStatsModal = false;
    private Item.ItemType activeBagTab = Item.ItemType.EQUIP;
    private int hoverTabIndex = -1;

    private final EnumMap<EquipType, Rectangle> equipRects = new EnumMap<>(EquipType.class);
    private final EnumMap<EquipType, BufferedImage> equipBgs = new EnumMap<>(EquipType.class);

    private final Rectangle equipFilterRect = new Rectangle(85, 126, 159, 38);
    private final Rectangle consumableFilterRect = new Rectangle(253, 126, 159, 38);
    private final Rectangle materialFilterRect = new Rectangle(421, 126, 159, 38);
    private final Rectangle statsSummaryRect = new Rectangle(85, 172, 405, 32);
    private final Rectangle statsBtnRect = new Rectangle(498, 172, 82, 32);

    private final Rectangle[] bagTabRects = {
        new Rectangle(688, 126, 108, 38),
        new Rectangle(802, 126, 114, 38),
        new Rectangle(922, 126, 108, 38)
    };
    private final Rectangle deleteButtonRect = new Rectangle(1038, 126, 170, 38);
    private final Rectangle statsModalRect = new Rectangle(676, 176, 532, 466);
    private final Rectangle statsCloseRect = new Rectangle(1168, 188, 28, 28);

    public EquipmentPanel(Playertest player, gamepanel gp, UITheme theme) {
        this.player = player;
        this.gp = gp;
        this.theme = theme;
        this.tooltip = new ItemTooltip(gp, theme);
        this.GRID_START_X = gp.width / 2 + 48;

        initEquipSlots();
        try (java.io.InputStream is = getClass().getResourceAsStream("/ui/quick_potion_slot.png")) {
            if (is != null) quickSlotFrameImg = javax.imageio.ImageIO.read(is);
        } catch (Exception ignored) {
        }
    }

    private void initEquipSlots() {
        equipRects.put(EquipType.HEAD,     new Rectangle(286, 218, 88, 88));
        equipRects.put(EquipType.WEAPON,   new Rectangle(176, 328, 88, 88));
        equipRects.put(EquipType.CHEST,    new Rectangle(286, 328, 88, 88));
        equipRects.put(EquipType.SHIELD,   new Rectangle(396, 328, 88, 88));
        equipRects.put(EquipType.GAUNTLET, new Rectangle(176, 438, 88, 88));
        equipRects.put(EquipType.BOOTS,    new Rectangle(396, 438, 88, 88));
        equipRects.put(EquipType.RING,     new Rectangle(229, 548, 88, 88));
        equipRects.put(EquipType.ARTIFACT, new Rectangle(343, 548, 88, 88));

        equipBgs.put(EquipType.HEAD,     theme.slotHelmet);
        equipBgs.put(EquipType.WEAPON,   theme.slotWeapon);
        equipBgs.put(EquipType.CHEST,    theme.slotArmor);
        equipBgs.put(EquipType.SHIELD,   theme.slotShield);
        equipBgs.put(EquipType.GAUNTLET, theme.slotGloves);
        equipBgs.put(EquipType.BOOTS,    theme.slotBoots);
        equipBgs.put(EquipType.RING,     theme.slotRing);
        equipBgs.put(EquipType.ARTIFACT, theme.slotArtifact);
    }

    private static final Item.ItemType[] BAG_TAB_TYPES = {
        Item.ItemType.EQUIP,
        Item.ItemType.CONSUMABLE,
        Item.ItemType.MATERIAL
    };

    private static final String[] BAG_TAB_LABELS = {
        "EQUIP",
        "POTIONS",
        "MATS"
    };

    private List<Item> getFilteredBagItems() {
        List<Item> list = new ArrayList<>();
        if (player == null || player.inventory == null || player.inventory.items == null) return list;
        for (Item it : player.inventory.items) {
            if (it != null && it.type == activeBagTab) {
                list.add(it);
            }
        }
        return list;
    }

    private int getTabItemCount(Item.ItemType type) {
        if (player == null || player.inventory == null || player.inventory.items == null) return 0;
        int c = 0;
        for (Item it : player.inventory.items) {
            if (it != null && it.type == type) c++;
        }
        return c;
    }

    public void update(int mx, int my) {
        hoverGridIndex = -1;
        hoveringEquipSlot = null;
        hoveringQuickSlot = -1;
        hoverTabIndex = -1;

        if (!showStatsModal) {
            for (int t = 0; t < bagTabRects.length; t++) {
                if (bagTabRects[t].contains(mx, my)) {
                    hoverTabIndex = t;
                    return;
                }
            }
            for (int i = 0; i < player.inventory.maxCapacity; i++) {
                Rectangle slotRect = getGridSlotRect(i);
                if (slotRect.contains(mx, my)) {
                    hoverGridIndex = i;
                    return;
                }
            }
        }

        for (Map.Entry<EquipType, Rectangle> entry : equipRects.entrySet()) {
            if (entry.getValue().contains(mx, my)) {
                hoveringEquipSlot = entry.getKey();
                return;
            }
        }
        for (int q = 0; q < quickSlotRects.length; q++) {
            if (quickSlotRects[q].contains(mx, my)) {
                hoveringQuickSlot = q;
                return;
            }
        }
    }

    public void handleMouseClick(int mx, int my) {
        if (statsBtnRect.contains(mx, my)) {
            showStatsModal = !showStatsModal;
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }

        if (showStatsModal) {
            if (statsCloseRect.contains(mx, my) || !statsModalRect.contains(mx, my)) {
                showStatsModal = false;
                gp.playSound(entities.SoundURL.UI_CLICK);
            }
            return;
        }

        if (equipFilterRect.contains(mx, my)) {
            player.inventory.cycleFilter(Item.ItemType.EQUIP);
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }
        if (consumableFilterRect.contains(mx, my)) {
            player.inventory.cycleFilter(Item.ItemType.CONSUMABLE);
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }
        if (materialFilterRect.contains(mx, my)) {
            player.inventory.cycleFilter(Item.ItemType.MATERIAL);
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }

        for (int t = 0; t < bagTabRects.length; t++) {
            if (bagTabRects[t].contains(mx, my)) {
                if (activeBagTab != BAG_TAB_TYPES[t]) {
                    activeBagTab = BAG_TAB_TYPES[t];
                    selectedGridIndex = -1;
                    hoverGridIndex = -1;
                }
                gp.playSound(entities.SoundURL.UI_CLICK);
                return;
            }
        }

        List<Item> filteredItems = getFilteredBagItems();

        if (deleteButtonRect.contains(mx, my)) {
            if (selectedGridIndex >= 0 && selectedGridIndex < filteredItems.size()) {
                Item itemToRemove = filteredItems.get(selectedGridIndex);

                if (itemToRemove.type != Item.ItemType.MATERIAL) {
                    player.inventory.removeItem(itemToRemove);
                    selectedGridIndex = -1;
                    gp.playSound(entities.SoundURL.UI_CLICK);
                }
            }
            return;
        }

        for (int i = 0; i < player.inventory.maxCapacity; i++) {
            if (getGridSlotRect(i).contains(mx, my)) {
                if (i < filteredItems.size() && selectedGridIndex == i) {
                    Item item = filteredItems.get(i);
                    if (item instanceof Equipment eq) {
                        equipItem(eq);
                    } else if (item instanceof Consumable cons) {
                        if (cons.consumabletype == Consumable.Consumabletype.SKILLBOOK) {
                            cons.consume(player);
                        } else {
                            equipQuickConsumable(cons);
                        }
                    }
                    selectedGridIndex = -1;
                } else {
                    selectedGridIndex = i;
                    selectedEquipSlot = null;
                }
                return;
            }
        }
        selectedGridIndex = -1;

        for (Map.Entry<EquipType, Rectangle> entry : equipRects.entrySet()) {
            if (entry.getValue().contains(mx, my)) {
                EquipType type = entry.getKey();
                selectedEquipSlot = type;
                selectedQuickSlot = -1;
                Equipment currentEq = getEquippedByType(type);
                if (currentEq != null) {
                    unequipItem(currentEq, type);
                }
                return;
            }
        }

        for (int q = 0; q < quickSlotRects.length; q++) {
            if (quickSlotRects[q].contains(mx, my)) {
                Consumable cur = (player.inventory.quickConsumables != null) ? player.inventory.quickConsumables[q] : null;
                if (cur != null) {
                    unequipQuickConsumable(q);
                    selectedQuickSlot = -1;
                } else {
                    selectedQuickSlot = (selectedQuickSlot == q) ? -1 : q;
                }
                selectedEquipSlot = null;
                return;
            }
        }
    }

    public int getTotalGearScore() {
        int total = 0;
        for (EquipType type : EquipType.values()) {
            Equipment eq = getEquippedByType(type);
            if (eq != null) {
                total += eq.gearScore;
            }
        }
        return total;
    }

    public void draw(Graphics2D g2d, int mx, int my) {
        for (EquipType type : EquipType.values()) {
            Rectangle rect = equipRects.get(type);
            BufferedImage bg = equipBgs.get(type);
            Equipment eq = getEquippedByType(type);

            if (bg != null) {
                g2d.drawImage(bg, rect.x, rect.y, rect.width, rect.height, null);
            } else if (theme.bsSlotNormal != null) {
                g2d.drawImage(theme.bsSlotNormal, rect.x, rect.y, rect.width, rect.height, null);
            }

            if (eq != null) {
                if (eq.image != null) {
                    g2d.drawImage(eq.image, rect.x + 10, rect.y + 10, rect.width - 20, rect.height - 20, null);
                }
                theme.drawDurabilityVignette(g2d, rect.x, rect.y, rect.width, rect.height, eq);
            }
            if (selectedEquipSlot == type || hoveringEquipSlot == type) {
                if (theme.bsSlotGold != null && eq != null) {
                    g2d.drawImage(theme.bsSlotGold, rect.x, rect.y, rect.width, rect.height, null);
                    if (eq.image != null) {
                        g2d.drawImage(eq.image, rect.x + 10, rect.y + 10, rect.width - 20, rect.height - 20, null);
                    }
                    theme.drawDurabilityVignette(g2d, rect.x, rect.y, rect.width, rect.height, eq);
                } else {
                    g2d.setColor(new Color(255, 215, 70));
                    g2d.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 8, 8);
                }
            }
        }

        drawQuickConsumableSlots(g2d);

        for (int t = 0; t < bagTabRects.length; t++) {
            Rectangle tr = bagTabRects[t];
            boolean isAct = (activeBagTab == BAG_TAB_TYPES[t]);
            boolean isHov = (hoverTabIndex == t);
            BufferedImage tImg = isAct
            ? (theme.btnAmber != null ? theme.btnAmber : theme.btnGreen)
            : (theme.btnDarkWide != null ? theme.btnDarkWide : theme.button1);
            String label = BAG_TAB_LABELS[t] + " (" + getTabItemCount(BAG_TAB_TYPES[t]) + ")";
            theme.draw9SliceButton(g2d, tr, label, tImg, isHov,
            isAct ? new Color(255, 245, 175) : new Color(205, 210, 225), 12f, 1);
        }

        List<Item> filteredItems = getFilteredBagItems();
        BufferedImage emptySlotImg = (theme.slotBlank != null) ? theme.slotBlank : theme.bsSlotNormal;
        for (int i = 0; i < player.inventory.maxCapacity; i++) {
            Rectangle r = getGridSlotRect(i);
            if (i == selectedGridIndex && i < filteredItems.size()) {
                if (emptySlotImg != null) {
                    g2d.drawImage(emptySlotImg, r.x + 4, r.y + 4, r.width - 8, r.height - 8, null);
                }
                Item item = filteredItems.get(i);
                theme.drawItemInSlot(g2d, item, r.x + 4, r.y + 4, SLOT_SIZE - 8);
                if (theme.bsSlotSelected != null) {
                    g2d.drawImage(theme.bsSlotSelected, r.x + 2, r.y + 2, r.width - 4, r.height - 4, null);
                    theme.drawItemInSlot(g2d, item, r.x + 4, r.y + 4, SLOT_SIZE - 8);
                }
            } else if (i < filteredItems.size()) {
                Item item = filteredItems.get(i);
                if (emptySlotImg != null) {
                    g2d.drawImage(emptySlotImg, r.x, r.y, r.width, r.height, null);
                }
                if (item != null) {
                    theme.drawItemInSlot(g2d, item, r.x, r.y, SLOT_SIZE);
                }
            } else {
                if (emptySlotImg != null) {
                    g2d.drawImage(emptySlotImg, r.x, r.y, r.width, r.height, null);
                }
            }
        }

        drawFilterButton(g2d, equipFilterRect, "Equip: ",
        player.inventory.autoCollectEquip, player.inventory.minEquipRarity, mx, my);
        drawFilterButton(g2d, consumableFilterRect, "Potion: ",
        player.inventory.autoCollectConsumable, player.inventory.minConsumableRarity, mx, my);
        drawFilterButton(g2d, materialFilterRect, "Mat/Gem: ",
        player.inventory.autoCollectMaterial, player.inventory.minMaterialRarity, mx, my);

        drawGearScoreAndHpBar(g2d, mx, my);

        boolean canDelete = false;
        if (selectedGridIndex >= 0 && selectedGridIndex < filteredItems.size()) {
            Item selectedItem = filteredItems.get(selectedGridIndex);
            if (selectedItem.type != Item.ItemType.MATERIAL) {
                canDelete = true;
            }
        }
        drawDeleteButton(g2d, deleteButtonRect, "Delete Item", canDelete, mx, my);

        if (showStatsModal) {
            drawDetailedStatsModal(g2d, mx, my);
        }

        Item hoveredItem = null;
        boolean isEquipped = false;
        if (!showStatsModal && hoverGridIndex >= 0 && hoverGridIndex < filteredItems.size()) {
            hoveredItem = filteredItems.get(hoverGridIndex);
        } else if (hoveringEquipSlot != null) {
            hoveredItem = getEquippedByType(hoveringEquipSlot);
            isEquipped = true;
        } else if (hoveringQuickSlot >= 0 && player.inventory.quickConsumables != null
        && hoveringQuickSlot < player.inventory.quickConsumables.length) {
            hoveredItem = player.inventory.quickConsumables[hoveringQuickSlot];
            isEquipped = true;
        }

        if (hoveredItem != null) {
            Equipment equippedCompare = (hoveredItem instanceof Equipment eq) ? getEquippedByType(eq.equipType) : null;
            tooltip.draw(g2d, hoveredItem, equippedCompare, isEquipped, mx, my);
        }
    }

    private void drawGearScoreAndHpBar(Graphics2D g2d, int mx, int my) {
        if (theme.button1 != null) {
            theme.draw9Slice(g2d, theme.button1, statsSummaryRect.x, statsSummaryRect.y,
            statsSummaryRect.width, statsSummaryRect.height, 8);
        } else {
            g2d.setColor(new Color(18, 20, 30, 230));
            g2d.fillRoundRect(statsSummaryRect.x, statsSummaryRect.y, statsSummaryRect.width, statsSummaryRect.height, 6, 6);
        }

        g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
        String gsTxt = "GS: " + getTotalGearScore();
        String hpTxt = "HP: " + player.stats.hp + "/" + player.stats.basemaxhp;
        String atkTxt = "ATK: " + player.stats.basedamage;

        theme.drawStylizedText(g2d, gsTxt, statsSummaryRect.x + 14, statsSummaryRect.y + 21, new Color(255, 215, 70), 1);
        theme.drawStylizedText(g2d, hpTxt, statsSummaryRect.x + 135, statsSummaryRect.y + 21, new Color(115, 240, 135), 1);
        theme.drawStylizedText(g2d, atkTxt, statsSummaryRect.x + 295, statsSummaryRect.y + 21, new Color(255, 145, 120), 1);

        boolean hoverBtn = statsBtnRect.contains(mx, my);
        BufferedImage btnImg = showStatsModal
        ? (theme.btnAmber != null ? theme.btnAmber : theme.btnRedWide)
        : (theme.btnDark != null ? theme.btnDark : theme.button1);
        theme.draw9SliceButton(g2d, statsBtnRect, "STATS", btnImg, hoverBtn,
        showStatsModal ? new Color(255, 245, 160) : Color.WHITE, 12f, 1);
    }

    private void drawDetailedStatsModal(Graphics2D g2d, int mx, int my) {
        EntityStats s = player.stats;
        BufferedImage modalBg = (theme.sectionBoxBg != null) ? theme.sectionBoxBg : theme.tooltipBg;
        if (modalBg != null) {
            theme.draw9Slice(g2d, modalBg, statsModalRect.x, statsModalRect.y, statsModalRect.width, statsModalRect.height, 28);
        } else {
            g2d.setColor(new Color(14, 16, 26, 245));
            g2d.fillRoundRect(statsModalRect.x, statsModalRect.y, statsModalRect.width, statsModalRect.height, 10, 10);
        }

        int x = statsModalRect.x + 24;
        int y = statsModalRect.y + 34;

        g2d.setFont(theme.fontTitle.deriveFont(Font.BOLD, 20f));
        theme.drawStylizedText(g2d, "CHARACTER STATS (BASE -> FINAL)", x, y, new Color(255, 220, 110), 4);

        theme.draw9SliceButton(g2d, statsCloseRect, "X", theme.btnRed, statsCloseRect.contains(mx, my), Color.WHITE, 12f, 1);

        if (theme.divider != null) {
            g2d.drawImage(theme.divider, x, y + 10, statsModalRect.width - 48, 3, null);
        }

        int col1 = x;
        int col2 = statsModalRect.x + 275;
        int rowY = y + 36;
        int step = 22;

        g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
        theme.drawStylizedText(g2d, "[CORE ATTRIBUTES]", col1, rowY, new Color(255, 205, 100), 1);
        theme.drawStylizedText(g2d, "[OFFENSE]", col2, rowY, new Color(255, 135, 125), 1);

        g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 13f));
        rowY += step;
        drawStatRow(g2d, col1, rowY, "ATK", s.rawBaseDamage + " -> " + s.basedamage, Color.WHITE);
        drawStatRow(g2d, col2, rowY, "Haste", String.format("%.0f%%", s.haste * 100), Color.WHITE);

        rowY += step;
        drawStatRow(g2d, col1, rowY, "DEF", s.rawBaseDefense + " -> " + s.defense, Color.WHITE);
        drawStatRow(g2d, col2, rowY, "Crit Rate", String.format("%.1f%%", s.critRate * 100), Color.WHITE);

        rowY += step;
        drawStatRow(g2d, col1, rowY, "Max HP", s.rawBaseMaxHp + " -> " + s.basemaxhp, Color.WHITE);
        drawStatRow(g2d, col2, rowY, "Crit DMG", String.format("%.0f%%", s.critSeverity * 100), Color.WHITE);

        rowY += step;
        drawStatRow(g2d, col1, rowY, "Shield", s.rawMaxEnergyShield + " -> " + s.maxenergyshield, Color.WHITE);
        drawStatRow(g2d, col2, rowY, "Armor Pen", String.format("+%d / %.1f%%", s.armorPen, s.armorPenPercent * 100), Color.WHITE);

        rowY += step;
        drawStatRow(g2d, col1, rowY, "Stamina", s.rawBaseStamina + " -> " + s.basestamina, Color.WHITE);
        drawStatRow(g2d, col2, rowY, "Cooldown", String.format("%.1f%%", s.skillRecovery * 100), Color.WHITE);

        rowY += step;
        drawStatRow(g2d, col1, rowY, "Soul", (int) s.rawMaxSoulEnergy + " -> " + (int) s.maxsoulEnergy, Color.WHITE);
        drawStatRow(g2d, col2, rowY, "CC Power", String.format("%.1f%%", s.controlPower * 100), Color.WHITE);

        rowY += step + 12;
        g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
        theme.drawStylizedText(g2d, "[DEFENSE]", col1, rowY, new Color(125, 225, 255), 1);
        theme.drawStylizedText(g2d, "[UTILITY & SUMMARY]", col2, rowY, new Color(145, 240, 165), 1);

        g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 13f));
        rowY += step;
        drawStatRow(g2d, col1, rowY, "HP Regen", String.format("%.1f/s", s.hpRegen), Color.WHITE);
        drawStatRow(g2d, col2, rowY, "Mobility", String.format("%.0f%%", s.mobility * 100), Color.WHITE);

        rowY += step;
        drawStatRow(g2d, col1, rowY, "Block Rate", String.format("%.1f%%", s.blockRate * 100), Color.WHITE);
        drawStatRow(g2d, col2, rowY, "EXP Gain", String.format("%.0f%%", s.expGain * 100), Color.WHITE);

        rowY += step;
        drawStatRow(g2d, col1, rowY, "Block Power", String.format("%.0f%%", s.blockSeverity * 100), Color.WHITE);
        drawStatRow(g2d, col2, rowY, "Gear Score", String.valueOf(getTotalGearScore()), new Color(255, 215, 70));

        rowY += step;
        drawStatRow(g2d, col1, rowY, "CC Resist", String.format("%.1f%%", s.controlResist * 100), Color.WHITE);
        drawStatRow(g2d, col2, rowY, "Level", String.valueOf(s.level), new Color(185, 235, 255));
    }

    private void drawStatRow(Graphics2D g2d, int x, int y, String label, String val, Color valColor) {
        theme.drawStylizedText(g2d, label + ":", x, y, new Color(195, 200, 215), 1);
        theme.drawStylizedText(g2d, val, x + 98, y, valColor, 1);
    }

    private void drawFilterButton(Graphics2D g2d, Rectangle rect, String label, boolean enabled, rarity minRarity, int mx, int my) {
        boolean hovered = rect.contains(mx, my);
        Color stateColor = enabled ? theme.getRarityColor(minRarity) : new Color(150, 155, 165);
        String statusText = enabled ? (minRarity.name() + "+") : "OFF";

        BufferedImage btnImg = enabled
        ? (theme.button1 != null ? theme.button1 : theme.btnDarkWide)
        : (theme.btnRedWide != null ? theme.btnRedWide : theme.btnDark);

        theme.draw9SliceButton(g2d, rect, label + statusText, btnImg, hovered, stateColor, 11.5f, 1);
    }

    private void drawDeleteButton(Graphics2D g2d, Rectangle rect, String label, boolean canDelete, int mx, int my) {
        boolean hovered = rect.contains(mx, my);
        Color textColor = canDelete ? Color.WHITE : new Color(150, 155, 165);

        BufferedImage btnImg = canDelete
        ? (theme.btnRedWide != null ? theme.btnRedWide : theme.btnDark)
        : (theme.button1 != null ? theme.button1 : theme.btnDarkWide);

        theme.draw9SliceButton(g2d, rect, label, btnImg, (hovered && canDelete), textColor, 13f, 1);
    }

    private Rectangle getGridSlotRect(int index) {
        int col = index % COLS;
        int row = index / COLS;
        int x = GRID_START_X + col * (SLOT_SIZE + SLOT_GAP);
        int y = GRID_START_Y + row * (SLOT_SIZE + SLOT_GAP);
        return new Rectangle(x, y, SLOT_SIZE, SLOT_SIZE);
    }

    private void equipItem(Equipment eq) {
        gp.playSound(entities.SoundURL.EQUIP_GEAR);
        player.inventory.removeItem(eq);
        Equipment oldEquipped = getEquippedByType(eq.equipType);
        if (oldEquipped != null) {
            player.inventory.addItem(oldEquipped);
        }
        setEquippedByType(eq.equipType, eq);
        player.stats.updateStats(player);
    }

    private void drawQuickConsumableSlots(Graphics2D g2d) {
        g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 12f));
        theme.drawStylizedText(g2d, "QUICK", 102, 240, new Color(235, 200, 125), 1);

        BufferedImage slotBg = (quickSlotFrameImg != null)
        ? quickSlotFrameImg
        : ((theme.slotBlank != null) ? theme.slotBlank : theme.bsSlotNormal);
        for (int q = 0; q < quickSlotRects.length; q++) {
            Rectangle r = quickSlotRects[q];
            Consumable c = (player.inventory.quickConsumables != null && q < player.inventory.quickConsumables.length)
            ? player.inventory.quickConsumables[q] : null;

            if (slotBg != null) {
                g2d.drawImage(slotBg, r.x, r.y, r.width, r.height, null);
            } else {
                g2d.setColor(new Color(16, 20, 32, 230));
                g2d.fillRoundRect(r.x, r.y, r.width, r.height, 8, 8);
            }

            if (c != null) {
                theme.drawItemInSlot(g2d, c, r.x + 5, r.y + 5, r.width - 10);
            }

            if (selectedQuickSlot == q || hoveringQuickSlot == q) {
                g2d.setColor(new Color(248, 215, 130));
                g2d.drawRoundRect(r.x + 1, r.y + 1, r.width - 2, r.height - 2, 8, 8);
            }

            g2d.setColor(new Color(10, 13, 22, 225));
            g2d.fillRoundRect(r.x + 5, r.y + 5, 19, 17, 4, 4);
            g2d.setColor(c != null ? new Color(232, 198, 122) : new Color(95, 110, 135));
            g2d.drawRoundRect(r.x + 5, r.y + 5, 19, 17, 4, 4);
            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 11f));
            theme.drawStylizedText(g2d, QUICK_SLOT_KEYS[q], r.x + 10, r.y + 17,
            c != null ? new Color(255, 232, 155) : new Color(155, 165, 180), 1);
        }
    }

    private void equipQuickConsumable(Consumable cons) {
        if (cons == null || player.inventory == null || player.inventory.quickConsumables == null) return;
        gp.playSound(entities.SoundURL.EQUIP_GEAR);
        Consumable[] slots = player.inventory.quickConsumables;

        for (int q = 0; q < slots.length; q++) {
            if (slots[q] != null && slots[q].id == cons.id && slots[q].count < 99) {
                int space = 99 - slots[q].count;
                int move = Math.min(space, cons.count);
                slots[q].count += move;
                cons.count -= move;
                if (cons.count <= 0) {
                    player.inventory.removeItem(cons);
                }
                return;
            }
        }

        int target = -1;
        if (selectedQuickSlot >= 0 && selectedQuickSlot < slots.length) {
            target = selectedQuickSlot;
        } else {
            for (int q = 0; q < slots.length; q++) {
                if (slots[q] == null) {
                    target = q;
                    break;
                }
            }
            if (target == -1) target = 0;
        }

        player.inventory.removeItem(cons);
        Consumable old = slots[target];
        slots[target] = cons;
        if (old != null) {
            player.inventory.addItem(old);
        }
        selectedQuickSlot = -1;
    }

    private void unequipQuickConsumable(int slotIdx) {
        if (player.inventory == null || player.inventory.quickConsumables == null) return;
        if (slotIdx < 0 || slotIdx >= player.inventory.quickConsumables.length) return;
        Consumable cur = player.inventory.quickConsumables[slotIdx];
        if (cur == null) return;
        if (player.inventory.hasSpaceFor(cur)) {
            gp.playSound(entities.SoundURL.EQUIP_GEAR);
            player.inventory.quickConsumables[slotIdx] = null;
            player.inventory.addItem(cur);
        } else {
            gp.playSound(entities.SoundURL.UI_ERROR);
        }
    }

    private void unequipItem(Equipment eq, EquipType type) {
        gp.playSound(entities.SoundURL.EQUIP_GEAR);
        if (player.inventory.hasSpaceFor(eq)) {
            player.inventory.addItem(eq);
            setEquippedByType(type, null);
            player.stats.updateStats(player);
        }
    }

    public Equipment getEquippedByType(EquipType type) {
        if (type == null) return null;
        return switch (type) {
            case WEAPON   -> player.inventory.currentWeapon;
            case CHEST    -> player.inventory.currentArmor;
            case HEAD     -> player.inventory.currentHelmet;
            case SHIELD   -> player.inventory.currentShield;
            case GAUNTLET -> player.inventory.currentGloves;
            case BOOTS    -> player.inventory.currentBoots;
            case RING     -> player.inventory.currentRing;
            case ARTIFACT -> player.inventory.currentArtifact;
        };
    }

    private void setEquippedByType(EquipType type, Equipment eq) {
        switch (type) {
            case WEAPON   -> player.inventory.currentWeapon = eq;
            case CHEST    -> player.inventory.currentArmor = eq;
            case HEAD     -> player.inventory.currentHelmet = eq;
            case SHIELD   -> player.inventory.currentShield = eq;
            case GAUNTLET -> player.inventory.currentGloves = eq;
            case BOOTS    -> player.inventory.currentBoots = eq;
            case RING     -> player.inventory.currentRing = eq;
            case ARTIFACT -> player.inventory.currentArtifact = eq;
        }
    }
}
