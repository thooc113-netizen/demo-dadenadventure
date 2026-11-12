package GameStates;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;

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
    private final int GRID_START_Y = 210;

    private int selectedGridIndex = -1;
    private int hoverGridIndex = -1;
    private EquipType selectedEquipSlot = null;
    private EquipType hoveringEquipSlot = null;

    private final EnumMap<EquipType, Rectangle> equipRects = new EnumMap<>(EquipType.class);
    private final EnumMap<EquipType, BufferedImage> equipBgs = new EnumMap<>(EquipType.class);

    private final Rectangle equipFilterRect = new Rectangle(85, 132, 210, 36);
    private final Rectangle consumableFilterRect = new Rectangle(331, 132, 210, 36);
    
    // Nút Delete Item đặt cùng hàng với các nút Filter
    private final Rectangle deleteButtonRect = new Rectangle(570, 132, 150, 36);

    public EquipmentPanel(Playertest player, gamepanel gp, UITheme theme) {
        this.player = player;
        this.gp = gp;
        this.theme = theme;
        this.tooltip = new ItemTooltip(gp, theme);
        this.GRID_START_X = gp.width / 2 + 50;

        initEquipSlots();
    }

    private void initEquipSlots() {
        equipRects.put(EquipType.HEAD,     new Rectangle(269, 240, 88, 88));
        equipRects.put(EquipType.WEAPON,   new Rectangle(159, 350, 88, 88));
        equipRects.put(EquipType.CHEST,    new Rectangle(269, 350, 88, 88));
        equipRects.put(EquipType.SHIELD,   new Rectangle(379, 350, 88, 88));
        equipRects.put(EquipType.GAUNTLET, new Rectangle(159, 460, 88, 88));
        equipRects.put(EquipType.BOOTS,    new Rectangle(379, 460, 88, 88));
        equipRects.put(EquipType.RING,     new Rectangle(212, 570, 88, 88));
        equipRects.put(EquipType.ARTIFACT, new Rectangle(326, 570, 88, 88));

        equipBgs.put(EquipType.HEAD,     theme.slotHelmet);
        equipBgs.put(EquipType.WEAPON,   theme.slotWeapon);
        equipBgs.put(EquipType.CHEST,    theme.slotArmor);
        equipBgs.put(EquipType.SHIELD,   theme.slotShield);
        equipBgs.put(EquipType.GAUNTLET, theme.slotGloves);
        equipBgs.put(EquipType.BOOTS,    theme.slotBoots);
        equipBgs.put(EquipType.RING,     theme.slotRing);
        equipBgs.put(EquipType.ARTIFACT, theme.slotArtifact);
    }

    public void update(int mx, int my) {
        hoverGridIndex = -1;
        hoveringEquipSlot = null;

        for (int i = 0; i < player.inventory.maxCapacity; i++) {
            Rectangle slotRect = getGridSlotRect(i);
            if (slotRect.contains(mx, my)) {
                hoverGridIndex = i;
                return;
            }
        }

        for (Map.Entry<EquipType, Rectangle> entry : equipRects.entrySet()) {
            if (entry.getValue().contains(mx, my)) {
                hoveringEquipSlot = entry.getKey();
                return;
            }
        }
    }

    public void handleMouseClick(int mx, int my) {
        if (equipFilterRect.contains(mx, my)) {
            player.inventory.cycleFilter(Item.ItemType.EQUIP);
            gp.playSound(18);
            return;
        }
        if (consumableFilterRect.contains(mx, my)) {
            player.inventory.cycleFilter(Item.ItemType.CONSUMABLE);
            gp.playSound(18);
            return;
        }

        // Xử lý click nút Delete
        if (deleteButtonRect.contains(mx, my)) {
            if (selectedGridIndex >= 0 && selectedGridIndex < player.inventory.items.size()) {
                Item itemToRemove = player.inventory.items.get(selectedGridIndex);
                
                // NGĂN CHẶN XÓA RESOURCE: Chỉ xóa khi item KHÔNG phải là MATERIAL
                if (itemToRemove.type != Item.ItemType.MATERIAL) {
                    player.inventory.removeItem(itemToRemove);
                    selectedGridIndex = -1; // Reset selection sau khi xóa
                    gp.playSound(18); // Phát âm thanh vứt đồ
                }
            }
            return;
        }

        for (int i = 0; i < player.inventory.maxCapacity; i++) {
            if (getGridSlotRect(i).contains(mx, my)) {
                if (i < player.inventory.items.size() && selectedGridIndex == i) {
                    Item item = player.inventory.items.get(i);
                    if (item instanceof Equipment eq) {
                        equipItem(eq);
                    } else if (item instanceof Consumable cons) {
                        cons.consume(player);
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
                Equipment currentEq = getEquippedByType(type);
                if (currentEq != null) {
                    unequipItem(currentEq, type);
                }
                return;
            }
        }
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

        BufferedImage emptySlotImg = (theme.slotBlank != null) ? theme.slotBlank : theme.bsSlotNormal;
        for (int i = 0; i < player.inventory.maxCapacity; i++) {
            Rectangle r = getGridSlotRect(i);
            if (i == selectedGridIndex && i < player.inventory.items.size()) {
                if (emptySlotImg != null) {
                    g2d.drawImage(emptySlotImg, r.x + 4, r.y + 4, r.width - 8, r.height - 8, null);
                }
                Item item = player.inventory.items.get(i);
                theme.drawItemInSlot(g2d, item, r.x + 4, r.y + 4, SLOT_SIZE - 8);
                if (theme.bsSlotSelected != null) {
                    g2d.drawImage(theme.bsSlotSelected, r.x + 2, r.y + 2, r.width - 4, r.height - 4, null);
                    theme.drawItemInSlot(g2d, item, r.x + 4, r.y + 4, SLOT_SIZE - 8);
                }
            } else if (i < player.inventory.items.size()) {
                Item item = player.inventory.items.get(i);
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

        drawFilterButton(g2d, equipFilterRect, "Auto Equip: ",
                player.inventory.autoCollectEquip, player.inventory.minEquipRarity, mx, my);
        drawFilterButton(g2d, consumableFilterRect, "Auto Consumable: ",
                player.inventory.autoCollectConsumable, player.inventory.minConsumableRarity, mx, my);

        // Kiểm tra xem item hiện tại có phải là Resource không để vô hiệu hóa nút Delete
        boolean canDelete = false;
        if (selectedGridIndex >= 0 && selectedGridIndex < player.inventory.items.size()) {
            Item selectedItem = player.inventory.items.get(selectedGridIndex);
            if (selectedItem.type != Item.ItemType.MATERIAL) {
                canDelete = true;
            }
        }
        drawDeleteButton(g2d, deleteButtonRect, "Delete Item", canDelete, mx, my);

        Item hoveredItem = null;
        boolean isEquipped = false;
        if (hoverGridIndex >= 0 && hoverGridIndex < player.inventory.items.size()) {
            hoveredItem = player.inventory.items.get(hoverGridIndex);
        } else if (hoveringEquipSlot != null) {
            hoveredItem = getEquippedByType(hoveringEquipSlot);
            isEquipped = true;
        }

        if (hoveredItem != null) {
            Equipment equippedCompare = (hoveredItem instanceof Equipment eq) ? getEquippedByType(eq.equipType) : null;
            tooltip.draw(g2d, hoveredItem, equippedCompare, isEquipped, mx, my);
        }
    }

    private void drawFilterButton(Graphics2D g2d, Rectangle rect, String label, boolean enabled, rarity minRarity, int mx, int my) {
        boolean hovered = rect.contains(mx, my);
        Color stateColor = enabled ? theme.getRarityColor(minRarity) : new Color(150, 155, 165);
        String statusText = enabled ? (minRarity.name() + "+") : "OFF";

        BufferedImage btnImg = enabled
                ? (theme.btnDarkWide != null ? theme.btnDarkWide : theme.button1)
                : (theme.btnRedWide != null ? theme.btnRedWide : theme.btnDark);

        theme.draw9SliceButton(g2d, rect, label + statusText, btnImg, hovered, stateColor, 13f, 1);
    }

    private void drawDeleteButton(Graphics2D g2d, Rectangle rect, String label, boolean canDelete, int mx, int my) {
        boolean hovered = rect.contains(mx, my);
        Color textColor = canDelete ? Color.WHITE : new Color(150, 155, 165); 
        
        BufferedImage btnImg = canDelete
                ? (theme.btnRedWide != null ? theme.btnRedWide : theme.btnDark)
                : (theme.btnDarkWide != null ? theme.btnDarkWide : theme.button1); 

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
        player.inventory.removeItem(eq);
        Equipment oldEquipped = getEquippedByType(eq.equipType);
        if (oldEquipped != null) {
            player.inventory.addItem(oldEquipped);
        }
        setEquippedByType(eq.equipType, eq);
        player.stats.updateStats(player);
    }

    private void unequipItem(Equipment eq, EquipType type) {
        if (player.inventory.items.size() < player.inventory.maxCapacity) {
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