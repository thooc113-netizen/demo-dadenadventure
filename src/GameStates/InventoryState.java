package GameStates;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.awt.event.KeyEvent;
import javax.imageio.ImageIO;

import entities.DamageCal;
import entities.Playertest;
import entities.StatModifier;
import items.Consumable;
import items.Equipment;
import items.Item;
import items.Rarity.rarity;
import main.gamepanel;

public class InventoryState extends GameState {

    private Playertest player;

    private BufferedImage panelBg;

    private BufferedImage slotWeaponBg, slotArmorBg, slotBootsBg, slotHelmetBg;
    private BufferedImage slotShieldBg, slotRingBg, slotGlovesBg, slotArtifactBg;
    private BufferedImage slotBlankBg, slotCommon, slotUncommon, slotRare, slotEpic, slotLegendary, slotMythical;

    private int panelX = 0;
    private int panelY = 0;

    private int PANEL_WIDTH;
    private int PANEL_HEIGHT;

    private int mx, my;

    private final int SLOT_SIZE = 64;
    private final int SLOT_GAP = 12;

    private int GRID_START_X;
    private int GRID_START_Y;
    private final int COLS = 7 ;

    // Trạng thái tương tác chuột
    private int selectedGridIndex = -1;
    private int hoverGridIndex = -1;
    private Equipment.EquipType selectedEquipSlot = null;
    private Equipment.EquipType HoveringEquipSlot = null;
    boolean antidoubleclick = false;
    private Font gameFont1;
    private Font gameFont2;
    private Font gameFont3;
    private BufferedImage tooltipBgImage; //
    private BufferedImage namePanelImage; //
    private BufferedImage dividerImage; //

