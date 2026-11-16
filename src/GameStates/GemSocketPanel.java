package GameStates;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

import entities.Playertest;
import items.Equipment;
import items.Equipment.GemSlot;
import items.Gem;
import items.Item;
import main.gamepanel;

public class GemSocketPanel {

    private static final int LEFT_BOX_X = 85,   LEFT_BOX_Y = 90,  LEFT_BOX_W = 600, LEFT_BOX_H = 536;
    private static final int RIGHT_BOX_X = 705, RIGHT_BOX_Y = 90, RIGHT_BOX_W = 490, RIGHT_BOX_H = 536;

    private static final int EQUIP_START_X = 112, EQUIP_START_Y = 164, EQUIP_COLS = 8, EQUIP_SLOT_SZ = 56, EQUIP_GAP = 64;
    private static final int GEM_START_X   = 112, GEM_START_Y   = 346, GEM_COLS   = 8, GEM_SLOT_SZ   = 56, GEM_GAP   = 64;

    private final Playertest player;
    private final gamepanel gp;
    private final UITheme theme;
    private final JeweryState parent;

    private Equipment selectedEquip = null;
    private Gem selectedGem = null;
    private int selectedSlotIndex = 0;

    private String statusMessage = "1. Pick Gear  ->  2. Pick Slot (#1-#5)  ->  3. Unlock / Socket";
    private Color statusColor = new Color(215, 220, 235);

    private final Rectangle[] socketSlotRects = new Rectangle[Equipment.MAX_GEM_SLOTS];
    private final Rectangle btnUnlockSlot;
    private final Rectangle btnSocketGem;
    private final Rectangle btnUnsocketGem;
    private final Rectangle btnInfuseBase;

    public GemSocketPanel(Playertest player, gamepanel gp, UITheme theme, JeweryState parent) {
        this.player = player;
        this.gp = gp;
        this.theme = theme;
        this.parent = parent;

        int rx = RIGHT_BOX_X + 25;
        for (int i = 0; i < Equipment.MAX_GEM_SLOTS; i++) {
            socketSlotRects[i] = new Rectangle(rx + i * 88, 242, 76, 76);
        }

        btnUnlockSlot  = new Rectangle(rx, 394, 212, 42);
        btnSocketGem   = new Rectangle(rx + 224, 394, 212, 42);
        btnUnsocketGem = new Rectangle(rx, 446, 212, 42);
        btnInfuseBase  = new Rectangle(rx + 224, 446, 212, 42);
    }

    public void onEnter() {
        if (selectedEquip == null) {
            List<Equipment> eqs = getAllEquips();
            if (!eqs.isEmpty()) selectedEquip = eqs.get(0);
        }
    }

    public void update(int mx, int my) {
    }

    private List<Equipment> getAllEquips() {
        List<Equipment> list = new ArrayList<>();
        Equipment[] equipped = {
            player.inventory.currentWeapon, player.inventory.currentArmor,
            player.inventory.currentHelmet, player.inventory.currentShield,
            player.inventory.currentGloves, player.inventory.currentBoots,
            player.inventory.currentRing, player.inventory.currentArtifact
        };
        for (Equipment e : equipped) {
            if (e != null) list.add(e);
        }
        for (Item it : player.inventory.items) {
            if (it instanceof Equipment eq) list.add(eq);
        }
        return list;
    }

    private List<Gem> getBagGems() {
        List<Gem> list = new ArrayList<>();
        for (Item it : player.inventory.items) {
            if (it instanceof Gem g && g.count > 0) list.add(g);
        }
        return list;
    }

