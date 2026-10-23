package GameStates;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.awt.event.KeyEvent;
import javax.imageio.ImageIO;

import entities.DamageCal;
import entities.Playertest;
import items.Consumable;
import items.Equipment;
import items.Item;
import items.Rarity.rarity;
import main.gamepanel;

public class InventoryState extends GameState {

    private Playertest player;

    private BufferedImage panelBg;

    private BufferedImage slotWeaponBg, slotArmorBg, slotBootsBg , slotHelmetBg;
    private BufferedImage slotShieldBg, slotRingBg, slotGlovesBg , slotArtifactBg;
    private BufferedImage slotBlankBg, slotCommon, slotUncommon, slotRare, slotEpic, slotLegendary, slotMythical;

    private int panelX = 0;
    private int panelY = 0;

    private int PANEL_WIDTH;
    private int PANEL_HEIGHT;

    private final int SLOT_SIZE = 54;
    private final int SLOT_GAP = 12;

    private int GRID_START_X;
    private int GRID_START_Y;
    private final int COLS = 6;

    // Trạng thái tương tác chuột
    private int selectedGridIndex = -1;
    private int hoverGridIndex = -1;
    private Equipment.EquipType selectedEquipSlot = null;
    boolean antidoubleclick = false;

    public InventoryState(StateManager sm, gamepanel gp, Playertest player) {
        super(sm, gp);
        this.player = player;

        this.PANEL_WIDTH = gp.width;
        this.PANEL_HEIGHT = gp.height;

        GRID_START_X = gp.width / 2 + 50;
        GRID_START_Y = 120;

        loadUI();
    }

    private void loadUI() {
        try {
            panelBg = ImageIO.read(getClass().getResourceAsStream("/Inventory/Inventory_mold.png"));
            slotHelmetBg = ImageIO.read(getClass().getResourceAsStream("/Inventory/Inventory_Slot_2.png"));
            slotWeaponBg = ImageIO.read(getClass().getResourceAsStream("/Inventory/Inventory_Slot_2.png"));
            slotArmorBg = ImageIO.read(getClass().getResourceAsStream("/Inventory/Inventory_Slot_5.png"));
            slotShieldBg = ImageIO.read(getClass().getResourceAsStream("/Inventory/Inventory_Slot_3.png"));
            slotBootsBg = ImageIO.read(getClass().getResourceAsStream("/Inventory/Inventory_Slot_8.png"));
            slotRingBg = ImageIO.read(getClass().getResourceAsStream("/Inventory/Inventory_Slot_6.png"));
            slotGlovesBg = ImageIO.read(getClass().getResourceAsStream("/Inventory/Inventory_Slot_7.png"));
            slotArtifactBg = ImageIO.read(getClass().getResourceAsStream("/Inventory/Inventory_Slot_10.png"));
            slotBlankBg = ImageIO.read(getClass().getResourceAsStream("/Inventory/EmptySlot.png"));
            slotCommon = ImageIO.read(getClass().getResourceAsStream("/Inventory/CommonSlot.png"));
            slotUncommon = ImageIO.read(getClass().getResourceAsStream("/Inventory/UncommonSlot.png"));
            slotRare = ImageIO.read(getClass().getResourceAsStream("/Inventory/RareSlot.png"));
            slotEpic = ImageIO.read(getClass().getResourceAsStream("/Inventory/EpicSlot.png"));
            slotLegendary = ImageIO.read(getClass().getResourceAsStream("/Inventory/LegendarySlot.png"));
            slotMythical = ImageIO.read(getClass().getResourceAsStream("/Inventory/MythicalSlot.png"));

        } catch (Exception e) {
            System.out.println("Lỗi load ảnh UI: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void update() {
        if (gp.keyHandler.inventory == true) {
            gp.keyHandler.inventory = false;
            smg.changeState(smg.previousstate);
        }

        if (gp.mouseHandler.mouseClicked && gp.mouseHandler.mouseClicked != antidoubleclick) {
            int mx = gp.mouseHandler.mouseX;
            int my = gp.mouseHandler.mouseY;

            handleMouseClick(mx, my);
        }
        antidoubleclick = gp.mouseHandler.mouseClicked;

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
                    if(item instanceof Consumable){
                        ((Consumable)item).consume(player);
                    }
                }
             else{
                selectedGridIndex = i;
                selectedEquipSlot = null;
                return;
             }
            }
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

    private void checkEquipSlotClick(int mx, int my, Rectangle rect, Equipment eq, Equipment.EquipType type) {
        if (rect.contains(mx, my)) {
            selectedEquipSlot = type;
            selectedGridIndex = -1;
            if (eq != null) {
                unequipItem(eq, type);
            }
        }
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
        player.stats.updateEquipmentStats(player);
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
            player.stats.updateEquipmentStats(player);
        }
    }
    
    

    private Rectangle getHelmetRect() {
        return new Rectangle(350, 180, SLOT_SIZE * 2, SLOT_SIZE * 2);
    }

    private Rectangle getArmorRect() {
        return new Rectangle(350, 270, SLOT_SIZE * 2, SLOT_SIZE * 2);
    }

    private Rectangle getWeaponRect() {
        return new Rectangle(260, 270, SLOT_SIZE * 2, SLOT_SIZE * 2);
    }

    private Rectangle getShieldRect() {
        return new Rectangle(440, 270, SLOT_SIZE * 2, SLOT_SIZE * 2);
    }

    private Rectangle getGlovesRect() {
        return new Rectangle(260, 360, SLOT_SIZE * 2, SLOT_SIZE * 2);
    }

    private Rectangle getBootsRect() {
        return new Rectangle(440, 360, SLOT_SIZE * 2, SLOT_SIZE * 2);
    }

    private Rectangle getRingRect() {
        return new Rectangle(260 + 40, 450, SLOT_SIZE * 2, SLOT_SIZE * 2);
    }

    private Rectangle getArtifactRect() {
        return new Rectangle(440 - 40, 450, SLOT_SIZE * 2, SLOT_SIZE * 2);
    }

    @Override
    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;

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
                    drawSlotRarity(g2d , item.rarestatus.rare , x , y);
                    int fitpixel = 5;
                    g2d.drawImage(item.image, x + fitpixel, y + fitpixel, SLOT_SIZE - 2 * fitpixel,
                            SLOT_SIZE - 2 * fitpixel, null);
                }
            }

            if (i == selectedGridIndex) {
                g2d.setColor(Color.RED);
                g2d.drawRect(x, y, SLOT_SIZE, SLOT_SIZE);
            }
        }
    }

    public void drawSlotRarity(Graphics2D g, rarity r, int x, int y) {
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
    }

    private void drawEquipSlot(Graphics2D g2d, Rectangle rect, BufferedImage bgImage, Equipment eq,
            boolean isSelected) {
        g2d.drawImage(bgImage, rect.x, rect.y, rect.width, rect.height, null);

        if (eq != null && eq.image != null) {
            g2d.drawImage(eq.image, rect.x + 4, rect.y + 4, rect.width - 8, rect.height - 8, null);
        }

    }
    public void consume(Consumable item){
        item.consume(this.player);
        player.inventory.removeItem(item);
    }
}