    public InventoryState(StateManager sm, gamepanel gp, Playertest player) {
        super(sm, gp);
        this.player = player;
        if (gameFont1 == null || gameFont2 == null || gameFont3 == null) {
            try {
                InputStream is1 = getClass().getResourceAsStream("/font/SVN-Determination-Sans.otf");
                Font baseFont1 = Font.createFont(Font.TRUETYPE_FONT, is1);
                gameFont1 = baseFont1.deriveFont(Font.PLAIN, 14f);

                // InputStream is2 = getClass().getResourceAsStream("/font/FontThuHai.ttf");
                // Font baseFont2 = Font.createFont(Font.TRUETYPE_FONT, is2);
                // gameFont2 = baseFont2.deriveFont(Font.PLAIN, 16f);

                InputStream is3 = getClass().getResourceAsStream("/font/AncientModernTales-a7Po.ttf");
                Font baseFont3 = Font.createFont(Font.TRUETYPE_FONT, is3);
                gameFont3 = baseFont3.deriveFont(Font.PLAIN, 22f);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }

        this.PANEL_WIDTH = gp.width;
        this.PANEL_HEIGHT = gp.height;

        GRID_START_X = gp.width / 2 + 50;
        GRID_START_Y = 150 + 60;

        loadUI();
    }

    private void loadUI() {
        try {
            panelBg = ImageIO.read(getClass().getResourceAsStream("/Inventory/Inventory_mold.png"));
            slotHelmetBg = ImageIO.read(getClass().getResourceAsStream("/Inventory/Inventory_Slot_4.png"));
            slotWeaponBg = ImageIO.read(getClass().getResourceAsStream("/Inventory/Inventory_Slot_2.png"));
            slotArmorBg = ImageIO.read(getClass().getResourceAsStream("/Inventory/Inventory_Slot_5.png"));
            slotShieldBg = ImageIO.read(getClass().getResourceAsStream("/Inventory/Inventory_Slot_3.png"));
            slotBootsBg = ImageIO.read(getClass().getResourceAsStream("/Inventory/Inventory_Slot_8.png"));
            slotRingBg = ImageIO.read(getClass().getResourceAsStream("/Inventory/Inventory_Slot_9.png"));
            slotGlovesBg = ImageIO.read(getClass().getResourceAsStream("/Inventory/Inventory_Slot_7.png"));
            slotArtifactBg = ImageIO.read(getClass().getResourceAsStream("/Inventory/Inventory_Slot_10.png"));
            slotBlankBg = ImageIO.read(getClass().getResourceAsStream("/Inventory/EmptySlot.png"));
            slotCommon = ImageIO.read(getClass().getResourceAsStream("/Inventory/CommonSlot.png"));
            slotUncommon = ImageIO.read(getClass().getResourceAsStream("/Inventory/UncommonSlot.png"));
            slotRare = ImageIO.read(getClass().getResourceAsStream("/Inventory/RareSlot.png"));
            slotEpic = ImageIO.read(getClass().getResourceAsStream("/Inventory/EpicSlot.png"));
            slotLegendary = ImageIO.read(getClass().getResourceAsStream("/Inventory/LegendarySlot.png"));
            slotMythical = ImageIO.read(getClass().getResourceAsStream("/Inventory/MythicalSlot.png"));
            tooltipBgImage = ImageIO.read(getClass().getResourceAsStream("/RPG Tooltip/TooltipBackground.png")); // [cite:
                                                                                                                 // 11]
            namePanelImage = ImageIO.read(getClass().getResourceAsStream("/RPG Tooltip/NamePanel.png")); // [cite: 10]
            dividerImage = ImageIO.read(getClass().getResourceAsStream("/RPG Tooltip/Divider.png"));

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void update() {

        if (gp.keyHandler.inventory == true) {
            gp.keyHandler.inventory = false;
            smg.changeState(smg.playstate);
        }
        mx = gp.mouseHandler.mouseX;
        my = gp.mouseHandler.mouseY;
        handleMouseHover();
        if (gp.mouseHandler.mouseClicked && gp.mouseHandler.mouseClicked != antidoubleclick) {
            handleMouseClick(mx, my);
        }
        antidoubleclick = gp.mouseHandler.mouseClicked;

    }

    private void handleMouseHover() {
        for (int i = 0; i < player.inventory.maxCapacity; i++) {
            int col = i % COLS;
            int row = i / COLS;
            int x = GRID_START_X + col * (SLOT_SIZE + SLOT_GAP);
            int y = GRID_START_Y + row * (SLOT_SIZE + SLOT_GAP);

            if (mx >= x && mx <= x + SLOT_SIZE && my >= y && my <= y + SLOT_SIZE) {
                hoverGridIndex = i;
                break;
            } else
                hoverGridIndex = -1;
            if (checkEquipSlotHover(mx, my, getWeaponRect(), player.inventory.currentWeapon,
                    Equipment.EquipType.WEAPON))
                return;
            if (checkEquipSlotHover(mx, my, getArmorRect(), player.inventory.currentArmor, Equipment.EquipType.CHEST))
                return;
            if (checkEquipSlotHover(mx, my, getHelmetRect(), player.inventory.currentHelmet, Equipment.EquipType.HEAD))
                return;
            if (checkEquipSlotHover(mx, my, getShieldRect(), player.inventory.currentShield,
                    Equipment.EquipType.SHIELD))
                return;
            if (checkEquipSlotHover(mx, my, getGlovesRect(), player.inventory.currentGloves,
                    Equipment.EquipType.GAUNTLET))
                return;
            if (checkEquipSlotHover(mx, my, getBootsRect(), player.inventory.currentBoots, Equipment.EquipType.BOOTS))
                return;
            if (checkEquipSlotHover(mx, my, getRingRect(), player.inventory.currentRing, Equipment.EquipType.RING))
                return;
            if (checkEquipSlotHover(mx, my, getArtifactRect(), player.inventory.currentArtifact,
                    Equipment.EquipType.ARTIFACT))
                return;
        }

    }

    private boolean checkEquipSlotHover(int mx, int my, Rectangle rect, Equipment eq, Equipment.EquipType type) {
        if (rect.contains(mx, my)) {
            HoveringEquipSlot = type;
            return true;
        }
        return false;
    }

    private void handleMouseClick(int mx, int my) {
        for (int i = 0; i < player.inventory.maxCapacity; i++) {
            int col = i % COLS;
            int row = i / COLS;
            int x = GRID_START_X + col * (SLOT_SIZE + SLOT_GAP);
            int y = GRID_START_Y + row * (SLOT_SIZE + SLOT_GAP);

            if (mx >= x && mx <= x + SLOT_SIZE && my >= y && my <= y + SLOT_SIZE) {

                if (i < player.inventory.items.size() && selectedGridIndex == i) {
                    Item item = player.inventory.items.get(i);
                    if (item instanceof Equipment) {
                        equipItem((Equipment) item, i);
                    }
                    selectedGridIndex = -1;
                    if (item instanceof Consumable) {
                        ((Consumable) item).consume(player);
                    }
                } else {
                    selectedGridIndex = i;
                    selectedEquipSlot = null;
                    return;
                }
            } else
                selectedGridIndex = -1;
        }
        boolean check;

        if (getEquipFilterRect().contains(mx, my)) {
            player.inventory.cycleFilter(Item.ItemType.EQUIP);
            gp.playSound(18);
            return;
        }
        if (getConsumableFilterRect().contains(mx, my)) {
            player.inventory.cycleFilter(Item.ItemType.CONSUMABLE);
            gp.playSound(18);
            return;
        }
        checkEquipSlotClick(mx, my, getWeaponRect(), player.inventory.currentWeapon, Equipment.EquipType.WEAPON);
        checkEquipSlotClick(mx, my, getArmorRect(), player.inventory.currentArmor, Equipment.EquipType.CHEST);
        checkEquipSlotClick(mx, my, getHelmetRect(), player.inventory.currentHelmet, Equipment.EquipType.HEAD);
        checkEquipSlotClick(mx, my, getShieldRect(), player.inventory.currentShield, Equipment.EquipType.SHIELD);
        checkEquipSlotClick(mx, my, getGlovesRect(), player.inventory.currentGloves, Equipment.EquipType.GAUNTLET);
        checkEquipSlotClick(mx, my, getBootsRect(), player.inventory.currentBoots, Equipment.EquipType.BOOTS);
        checkEquipSlotClick(mx, my, getRingRect(), player.inventory.currentRing, Equipment.EquipType.RING);
        checkEquipSlotClick(mx, my, getArtifactRect(), player.inventory.currentArtifact, Equipment.EquipType.ARTIFACT);
    }

    private boolean checkEquipSlotClick(int mx, int my, Rectangle rect, Equipment eq, Equipment.EquipType type) {
        if (rect.contains(mx, my)) {
            selectedEquipSlot = type;
            selectedGridIndex = -1;
            if (eq != null) {
                unequipItem(eq, type);
            }
            return true;
        }
        return false;
    }

    private void equipItem(Equipment eq, int inventoryIndex) {
        player.inventory.removeItem(eq);

        switch (eq.equipType) {
            case WEAPON:
                if (player.inventory.currentWeapon != null)
                    player.inventory.addItem(player.inventory.currentWeapon);
                player.inventory.currentWeapon = eq;
                break;
            case CHEST:
                if (player.inventory.currentArmor != null)
                    player.inventory.addItem(player.inventory.currentArmor);
                player.inventory.currentArmor = eq;
                break;
            case HEAD:
                if (player.inventory.currentHelmet != null)
                    player.inventory.addItem(player.inventory.currentHelmet);
                player.inventory.currentHelmet = eq;
                break;
            case SHIELD:
                if (player.inventory.currentShield != null)
                    player.inventory.addItem(player.inventory.currentShield);
                player.inventory.currentShield = eq;
                break;
            case GAUNTLET:
                if (player.inventory.currentGloves != null)
                    player.inventory.addItem(player.inventory.currentGloves);
                player.inventory.currentGloves = eq;
                break;
            case BOOTS:
                if (player.inventory.currentBoots != null)
                    player.inventory.addItem(player.inventory.currentBoots);
                player.inventory.currentBoots = eq;
                break;
            case RING:
                if (player.inventory.currentRing != null)
                    player.inventory.addItem(player.inventory.currentRing);
                player.inventory.currentRing = eq;
                break;
            case ARTIFACT:
                if (player.inventory.currentArtifact != null)
                    player.inventory.addItem(player.inventory.currentArtifact);
                player.inventory.currentArtifact = eq;
                break;
        }

        selectedGridIndex = -1;
        player.stats.updateStats(player);
    }

    private void unequipItem(Equipment eq, Equipment.EquipType type) {
        if (player.inventory.items.size() < player.inventory.maxCapacity) {
            player.inventory.addItem(eq);

            switch (type) {
                case WEAPON:
                    player.inventory.currentWeapon = null;
                    break;
                case CHEST:
                    player.inventory.currentArmor = null;
                    break;
                case HEAD:
                    player.inventory.currentHelmet = null;
                    break;
                case SHIELD:
                    player.inventory.currentShield = null;
                    break;
                case GAUNTLET:
                    player.inventory.currentGloves = null;
                    break;
                case BOOTS:
                    player.inventory.currentBoots = null;
                    break;
                case RING:
                    player.inventory.currentRing = null;
                    break;
                case ARTIFACT:
                    player.inventory.currentArtifact = null;
                    break;
            }
            player.stats.updateStats(player);
        }
    }

   private Rectangle getHelmetRect() {
        return new Rectangle(269, 240, 88, 88);
    }

    private Rectangle getWeaponRect() {
        return new Rectangle(159, 350, 88, 88);
    }

    private Rectangle getArmorRect() {
        return new Rectangle(269, 350, 88, 88);
    }

    private Rectangle getShieldRect() {
        return new Rectangle(379, 350, 88, 88);
    }

    private Rectangle getGlovesRect() {
        return new Rectangle(159, 460, 88, 88);
    }

    private Rectangle getBootsRect() {
        return new Rectangle(379, 460, 88, 88);
    }

    // Bottom row separated by a 26px gap, centered at X = 313
    private Rectangle getRingRect() {
        return new Rectangle(212, 570, 88, 88);
    }

    private Rectangle getArtifactRect() {
        return new Rectangle(326, 570, 88, 88);
    }

    // Filter buttons placed cleanly in the open header gap (Y = 132) with a 36px gap
    private Rectangle getEquipFilterRect() {
        return new Rectangle(85, 132, 210, 36);
    }

    private Rectangle getConsumableFilterRect() {
        return new Rectangle(331, 132, 210, 36);
    }

    @Override
    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        g2d.setColor(new Color(0, 0, 0, 18));
        g2d.fillRect(0, 0, gp.width, gp.height);

        g2d.drawImage(panelBg, panelX, panelY, PANEL_WIDTH, PANEL_HEIGHT, null);

        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 22));
        // g2d.drawString("EQUIPMENT", 160, 150);

        drawEquipSlot(g2d, getWeaponRect(), slotWeaponBg, player.inventory.currentWeapon,
                selectedEquipSlot == Equipment.EquipType.WEAPON);
        drawEquipSlot(g2d, getArmorRect(), slotArmorBg, player.inventory.currentArmor,
                selectedEquipSlot == Equipment.EquipType.CHEST);
        drawEquipSlot(g2d, getShieldRect(), slotShieldBg, player.inventory.currentShield,
                selectedEquipSlot == Equipment.EquipType.SHIELD);
        drawEquipSlot(g2d, getBootsRect(), slotBootsBg, player.inventory.currentBoots,
                selectedEquipSlot == Equipment.EquipType.BOOTS);
        drawEquipSlot(g2d, getRingRect(), slotRingBg, player.inventory.currentRing,
                selectedEquipSlot == Equipment.EquipType.RING);
        drawEquipSlot(g2d, getGlovesRect(), slotGlovesBg, player.inventory.currentGloves,
                selectedEquipSlot == Equipment.EquipType.GAUNTLET);
        drawEquipSlot(g2d, getHelmetRect(), slotHelmetBg, player.inventory.currentHelmet,
                selectedEquipSlot == Equipment.EquipType.HEAD);
        drawEquipSlot(g2d, getArtifactRect(), slotArtifactBg, player.inventory.currentArtifact,
                selectedEquipSlot == Equipment.EquipType.ARTIFACT);

        int atkstatus = player.stats.basedamage;
        if (player.inventory.currentWeapon != null) {
            atkstatus += player.inventory.currentWeapon.finalatkBonus;
        }

        g2d.setFont(new Font("Arial", Font.PLAIN, 18));
        // g2d.drawString("Total ATK: " + atkstatus, 120, 380);
        // g2d.drawString("DEF: 85", 120, 410);

        g2d.setFont(new Font("Arial", Font.BOLD, 22));

        for (int i = 0; i < player.inventory.maxCapacity; i++) {
            int col = i % COLS;
            int row = i / COLS;
            int x = GRID_START_X + col * (SLOT_SIZE + SLOT_GAP);
            int y = GRID_START_Y + row * (SLOT_SIZE + SLOT_GAP);

            g2d.drawImage(slotBlankBg, x, y, SLOT_SIZE, SLOT_SIZE, null);

            if (i < player.inventory.items.size()) {
                Item item = player.inventory.items.get(i);
                if (item.image != null) {
                    drawSlotRarity(g2d, item.rarestatus.rare, x, y, item);
                }
            }

            if (i == selectedGridIndex) {
                g2d.setColor(Color.RED);
                g2d.drawRect(x, y, SLOT_SIZE, SLOT_SIZE);
            }
        }
        drawToolTip((Graphics2D) g);
        
        drawFilterButton(g2d, getEquipFilterRect(), "Auto Equip: ",
                player.inventory.autoCollectEquip, player.inventory.minEquipRarity);
        drawFilterButton(g2d, getConsumableFilterRect(), "Auto Consumable: ",
                player.inventory.autoCollectConsumable, player.inventory.minConsumableRarity);
    }
    private void drawFilterButton(Graphics2D g2d, Rectangle rect, String label, boolean enabled, rarity minRarity) {
    boolean hovered = rect.contains(mx, my);
    Color stateColor = enabled ? getRarityColor(minRarity) : new Color(130, 130, 130);

    g2d.setColor(hovered ? new Color(45, 45, 55, 230) : new Color(20, 20, 28, 210));
    g2d.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 8, 8);
    g2d.setColor(stateColor);
    g2d.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 8, 8);

    String statusText = enabled ? (minRarity.name() + "+") : "OFF";
    g2d.setFont(gameFont1.deriveFont(Font.BOLD, 14f));
    drawStylizedText(g2d, label + statusText, rect.x + 12, rect.y + 23, stateColor, 1);
}

    public void drawSlotRarity(Graphics2D g, rarity r, int x, int y, Item item) {
        if (r == rarity.COMMON) {
            g.drawImage(slotCommon, x, y, SLOT_SIZE, SLOT_SIZE, null);
        } else if (r == rarity.UNCOMMON) {
            g.drawImage(slotUncommon, x, y, SLOT_SIZE, SLOT_SIZE, null);
        } else if (r == rarity.RARE) {
            g.drawImage(slotRare, x, y, SLOT_SIZE, SLOT_SIZE, null);
        } else if (r == rarity.EPIC) {
            g.drawImage(slotEpic, x, y, SLOT_SIZE, SLOT_SIZE, null);
        } else if (r == rarity.LEGENDARY) {
            g.drawImage(slotLegendary, x, y, SLOT_SIZE, SLOT_SIZE, null);
        } else if (r == rarity.MYTHIC) {
            g.drawImage(slotMythical, x, y, SLOT_SIZE, SLOT_SIZE, null);
        }

        int fitpixel = 5;
        g.drawImage(item.image, x + fitpixel, y + fitpixel, SLOT_SIZE - 2 * fitpixel,
                SLOT_SIZE - 2 * fitpixel, null);

        if (item instanceof Equipment) {
            drawDurabilityVignette(g, x, y, SLOT_SIZE, SLOT_SIZE, (Equipment) item);
        }
    }

    private void drawEquipSlot(Graphics2D g2d, Rectangle rect, BufferedImage bgImage, Equipment eq,
            boolean isSelected) {
        g2d.drawImage(bgImage, rect.x, rect.y, rect.width, rect.height, null);

        if (eq != null) {
            if (eq.image != null) {
                g2d.drawImage(eq.image, rect.x + 10, rect.y + 10, rect.width - 20, rect.height - 20, null);
            }
            drawDurabilityVignette(g2d, rect.x, rect.y, rect.width, rect.height, eq);
        }
    }

    public void consume(Consumable item) {
        item.consume(this.player);
        player.inventory.removeItem(item);
    }

    public void drawToolTip(Graphics2D g2d) {
        // 1. Xác định vật phẩm
        Item hoveredItem = null;
        boolean isEquippedItem = false;

        if (hoverGridIndex >= 0 && hoverGridIndex < player.inventory.items.size()) {
            hoveredItem = player.inventory.items.get(hoverGridIndex);
        } else if (HoveringEquipSlot != null) {
            hoveredItem = getEquippedByType(HoveringEquipSlot);
            isEquippedItem = true;
        }

        if (hoveredItem == null)
            return;

        // 2. Lấy dữ liệu Text và Màu sắc
        List<String> lines = new ArrayList<>();
        List<Color> colors = new ArrayList<>();
        Color rarityColor = getRarityColor(
                hoveredItem.rarestatus != null ? hoveredItem.rarestatus.rare : rarity.COMMON);

        if (hoveredItem instanceof Equipment) {
            Equipment eq = (Equipment) hoveredItem;
            Equipment equipped = getEquippedByType(eq.equipType);

            // TẦNG 1: Tên
            String upgStr = (eq.upgradelevel > 0) ? " +" + eq.upgradelevel : "";
            lines.add(eq.name + upgStr);
            colors.add(rarityColor);

            // TẦNG 2: Loại & Level
            lines.add("[" + eq.rarestatus.rare.name() + " " + eq.equipType.name() + "]  •  Lv. " + eq.level);
            colors.add(new Color(180, 180, 190));

            // TẦNG 3: Gear Score
            String gsLine = "Gear Score: " + eq.gearScore;
            Color gsColor = new Color(255, 215, 70);
            if (!isEquippedItem) {
                int equippedGS = (equipped != null) ? equipped.gearScore : 0;
                int diff = eq.gearScore - equippedGS;
                if (diff > 0) {
                    gsLine += "  (+" + diff + ")";
                    gsColor = new Color(90, 240, 110);
                } else if (diff < 0) {
                    gsLine += "  (" + diff + ")";
                    gsColor = new Color(255, 90, 90);
                }
            }
            lines.add(gsLine);
            colors.add(gsColor);

            lines.add("---SEPARATOR---");
            colors.add(Color.GRAY);

            // TẦNG 4: Chỉ số chính
            if (eq.finalatkBonus > 0) {
                lines.add("ATK: +" + eq.finalatkBonus);
                colors.add(Color.WHITE);
            }
            if (eq.finaldefBonus > 0) {
                lines.add("DEF: +" + eq.finaldefBonus);
                colors.add(Color.WHITE);
            }
            if (eq.finalhpBonus > 0) {
                lines.add("Max HP: +" + eq.finalhpBonus);
                colors.add(Color.WHITE);
            }
            if (eq.finalEnergyShieldBonus > 0) {
                lines.add("Energy Shield: +" + eq.finalEnergyShieldBonus);
                colors.add(Color.WHITE);
            }
            if (eq.finalManaBonus > 0) {
                lines.add("Max Stamina: +" + eq.finalManaBonus);
                colors.add(Color.WHITE);
            }
            if (eq.finalSoulEnergyBonus > 0) {
                lines.add("Soul Energy: +" + eq.finalSoulEnergyBonus);
                colors.add(Color.WHITE);
            }

            if (eq.finalHasteBonus > 0) {
                lines.add(String.format("Haste: +%.1f%%", eq.finalHasteBonus * 100));
                colors.add(Color.WHITE);
            }
            if (eq.finalCritRateBonus > 0) {
                lines.add(String.format("Crit Rate: +%.1f%%", eq.finalCritRateBonus * 100));
                colors.add(Color.WHITE);
            }
            if (eq.finalCritSeverityBonus > 0) {
                lines.add(String.format("Crit DMG: +%.1f%%", eq.finalCritSeverityBonus * 100));
                colors.add(Color.WHITE);
            }

            if (eq.substats != null && !eq.substats.isEmpty()) {
                lines.add("---SEPARATOR---");
                colors.add(Color.GRAY);
                for (StatModifier mod : eq.substats) {
                    String subText = formatSubstatLine(mod);
                    if (!subText.isEmpty()) {
                        lines.add("• " + subText);
                        colors.add(new Color(110, 210, 255));
                    }
                }
            }

            lines.add("---EMPTY---");
            colors.add(Color.BLACK);

            lines.add("Durability" + eq.Durability + "/" + eq.MaxDurability);
            colors.add(Color.WHITE);

        } else {
            lines.add(hoveredItem.name);
            colors.add(rarityColor);
            lines.add("---SEPARATOR---");
            colors.add(Color.GRAY);
            if (hoveredItem.description != null && !hoveredItem.description.isEmpty()) {
                lines.add(hoveredItem.description);
                colors.add(Color.LIGHT_GRAY);
            }
            lines.add("---EMPTY---");
            colors.add(Color.BLACK);
        }

        int paddingX = 30;
        int paddingTop = 50;
        int lineHeight = 22;
        int boxWidth = 280;
        int boxHeight = paddingTop + 20;

        g2d.setFont(gameFont1.deriveFont(Font.PLAIN, 15f));
        for (String line : lines) {
            if (line.equals("---SEPARATOR---")) {
                boxHeight += 12;
            } else if (line.equals("---EMPTY---")) {
                boxHeight += 20;
            } else {
                boxHeight += lineHeight;
                int strW = g2d.getFontMetrics().stringWidth(line);
                if (strW + paddingX * 2 > boxWidth) {
                    boxWidth = strW + paddingX * 2;
                }
            }
        }

        boxWidth += 35;

        int tipX = mx + 20;
        int tipY = my + 20;
        if (tipX + boxWidth > gp.width - 15)
            tipX = mx - boxWidth - 15;
        if (tipY + boxHeight > gp.height - 15)
            tipY = gp.height - boxHeight - 15;

        if (tooltipBgImage != null) {
            draw9Slice(g2d, tooltipBgImage, tipX, tipY, boxWidth, boxHeight, 12);
        } else {
            g2d.setColor(new Color(15, 15, 20, 240));
            g2d.fillRoundRect(tipX, tipY, boxWidth, boxHeight, 8, 8);
            g2d.setColor(rarityColor);
            g2d.drawRoundRect(tipX, tipY, boxWidth, boxHeight, 8, 8);
        }

        if (hoveredItem.image != null) {
            int iconSize = 46;
            int iconX = tipX + boxWidth - iconSize - paddingX + 5;
            int iconY = tipY + paddingX - 2;

            g2d.setColor(new Color(255, 255, 255, 25));
            g2d.fillRoundRect(iconX, iconY, iconSize, iconSize, 6, 6);
            g2d.drawImage(hoveredItem.image, iconX, iconY, iconSize, iconSize, null);
            g2d.setColor(rarityColor);
            g2d.drawRoundRect(iconX, iconY, iconSize, iconSize, 6, 6);
        }

        int currentY = tipY + paddingTop;

        for (int i = 0; i < lines.size(); i++) {
            String text = lines.get(i);

            if (text.equals("---SEPARATOR---")) {
                if (dividerImage != null) {
                    g2d.drawImage(dividerImage, tipX + paddingX, currentY - 8, boxWidth - (paddingX * 2), 4, null);
                } else {
                    g2d.setColor(new Color(255, 255, 255, 60));
                    g2d.drawLine(tipX + paddingX, currentY - 5, tipX + boxWidth - paddingX, currentY - 5);
                }
                currentY += 12;
                continue;
            }
            if (text.equals("---EMPTY---")) {
                currentY += 20;
                continue;
            }

            if (i == 0) {
                g2d.setFont(gameFont3.deriveFont(Font.BOLD, 22f));

                if (namePanelImage != null) {
                    draw9Slice(g2d, namePanelImage, tipX + paddingX - 8, currentY - 21, boxWidth - (paddingX * 2) - 45,
                            28, 6);
                }

                drawStylizedText(g2d, text, tipX + paddingX, currentY, colors.get(i), 4);
                currentY += lineHeight + 4;
                continue;
            } else if (text.startsWith("Gear Score")) {
                g2d.setFont(gameFont1.deriveFont(Font.BOLD, 15f));
            } else if (text.startsWith("[")) {
                g2d.setFont(gameFont1.deriveFont(Font.ITALIC, 13f));
            } else {
                g2d.setFont(gameFont1.deriveFont(Font.PLAIN, 15f));
            }

            drawStylizedText(g2d, text, tipX + paddingX, currentY, colors.get(i), 1);
            currentY += lineHeight;
        }

        g2d.setFont(gameFont1.deriveFont(Font.PLAIN, 13f));

        int sellPrice = hoveredItem.id * 15 + 10;
        String sellText = "Sell Value: " + sellPrice;
        g2d.setFont(gameFont1.deriveFont(Font.BOLD, 14f));
        int sellW = g2d.getFontMetrics().stringWidth(sellText);

        int sellX = tipX + boxWidth - sellW - paddingX - 22;
        drawStylizedText(g2d, sellText, sellX, tipY + boxHeight - 24, Color.WHITE, 1);

        g2d.setColor(new Color(255, 215, 0));
        g2d.fillOval(sellX + sellW + 6, tipY + boxHeight - 24 - 12, 14, 14);
        g2d.setColor(new Color(180, 130, 0));
        g2d.drawOval(sellX + sellW + 6, tipY + boxHeight - 24 - 12, 14, 14);
    }

    private void draw9Slice(Graphics2D g, BufferedImage img, int x, int y, int width, int height, int edgeSize) {
        if (img == null)
            return;

        int w = img.getWidth();
        int h = img.getHeight();

        g.drawImage(img, x, y, x + edgeSize, y + edgeSize, 0, 0, edgeSize, edgeSize, null);
        g.drawImage(img, x + width - edgeSize, y, x + width, y + edgeSize, w - edgeSize, 0, w, edgeSize, null);
        g.drawImage(img, x, y + height - edgeSize, x + edgeSize, y + height, 0, h - edgeSize, edgeSize, h, null);
        g.drawImage(img, x + width - edgeSize, y + height - edgeSize, x + width, y + height, w - edgeSize, h - edgeSize,
                w, h, null);
        g.drawImage(img, x + edgeSize, y, x + width - edgeSize, y + edgeSize, edgeSize, 0, w - edgeSize, edgeSize,
                null);
        g.drawImage(img, x + edgeSize, y + height - edgeSize, x + width - edgeSize, y + height, edgeSize, h - edgeSize,
                w - edgeSize, h, null);
        g.drawImage(img, x, y + edgeSize, x + edgeSize, y + height - edgeSize, 0, edgeSize, edgeSize, h - edgeSize,
                null);
        g.drawImage(img, x + width - edgeSize, y + edgeSize, x + width, y + height - edgeSize, w - edgeSize, edgeSize,
                w, h - edgeSize, null);
        g.drawImage(img, x + edgeSize, y + edgeSize, x + width - edgeSize, y + height - edgeSize, edgeSize, edgeSize,
                w - edgeSize, h - edgeSize, null);
    }

    private Equipment getEquippedByType(Equipment.EquipType type) {
        if (type == null)
            return null;
        switch (type) {
            case WEAPON:
                return player.inventory.currentWeapon;
            case CHEST:
                return player.inventory.currentArmor;
            case HEAD:
                return player.inventory.currentHelmet;
            case SHIELD:
                return player.inventory.currentShield;
            case GAUNTLET:
                return player.inventory.currentGloves;
            case BOOTS:
                return player.inventory.currentBoots;
            case RING:
                return player.inventory.currentRing;
            case ARTIFACT:
                return player.inventory.currentArtifact;
            default:
                return null;
        }
    }

    private Color getRarityColor(rarity r) {
        if (r == null)
            return Color.WHITE;
        switch (r) {
            case COMMON:
                return new Color(215, 215, 215); // Trắng xám
            case UNCOMMON:
                return new Color(85, 225, 105); // Xanh lá
            case RARE:
                return new Color(75, 165, 255); // Xanh dương
            case EPIC:
                return new Color(195, 95, 255); // Tím
            case LEGENDARY:
                return new Color(255, 180, 45); // Vàng cam
            case MYTHIC:
                return new Color(255, 65, 95); // Đỏ hồng
            default:
                return Color.WHITE;
        }
    }

    private String formatSubstatLine(StatModifier mod) {
        if (mod == null)
            return "";
        if (mod.damage > 0)
            return "ATK: +" + Math.round(mod.damage);
        if (mod.defense > 0)
            return "DEF: +" + Math.round(mod.defense);
        if (mod.maxHp > 0)
            return "HP: +" + Math.round(mod.maxHp);
        if (mod.maxEnergyShield > 0)
            return "Shield: +" + Math.round(mod.maxEnergyShield);
        if (mod.maxMana > 0)
            return "Stamina: +" + Math.round(mod.maxMana);
        if (mod.maxSoulEnergy > 0)
            return "Soul: +" + Math.round(mod.maxSoulEnergy);
        if (mod.hpRegen > 0)
            return String.format("Sub HP Regen: +%.1f/s", mod.hpRegen);

        if (mod.haste > 0)
            return String.format("Haste: +%.1f%%", mod.haste * 100);
        if (mod.armorPen > 0)
            return String.format("Armor Pen: +%.1f%%", mod.armorPen * 100);
        if (mod.critRate > 0)
            return String.format("Crit Rate: +%.1f%%", mod.critRate * 100);
        if (mod.critSeverity > 0)
            return String.format("Crit DMG: +%.1f%%", mod.critSeverity * 100);
        if (mod.skillRecovery > 0)
            return String.format("Cooldown: +%.1f%%", mod.skillRecovery * 100);
        if (mod.controlPower > 0)
            return String.format("CC Power: +%.1f%%", mod.controlPower * 100);
        if (mod.blockRate > 0)
            return String.format("Block Rate: +%.1f%%", mod.blockRate * 100);
        if (mod.blockSeverity > 0)
            return String.format("Block Power: +%.1f%%", mod.blockSeverity * 100);
        if (mod.controlResist > 0)
            return String.format("CC Resist: +%.1f%%", mod.controlResist * 100);
        if (mod.mobility > 0)
            return String.format("Mobility: +%.1f%%", mod.mobility * 100);
        if (mod.expGain > 0)
            return String.format("EXP Gain: +%.1f%%", mod.expGain * 100);
        return "";
    }

    private void drawStylizedText(Graphics2D g2d, String text, int x, int y, Color textColor, int style) {
        // shadow
        if (style == 1) {
            g2d.setColor(new Color(0, 0, 0, 220));
            g2d.drawString(text, x + 2, y + 2);
        } else if (style == 2) {
            // viền đen 4 hướng
            g2d.setColor(Color.BLACK);
            g2d.drawString(text, x - 1, y);
            g2d.drawString(text, x + 1, y);
            g2d.drawString(text, x, y - 1);
            g2d.drawString(text, x, y + 1);
        } else if (style == 3) {
            // dập khổi nổi 3d
            g2d.setColor(new Color(0, 0, 0, 200));
            g2d.drawString(text, x + 1, y + 1);
            g2d.setColor(new Color(255, 255, 255, 100));
            g2d.drawString(text, x - 1, y - 1);
        } else if (style == 4) {
            // khổi nổi AAA
            g2d.setColor(new Color(0, 0, 0, 240));
            g2d.drawString(text, x - 1, y - 1);
            g2d.drawString(text, x + 1, y - 1);
            g2d.drawString(text, x - 1, y + 1);
            g2d.drawString(text, x + 1, y + 1);
            g2d.drawString(text, x - 1, y);
            g2d.drawString(text, x + 1, y);
            g2d.drawString(text, x, y - 1);
            g2d.drawString(text, x, y + 1);

            g2d.drawString(text, x + 2, y + 2);

            g2d.setColor(textColor.darker());
            g2d.drawString(text, x, y + 1);

            g2d.setColor(textColor.brighter());
            g2d.drawString(text, x, y);

            return;
        }

        g2d.setColor(textColor);
        g2d.drawString(text, x, y);
    }

    private void drawDurabilityVignette(Graphics2D g, int x, int y, int width, int height, Equipment eq) {
        if (eq == null || eq.MaxDurability <= 0 || eq.Durability >= eq.MaxDurability)
            return;

        float ratio = Math.max(0.0f, Math.min(1.0f, (float) eq.Durability / eq.MaxDurability));
        float missing = 1.0f - ratio; // Độ hao hụt (0.0 -> 1.0)

        float centerX = x + width / 2f;
        float centerY = y + height / 2f;
        float radius = width / 2f;

        Color edgeColor;
        Color midColor;

        if (ratio == 0.0f) {
            // ĐỘ BỀN = 0 (Vỡ trang bị): Phủ màu Đen Xám Tro Tàn (Ash/Broken)
            midColor = new Color(15, 15, 20, 140);
            edgeColor = new Color(5, 5, 10, 235);
        } else {
            // Nội suy màu HSB:
            // Khi ratio = 1.0 -> Hue = 0.11f (Vàng Hổ Phách / Amber)
            // Khi ratio = 0.5 -> Hue = 0.05f (Cam Rỉ Sét / Rust)
            // Khi ratio -> 0 -> Hue = 0.00f (Đỏ Thẫm / Crimson)
            float hue = ratio * 0.11f;
            float saturation = 0.85f + (missing * 0.15f); // Càng hỏng màu càng đặc
            float brightness = 0.85f - (missing * 0.30f); // Càng hỏng màu càng trầm tối (không bị chói)

            Color base = Color.getHSBColor(hue, saturation, brightness);

            // Alpha tăng theo hàm mũ nhẹ để từ 70-100% chỉ hơi mờ, dưới 50% mới đậm rõ
            int alpha = (int) (220 * Math.pow(missing, 1.2));

            // Nếu độ bền dưới 25%, thêm hiệu ứng nhịp thở (Pulse) cảnh báo nguy hiểm
            if (ratio < 0.25f) {
                int pulse = (int) (30 * Math.sin(System.currentTimeMillis() * 0.008));
                alpha = Math.min(245, Math.max(100, alpha + pulse));
            }

            midColor = new Color(base.getRed(), base.getGreen(), base.getBlue(), 0);
            edgeColor = new Color(base.getRed(), base.getGreen(), base.getBlue(), alpha);
        }

        // Chia 3 nấc Gradient để viền bo mượt hơn
        float[] dist = { 0.0f, 0.45f, 1.0f };
        Color[] colors = {
                new Color(0, 0, 0, 0),
                midColor,
                edgeColor
        };

        java.awt.RadialGradientPaint p = new java.awt.RadialGradientPaint(centerX, centerY, radius, dist, colors);
        java.awt.Paint oldPaint = g.getPaint();
        g.setPaint(p);
        g.fillRoundRect(x + 4, y + 4, width - 8, height - 8, 8, 8);
        g.setPaint(oldPaint);
    }

}