    public void handleMouseClick(int mx, int my) {
        List<Equipment> equips = getAllEquips();
        for (int i = 0; i < equips.size() && i < 16; i++) {
            int sx = EQUIP_START_X + (i % EQUIP_COLS) * EQUIP_GAP;
            int sy = EQUIP_START_Y + (i / EQUIP_COLS) * (EQUIP_GAP + 10);
            Rectangle r = new Rectangle(sx, sy, EQUIP_SLOT_SZ, EQUIP_SLOT_SZ);
            if (r.contains(mx, my)) {
                selectedEquip = equips.get(i);
                selectedSlotIndex = 0;
                statusMessage = "Selected " + selectedEquip.name + ". Choose a Gem Slot (#1-#5).";
                statusColor = new Color(185, 225, 255);
                gp.playSound(entities.SoundURL.UI_CLICK);
                return;
            }
        }

        List<Gem> gems = getBagGems();
        for (int i = 0; i < gems.size() && i < 32; i++) {
            int sx = GEM_START_X + (i % GEM_COLS) * GEM_GAP;
            int sy = GEM_START_Y + (i / GEM_COLS) * GEM_GAP;
            Rectangle r = new Rectangle(sx, sy, GEM_SLOT_SZ, GEM_SLOT_SZ);
            if (r.contains(mx, my)) {
                selectedGem = gems.get(i);
                statusMessage = "Gem Ready: " + selectedGem.name + " (" + selectedGem.getFormattedBonus() + ")";
                statusColor = theme.getRarityColor(selectedGem.rarestatus.rare);
                gp.playSound(entities.SoundURL.UI_CLICK);
                return;
            }
        }

        if (selectedEquip == null) return;

        for (int i = 0; i < Equipment.MAX_GEM_SLOTS; i++) {
            if (socketSlotRects[i].contains(mx, my)) {
                selectedSlotIndex = i;
                GemSlot slot = selectedEquip.gemSlots[i];
                if (!slot.unlocked) {
                    statusMessage = "Slot #" + (i + 1) + " is LOCKED. Click UNLOCK SLOT to open it.";
                    statusColor = new Color(255, 210, 110);
                } else if (slot.gem != null) {
                    statusMessage = "Slot #" + (i + 1) + " holds " + slot.gem.name + " (" + slot.gem.getFormattedBonus() + ").";
                    statusColor = new Color(140, 240, 175);
                } else {
                    statusMessage = "Slot #" + (i + 1) + " is EMPTY. Pick a Gem & click SOCKET GEM.";
                    statusColor = new Color(185, 225, 255);
                }
                gp.playSound(entities.SoundURL.UI_CLICK);
                return;
            }
        }

        if (btnUnlockSlot.contains(mx, my)) {
            if (selectedEquip.unlockGemSlot(selectedSlotIndex, player.inventory)) {
                gp.playSound(entities.SoundURL.JEWELER_SOCKET);
                statusMessage = "Unlocked Slot #" + (selectedSlotIndex + 1) + " on " + selectedEquip.name + "!";
                statusColor = new Color(110, 255, 140);
            } else {
                gp.playSound(entities.SoundURL.UI_ERROR);
                statusMessage = "Cannot unlock Slot #" + (selectedSlotIndex + 1) + " (check previous slot / cost).";
                statusColor = new Color(255, 95, 95);
            }
            return;
        }

        if (btnSocketGem.contains(mx, my)) {
            if (selectedGem == null) {
                statusMessage = "Select a Gem from your Gem Bag first!";
                statusColor = new Color(255, 215, 100);
                gp.playSound(entities.SoundURL.UI_ERROR);
                return;
            }
            if (!selectedEquip.gemSlots[selectedSlotIndex].unlocked) {
                statusMessage = "Slot #" + (selectedSlotIndex + 1) + " must be unlocked first!";
                statusColor = new Color(255, 95, 95);
                gp.playSound(entities.SoundURL.UI_ERROR);
                return;
            }
            if (selectedEquip.gemSlots[selectedSlotIndex].gem != null) {
                statusMessage = "Slot #" + (selectedSlotIndex + 1) + " is occupied! Unsocket the existing Gem first.";
                statusColor = new Color(255, 215, 100);
                gp.playSound(entities.SoundURL.UI_ERROR);
                return;
            }
            if (selectedEquip.socketGem(selectedSlotIndex, selectedGem, player.inventory)) {
                player.stats.updatePlayerStats(player);
                if (selectedGem.count <= 0) selectedGem = null;
                gp.playSound(entities.SoundURL.JEWELER_SOCKET);
                statusMessage = "Socketed Gem into Slot #" + (selectedSlotIndex + 1) + "! Stats updated.";
                statusColor = new Color(110, 255, 140);
            } else {
                gp.playSound(entities.SoundURL.UI_ERROR);
                statusMessage = String.format(java.util.Locale.ROOT, "Need %d Coin + %d Magic Dust to Socket!",
                        selectedEquip.getSocketCoinCost(selectedGem),
                        selectedEquip.getSocketDustCost(selectedGem));
                statusColor = new Color(255, 95, 95);
            }
            return;
        }

        if (btnUnsocketGem.contains(mx, my)) {
            Gem existing = selectedEquip.gemSlots[selectedSlotIndex].gem;
            if (existing == null) {
                gp.playSound(entities.SoundURL.UI_ERROR);
                statusMessage = "Slot #" + (selectedSlotIndex + 1) + " has no Gem to remove.";
                statusColor = new Color(255, 215, 100);
                return;
            }
            int uCoin = selectedEquip.getUnsocketCoinCost(existing);
            int uDust = selectedEquip.getUnsocketDustCost(existing);
            if (selectedEquip.unsocketGem(selectedSlotIndex, player.inventory)) {
                player.stats.updatePlayerStats(player);
                gp.playSound(entities.SoundURL.UI_CLICK);
                statusMessage = String.format(java.util.Locale.ROOT, "Unsocketed! (-%d Coin, -%d Magic Dust)", uCoin, uDust);
                statusColor = new Color(130, 225, 255);
            } else {
                gp.playSound(entities.SoundURL.UI_ERROR);
                statusMessage = String.format(java.util.Locale.ROOT, "Need %d Coin + %d Dust (and bag space) to Unsocket!", uCoin, uDust);
                statusColor = new Color(255, 95, 95);
            }
            return;
        }

        if (btnInfuseBase.contains(mx, my)) {
            if (selectedGem == null) {
                statusMessage = "Select a Gem to infuse directly into Base Stats!";
                statusColor = new Color(255, 215, 100);
                gp.playSound(entities.SoundURL.UI_ERROR);
                return;
            }
            if (!selectedEquip.isGemRarityAllowedForInfuse(selectedGem)) {
                gp.playSound(entities.SoundURL.UI_ERROR);
                statusMessage = "Blocked! Gear can only infuse Gems <= " + selectedEquip.rarestatus.rare.name() + ".";
                statusColor = new Color(255, 95, 95);
                return;
            }
            String bonusTxt = selectedGem.getFormattedBonus();
            if (selectedEquip.infuseGem(selectedGem, player.inventory)) {
                if (selectedGem.count <= 0) selectedGem = null;
                player.stats.updatePlayerStats(player);
                gp.playSound(entities.SoundURL.JEWELER_SOCKET);
                statusMessage = String.format(java.util.Locale.ROOT, "Infused %s! (Total Infuses: %d)", bonusTxt, selectedEquip.infuseCount);
                statusColor = new Color(220, 155, 255);
            } else {
                gp.playSound(entities.SoundURL.UI_ERROR);
                statusMessage = String.format(java.util.Locale.ROOT, "Need %d Coin, %d Dust, %d Core to Infuse!",
                        selectedEquip.getInfuseCoinCost(selectedGem),
                        selectedEquip.getInfuseDustCost(selectedGem),
                        selectedEquip.getInfuseCoreCost(selectedGem));
                statusColor = new Color(255, 95, 95);
            }
        }
    }

    public void draw(Graphics2D g2d, int mx, int my) {
        drawTitledSectionBox(g2d, LEFT_BOX_X, LEFT_BOX_Y, LEFT_BOX_W, LEFT_BOX_H, "1. CHOOSE EQUIPMENT & GEM");

        g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
        theme.drawStylizedText(g2d, "Your Equipment (Dots = Unlocked / Socketed Slots):",
                EQUIP_START_X, 154, new Color(255, 220, 115), 1);

        List<Equipment> equips = getAllEquips();
        for (int i = 0; i < 16; i++) {
            int sx = EQUIP_START_X + (i % EQUIP_COLS) * EQUIP_GAP;
            int sy = EQUIP_START_Y + (i / EQUIP_COLS) * (EQUIP_GAP + 10);
            Rectangle r = new Rectangle(sx, sy, EQUIP_SLOT_SZ, EQUIP_SLOT_SZ);
            Equipment eq = (i < equips.size()) ? equips.get(i) : null;
            RepairSalvagePanel.drawEquipSlot(g2d, theme, r, eq, eq != null && eq == selectedEquip, r.contains(mx, my), false);

            if (eq != null && eq.gemSlots != null) {
                for (int s = 0; s < Equipment.MAX_GEM_SLOTS; s++) {
                    int dx = sx + 7 + s * 9;
                    int dy = sy + EQUIP_SLOT_SZ + 3;
                    GemSlot gs = eq.gemSlots[s];
                    if (gs != null && gs.gem != null) {
                        g2d.setColor(new Color(185, 110, 255));
                    } else if (gs != null && gs.unlocked) {
                        g2d.setColor(new Color(120, 225, 255));
                    } else {
                        g2d.setColor(new Color(70, 74, 90));
                    }
                    g2d.fillOval(dx, dy, 6, 6);
                }
            }
        }

        g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
        theme.drawStylizedText(g2d, "Gem Bag (Click a Gem to Socket or Infuse):",
                GEM_START_X, 334, new Color(205, 165, 255), 1);

        List<Gem> gems = getBagGems();
        for (int i = 0; i < 32; i++) {
            int sx = GEM_START_X + (i % GEM_COLS) * GEM_GAP;
            int sy = GEM_START_Y + (i / GEM_COLS) * GEM_GAP;
            Rectangle r = new Rectangle(sx, sy, GEM_SLOT_SZ, GEM_SLOT_SZ);
            Gem gItem = (i < gems.size()) ? gems.get(i) : null;

            BufferedImage slotBg = (gItem != null && gItem == selectedGem && theme.bsSlotSelected != null)
                    ? theme.bsSlotSelected
                    : (r.contains(mx, my) && gItem != null && theme.bsSlotGold != null ? theme.bsSlotGold : theme.bsSlotNormal);
            if (slotBg != null) {
                g2d.drawImage(slotBg, r.x, r.y, r.width, r.height, null);
            }
            if (gItem != null) {
                theme.drawItemInSlot(g2d, gItem, r.x + 2, r.y + 2, GEM_SLOT_SZ - 4);
            }
        }

        drawTitledSectionBox(g2d, RIGHT_BOX_X, RIGHT_BOX_Y, RIGHT_BOX_W, RIGHT_BOX_H, "2. GEMCRAFTING WORKBENCH");
        int rx = RIGHT_BOX_X + 25;

        if (selectedEquip != null) {
            BufferedImage ped = (parent.jewelerPedestal != null) ? parent.jewelerPedestal : theme.forgePedestal;
            if (ped != null) g2d.drawImage(ped, rx, 142, 74, 74, null);
            if (selectedEquip.image != null) g2d.drawImage(selectedEquip.image, rx + 17, 159, 40, 40, null);

            int infoX = rx + 88;
            g2d.setFont(theme.fontTitle.deriveFont(Font.BOLD, 21f));
            theme.drawStylizedText(g2d, selectedEquip.name, infoX, 168,
                    theme.getRarityColor(selectedEquip.rarestatus.rare), 4);

            g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 13f));
            theme.drawStylizedText(g2d, String.format(java.util.Locale.ROOT, "Lv.%d  |  GS: %d  |  %s  |  Infused: %d",
                    selectedEquip.level, selectedEquip.gearScore, selectedEquip.rarestatus.rare.name(), selectedEquip.infuseCount),
                    infoX, 192, new Color(210, 215, 225), 1);

            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 12f));
            theme.drawStylizedText(g2d, "Select a Gem Socket (#1 - #5):", rx, 232, new Color(185, 220, 255), 1);

            for (int i = 0; i < Equipment.MAX_GEM_SLOTS; i++) {
                Rectangle sr = socketSlotRects[i];
                GemSlot slot = selectedEquip.gemSlots[i];
                boolean isSel = (i == selectedSlotIndex);
                boolean isHov = sr.contains(mx, my);

                BufferedImage frame = (parent.gemSocketSlotImg != null) ? parent.gemSocketSlotImg : theme.bsSlotNormal;
                if (frame != null) g2d.drawImage(frame, sr.x, sr.y, sr.width, sr.height, null);

                if (!slot.unlocked) {
                    g2d.setColor(new Color(8, 10, 16, 170));
                    g2d.fillRoundRect(sr.x + 6, sr.y + 6, sr.width - 12, sr.height - 12, 8, 8);
                    g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 11f));
                    FontMetrics fm = g2d.getFontMetrics();
                    String lk = "LOCK";
                    theme.drawStylizedText(g2d, lk, sr.x + (sr.width - fm.stringWidth(lk)) / 2,
                            sr.y + (sr.height + fm.getAscent() - fm.getDescent()) / 2 + 2,
                            new Color(165, 170, 185), 1);
                } else if (slot.gem != null && slot.gem.image != null) {
                    g2d.drawImage(slot.gem.image, sr.x + 14, sr.y + 14, sr.width - 28, sr.height - 28, null);
                } else {
                    g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 20f));
                    FontMetrics fm = g2d.getFontMetrics();
                    theme.drawStylizedText(g2d, "+", sr.x + (sr.width - fm.stringWidth("+")) / 2,
                            sr.y + (sr.height + fm.getAscent() - fm.getDescent()) / 2,
                            new Color(120, 225, 255, 190), 1);
                }

                if (isSel || isHov) {
                    g2d.setColor(isSel ? new Color(255, 220, 90) : new Color(190, 160, 255, 180));
                    g2d.setStroke(new BasicStroke(isSel ? 2.2f : 1.4f));
                    g2d.drawRoundRect(sr.x + 1, sr.y + 1, sr.width - 2, sr.height - 2, 8, 8);
                    g2d.setStroke(new BasicStroke(1f));
                }

                g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 11f));
                theme.drawStylizedText(g2d, "#" + (i + 1), sr.x + 7, sr.y + 16, new Color(235, 235, 245), 2);
            }

            GemSlot activeSlot = selectedEquip.gemSlots[selectedSlotIndex];
            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
            if (!activeSlot.unlocked) {
                int coinCost = selectedEquip.getUnlockSlotCoinCost(selectedSlotIndex);
                int matId = selectedEquip.getUnlockSlotMaterialId(selectedSlotIndex);
                int matNeed = selectedEquip.getUnlockSlotMaterialCount(selectedSlotIndex);
                String costLine = (matId == -1)
                        ? String.format(java.util.Locale.ROOT, "Unlock Slot #%d: %d Coin", selectedSlotIndex + 1, coinCost)
                        : String.format(java.util.Locale.ROOT, "Unlock Slot #%d: %d Coin + %dx %s",
                                selectedSlotIndex + 1, coinCost, matNeed, getMaterialShortName(matId));
                boolean canPay = selectedEquip.canUnlockGemSlot(selectedSlotIndex, player.inventory);
                theme.drawStylizedText(g2d, costLine, rx, 346,
                        canPay ? new Color(125, 245, 165) : new Color(255, 120, 110), 1);
            } else if (activeSlot.gem != null) {
                String sockLine = String.format(java.util.Locale.ROOT, "%s (%s)  |  Unsocket: %dC + %dD",
                        activeSlot.gem.name, activeSlot.gem.getFormattedBonus(),
                        selectedEquip.getUnsocketCoinCost(activeSlot.gem),
                        selectedEquip.getUnsocketDustCost(activeSlot.gem));
                theme.drawStylizedText(g2d, fitText(g2d, sockLine, 436), rx, 346,
                        theme.getRarityColor(activeSlot.gem.rarestatus.rare), 1);
            } else {
                theme.drawStylizedText(g2d, "Slot #" + (selectedSlotIndex + 1) + " is ready for a Gem.",
                        rx, 346, new Color(145, 235, 255), 1);
            }

            if (selectedGem != null) {
                g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 12f));
                String gemLine = selectedEquip.isGemRarityAllowedForInfuse(selectedGem)
                        ? String.format(java.util.Locale.ROOT, "Socket: %dC+%dD  |  Infuse #%d: %dC+%dD+%dCore",
                                selectedEquip.getSocketCoinCost(selectedGem),
                                selectedEquip.getSocketDustCost(selectedGem),
                                selectedEquip.infuseCount + 1,
                                selectedEquip.getInfuseCoinCost(selectedGem),
                                selectedEquip.getInfuseDustCost(selectedGem),
                                selectedEquip.getInfuseCoreCost(selectedGem))
                        : String.format(java.util.Locale.ROOT, "Socket: %dC+%dD  |  Infuse Blocked (Gem > %s)",
                                selectedEquip.getSocketCoinCost(selectedGem),
                                selectedEquip.getSocketDustCost(selectedGem),
                                selectedEquip.rarestatus.rare.name());
                theme.drawStylizedText(g2d, fitText(g2d, gemLine, 436), rx, 372, new Color(225, 180, 255), 1);
            } else {
                g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 12f));
                theme.drawStylizedText(g2d, "Tip: Pick a Gem on the left to Socket or Infuse (<= Gear Rarity).",
                        rx, 372, new Color(175, 180, 195), 1);
            }
        }

        drawTitleButton(g2d, btnUnlockSlot,  "UNLOCK SLOT", mx, my, theme.btnAmber, new Color(255, 245, 175));
        drawTitleButton(g2d, btnSocketGem,   "SOCKET GEM",  mx, my, theme.btnGreen, Color.WHITE);
        drawTitleButton(g2d, btnUnsocketGem, "UNSOCKET",    mx, my, theme.btnRed, Color.WHITE);
        drawTitleButton(g2d, btnInfuseBase,  "INFUSE BASE", mx, my,
                theme.btnRedWide != null ? theme.btnRedWide : theme.btnDarkWide, new Color(235, 190, 255));

        if (theme.btnDarkWide != null) {
            theme.draw9Slice(g2d, theme.btnDarkWide, rx, 502, 436, 34, 8);
        }
        g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 12f));
        String fittedStatus = fitText(g2d, statusMessage, 408);
        int sw = g2d.getFontMetrics().stringWidth(fittedStatus);
        theme.drawStylizedText(g2d, fittedStatus, rx + (436 - sw) / 2, 523, statusColor, 1);

        BufferedImage bench = (parent.jewelerWorkbench != null) ? parent.jewelerWorkbench : theme.anvilImg;
        if (bench != null) {
            int bw = 104;
            int bh = (int) Math.round(bw * (bench.getHeight() / (double) bench.getWidth()));
            g2d.drawImage(bench, rx + (436 - bw) / 2, 540, bw, Math.min(76, bh), null);
        }
    }

    private void drawTitledSectionBox(Graphics2D g2d, int x, int y, int w, int h, String title) {
        if (theme.sectionBoxBg != null) {
            theme.draw9Slice(g2d, theme.sectionBoxBg, x, y, w, h, 38);
        }
        int hx = x + 22, hy = y + 14, hw = w - 44, hh = 32;
        if (theme.btnDarkWide != null) {
            theme.draw9Slice(g2d, theme.btnDarkWide, hx, hy, hw, hh, 8);
        }
        g2d.setFont(theme.fontTitle.deriveFont(Font.BOLD, 17f));
        FontMetrics fm = g2d.getFontMetrics();
        int tw = fm.stringWidth(title);
        int ty = hy + (hh + fm.getAscent() - fm.getDescent()) / 2 - 1;
        theme.drawStylizedText(g2d, title, hx + (hw - tw) / 2, ty, new Color(235, 195, 255), 4);
    }

    private void drawTitleButton(Graphics2D g2d, Rectangle r, String text, int mx, int my,
                                 BufferedImage btnImg, Color textColor) {
        boolean hover = r.contains(mx, my);
        theme.draw9SliceButton(g2d, r, "", btnImg, hover, textColor, 14f, 2);
        g2d.setFont(theme.fontTitle.deriveFont(Font.BOLD, 16f));
        FontMetrics fm = g2d.getFontMetrics();
        int tw = fm.stringWidth(text);
        int tx = r.x + (r.width - tw) / 2;
        int ty = r.y + (r.height + fm.getAscent() - fm.getDescent()) / 2 - 1;
        theme.drawStylizedText(g2d, text, tx, ty, textColor, 4);
    }

    private String fitText(Graphics2D g2d, String text, int maxWidth) {
        if (text == null) return "";
        FontMetrics fm = g2d.getFontMetrics();
        if (fm.stringWidth(text) <= maxWidth) return text;
        String ellipsis = "...";
        int len = text.length();
        while (len > 0 && fm.stringWidth(text.substring(0, len) + ellipsis) > maxWidth) {
            len--;
        }
        return text.substring(0, Math.max(0, len)) + ellipsis;
    }

    private String getMaterialShortName(int matId) {
        return switch (matId) {
            case 53 -> "Iron Scrap";
            case 54 -> "Enhance Stone";
            case 55 -> "Magic Dust";
            case 57 -> "Soul Core";
            default -> "Material";
        };
    }
}