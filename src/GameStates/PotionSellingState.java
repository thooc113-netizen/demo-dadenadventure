package GameStates;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import entities.Playertest;
import font.Fonts;
import items.Consumable;
import items.Item;
import items.ItemRegistry;
import items.Rarity;
import main.gamepanel;

public class PotionSellingState extends GameState {
    private final Playertest player;
    private final UITheme theme;
    private BufferedImage customBg;

    private static final String[] TAB_NAMES = {
        "VITALITY & STAMINA",
        "SOUL & UTILITY",
        "COMBAT ELIXIRS"
    };

    private static final Color[] TAB_COLORS = {
        new Color(255, 120, 140),
        new Color(115, 230, 255),
        new Color(255, 195, 95)
    };

    private static final int[][] PANEL_POTION_IDS = {
        { 201, 202, 203, 204, 205, 206, 207, 208, 209, 210 },
        { 211, 212, 213, 214, 215, 226, 227, 228, 229, 230 },
        { 216, 217, 218, 219, 220, 221, 222, 223, 224, 225 }
    };

    private static final class PotionEntry {
        final Consumable item;
        final int priceCoin;
        final int priceGem;
        final int matId;
        final int matQty;
        final String matShortName;

        PotionEntry(Consumable item, int priceCoin, int priceGem, int matId, int matQty, String matShortName) {
            this.item = item;
            this.priceCoin = priceCoin;
            this.priceGem = priceGem;
            this.matId = matId;
            this.matQty = matQty;
            this.matShortName = matShortName;
        }
    }

    private final Map<Integer, PotionEntry> catalog = new LinkedHashMap<>();
    private int activeTab = 0;
    private int selectedPotionId = 201;
    private int hoverPotionId = -1;
    private int hoverTab = -1;
    private int buyQty = 1;
    private boolean antidoubleclick = false;
    private String feedbackMsg = "";
    private Color feedbackColor = new Color(140, 240, 175);
    private int feedbackTick = 0;

    private final Rectangle mainPanelRect = new Rectangle(56, 166, 1168, 344);
    private final Rectangle qtyBtnRect = new Rectangle(760, 588, 138, 48);
    private final Rectangle buyBtnRect = new Rectangle(915, 588, 275, 48);
    private final Rectangle closeBtnRect = new Rectangle(1108, 42, 114, 36);

    public PotionSellingState(StateManager sm, gamepanel gp) {
        super(sm, gp);
        this.player = ((PlayState) sm.playstate).player;
        this.theme = new UITheme();
        loadCustomBg();
        loadCatalog();
    }

    private void loadCustomBg() {
        try (InputStream is = getClass().getResourceAsStream("/Inventory/potion_shop_bg.png")) {
            if (is != null) {
                customBg = ImageIO.read(is);
            }
        } catch (Exception ignored) {
        }
    }

    private void loadCatalog() {
        catalog.clear();
        for (int[] group : PANEL_POTION_IDS) {
            for (int id : group) {
                Item it = ItemRegistry.createItem(id, 1);
                if (it instanceof Consumable cons) {
                    int[] price = computePrice(id, cons.rarestatus.rare);
                    int matId = getBiomeMatForPotion(id, cons.rarestatus.rare);
                    int matQty = (matId > 0) ? (cons.rarestatus.rare == Rarity.rarity.LEGENDARY ? 2 : 1) : 0;
                    catalog.put(id, new PotionEntry(cons, price[0], price[1], matId, matQty, getShortMatName(matId)));
                }
            }
        }
    }

    private int getBiomeMatForPotion(int id, Rarity.rarity r) {
        if (r != Rarity.rarity.EPIC && r != Rarity.rarity.LEGENDARY) return -1;
        if (id >= 201 && id <= 210) return 231;
        if (id >= 216 && id <= 220) return 232;
        if (id >= 221 && id <= 225) return 233;
        return 234;
    }

    private String getShortMatName(int matId) {
        return switch (matId) {
            case 231 -> "Moss Core";
            case 232 -> "Ember Shard";
            case 233 -> "Obsidian Ore";
            case 234 -> "Spore Heart";
            default  -> "";
        };
    }

    private int[] computePrice(int id, Rarity.rarity r) {
        boolean isBuffOrSpecial = (id >= 216);
        return switch (r) {
            case COMMON    -> new int[] { isBuffOrSpecial ? 75 : 55, 0 };
            case UNCOMMON  -> new int[] { isBuffOrSpecial ? 200 : 160, 0 };
            case RARE      -> new int[] { isBuffOrSpecial ? 500 : 400, 0 };
            case EPIC      -> new int[] { isBuffOrSpecial ? 1050 : 900, 1 };
            case LEGENDARY -> new int[] { isBuffOrSpecial ? 2100 : 1800, isBuffOrSpecial ? 3 : 2 };
            default -> throw new IllegalArgumentException("Unexpected value: " + r);
        };
    }

    @Override
    public void enter() {
        antidoubleclick = gp.mouseHandler.mouseClicked;
        feedbackMsg = "";
        feedbackTick = 0;
        if (catalog.isEmpty()) {
            loadCatalog();
        }
    }

    private Rectangle getTabRect(int tabIdx) {
        int tabW = 376;
        int gap = 20;
        return new Rectangle(56 + tabIdx * (tabW + gap), 110, tabW, 46);
    }

    private Rectangle getCardRect(int indexInPanel) {
        int col = indexInPanel % 2;
        int row = indexInPanel / 2;
        int cardW = 554;
        int cardH = 58;
        int gapX = 20;
        int gapY = 7;
        int startX = mainPanelRect.x + 20;
        int startY = mainPanelRect.y + 13;
        return new Rectangle(startX + col * (cardW + gapX), startY + row * (cardH + gapY), cardW, cardH);
    }

    @Override
    public void update() {
        if (feedbackTick > 0) feedbackTick--;

        if (gp.keyHandler.esc || gp.keyHandler.inventory) {
            gp.keyHandler.esc = false;
            gp.keyHandler.inventory = false;
            if (smg.playstate instanceof PlayState ps) {
                save.SaveManager.save(ps);
            }
            smg.changeState(smg.playstate);
            return;
        }

        int mx = gp.mouseHandler.mouseX;
        int my = gp.mouseHandler.mouseY;
        hoverTab = -1;
        hoverPotionId = -1;

        for (int t = 0; t < TAB_NAMES.length; t++) {
            if (getTabRect(t).contains(mx, my)) {
                hoverTab = t;
                break;
            }
        }

        int[] currentIds = PANEL_POTION_IDS[activeTab];
        for (int i = 0; i < currentIds.length; i++) {
            if (getCardRect(i).contains(mx, my)) {
                hoverPotionId = currentIds[i];
                break;
            }
        }

        if (gp.mouseHandler.mouseClicked && !antidoubleclick) {
            handleMouseClick(mx, my);
        }
        antidoubleclick = gp.mouseHandler.mouseClicked;
    }

    private void handleMouseClick(int mx, int my) {
        if (closeBtnRect.contains(mx, my)) {
            gp.playSound(entities.SoundURL.UI_CLOSE);
            if (smg.playstate instanceof PlayState ps) {
                save.SaveManager.save(ps);
            }
            smg.changeState(smg.playstate);
            return;
        }

        for (int t = 0; t < TAB_NAMES.length; t++) {
            if (getTabRect(t).contains(mx, my)) {
                if (activeTab != t) {
                    activeTab = t;
                    selectedPotionId = PANEL_POTION_IDS[t][0];
                    feedbackMsg = "";
                    gp.playSound(entities.SoundURL.UI_CLICK);
                }
                return;
            }
        }

        int[] currentIds = PANEL_POTION_IDS[activeTab];
        for (int i = 0; i < currentIds.length; i++) {
            if (getCardRect(i).contains(mx, my)) {
                selectedPotionId = currentIds[i];
                gp.playSound(entities.SoundURL.UI_CLICK);
                return;
            }
        }

        if (qtyBtnRect.contains(mx, my)) {
            buyQty = (buyQty == 1) ? 5 : 1;
            gp.playSound(entities.SoundURL.UI_CLICK);
            return;
        }

        if (buyBtnRect.contains(mx, my)) {
            attemptBuy(selectedPotionId, buyQty);
        }
    }

    private int getCountInBag(int potionId) {
        if (player == null || player.inventory == null) return 0;
        int total = 0;
        for (Item it : player.inventory.items) {
            if (it instanceof Consumable cons && cons.id == potionId) {
                total += cons.count;
            }
        }
        return total;
    }

    private void attemptBuy(int potionId, int qty) {
        PotionEntry entry = catalog.get(potionId);
        if (entry == null || player == null || player.inventory == null) return;

        int totalCoin = entry.priceCoin * qty;
        int totalGem = entry.priceGem * qty;
        int totalMat = entry.matQty * qty;

        if (player.inventory.coin < totalCoin
        || player.inventory.gem < totalGem
        || (entry.matId > 0 && player.inventory.getMaterialCount(entry.matId) < totalMat)) {
            gp.playSound(entities.SoundURL.UI_ERROR);
            String need = (entry.matId > 0) ? ("Coin, Gem or " + entry.matShortName) : "Coin or Gem";
            setFeedback("Not enough " + need + "!", new Color(255, 105, 105));
            return;
        }

        Item created = ItemRegistry.createItem(potionId, 1);
        if (!(created instanceof Consumable bought)) return;
        bought.count = qty;

        if (!player.inventory.addItem(bought)) {
            gp.playSound(entities.SoundURL.UI_ERROR);
            setFeedback("Potions tab is full!", new Color(255, 105, 105));
            return;
        }

        player.inventory.coin -= totalCoin;
        player.inventory.gem -= totalGem;
        if (entry.matId > 0 && totalMat > 0) {
            player.inventory.consumeMaterial(entry.matId, totalMat);
        }
        gp.playSound(entities.SoundURL.SHOP_BUY);
        setFeedback("Purchased " + qty + "x [" + entry.item.name + "]!", new Color(120, 245, 165));
    }

    private void setFeedback(String msg, Color col) {
        this.feedbackMsg = msg;
        this.feedbackColor = col;
        this.feedbackTick = 180;
    }

    private Color getRarityColor(Rarity.rarity r) {
        return switch (r) {
            case COMMON    -> new Color(210, 215, 225);
            case UNCOMMON  -> new Color(115, 235, 145);
            case RARE      -> new Color(100, 185, 255);
            case EPIC      -> new Color(200, 125, 255);
            case LEGENDARY -> new Color(255, 195, 85);
            default -> throw new IllegalArgumentException("Unexpected value: " + r);
        };
    }

    @Override
    public void draw(Graphics g) {
        if (smg.playstate != null) {
            smg.playstate.draw(g);
        }

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        g2d.setColor(new Color(6, 10, 16, 200));
        g2d.fillRect(0, 0, gp.width, gp.height);

        if (customBg != null) {
            g2d.drawImage(customBg, 0, 0, gp.width, gp.height, null);
        } else if (theme.panelBg != null) {
            g2d.drawImage(theme.panelBg, 0, 0, gp.width, gp.height, null);
        }

        Font titleFont = Fonts.get(Fonts.font1, Font.BOLD, 24f);
        Font cardTitleFont = Fonts.get(Fonts.font1, Font.BOLD, 14f);
        Font bodyFont = Fonts.get(Fonts.font1, Font.PLAIN, 14f);
        Font boldFont = Fonts.get(Fonts.font1, Font.BOLD, 12f);

        g2d.setFont(titleFont);
        theme.drawStylizedText(g2d, "LYRA'S APOTHECARY", 58, 68, new Color(135, 245, 210), 3);

        g2d.setFont(Fonts.get(Fonts.font1, Font.BOLD, 15f));
        String wallet = "COIN: " + player.inventory.coin + "   |   GEM: " + player.inventory.gem;
        theme.drawStylizedText(g2d, wallet, 790, 66, new Color(255, 232, 140), 2);

        boolean closeHov = closeBtnRect.contains(gp.mouseHandler.mouseX, gp.mouseHandler.mouseY);
        theme.draw9SliceButton(g2d, closeBtnRect, "CLOSE [ESC]", theme.btnRedWide, closeHov, Color.WHITE, 12f, 2);

        for (int t = 0; t < TAB_NAMES.length; t++) {
            Rectangle tab = getTabRect(t);
            boolean isActive = (t == activeTab);
            boolean isHov = (t == hoverTab);
            BufferedImage tabBg = isActive
            ? (theme.btnAmber != null ? theme.btnAmber : theme.btnGreen)
            : (theme.btnDarkWide != null ? theme.btnDarkWide : theme.sectionBoxBg);
            theme.draw9SliceButton(g2d, tab, TAB_NAMES[t] + " (" + PANEL_POTION_IDS[t].length + ")",
            tabBg, isHov, isActive ? new Color(255, 245, 195) : TAB_COLORS[t], 15f, 2);
            if (isActive) {
                g2d.setColor(TAB_COLORS[t]);
                g2d.drawRoundRect(tab.x + 2, tab.y + 2, tab.width - 4, tab.height - 4, 10, 10);
            }
        }

        Color activeCol = TAB_COLORS[activeTab];
        BufferedImage secBg = (theme.sectionBoxBg != null) ? theme.sectionBoxBg : theme.tooltipBg;
        theme.draw9Slice(g2d, secBg, mainPanelRect.x, mainPanelRect.y, mainPanelRect.width, mainPanelRect.height, 20);
        g2d.setColor(new Color(activeCol.getRed(), activeCol.getGreen(), activeCol.getBlue(), 145));
        g2d.drawRoundRect(mainPanelRect.x + 2, mainPanelRect.y + 2, mainPanelRect.width - 4, mainPanelRect.height - 4, 12, 12);

        int[] currentIds = PANEL_POTION_IDS[activeTab];
        for (int i = 0; i < currentIds.length; i++) {
            int pid = currentIds[i];
            PotionEntry entry = catalog.get(pid);
            if (entry == null) continue;

            Rectangle card = getCardRect(i);
            boolean isSel = (pid == selectedPotionId);
            boolean isHov = (pid == hoverPotionId);
            int inBag = getCountInBag(pid);

            BufferedImage cardBg = isSel
            ? (theme.btnAmber != null ? theme.btnAmber : theme.btnRedWide)
            : (theme.btnDarkWide != null ? theme.btnDarkWide : theme.sectionBoxBg);
            theme.draw9Slice(g2d, cardBg, card.x, card.y, card.width, card.height, 10);

            if (isSel || isHov) {
                g2d.setColor(isSel ? new Color(135, 245, 210, 230) : new Color(200, 215, 255, 140));
                g2d.drawRoundRect(card.x + 1, card.y + 1, card.width - 2, card.height - 2, 8, 8);
            }

            BufferedImage slotImg = theme.getRaritySlotImage(entry.item.rarestatus.rare);
            if (slotImg != null) {
                g2d.drawImage(slotImg, card.x + 10, card.y + 6, 46, 46, null);
            }
            if (entry.item.image != null) {
                g2d.drawImage(entry.item.image, card.x + 16, card.y + 12, 34, 34, null);
            }

            g2d.setFont(cardTitleFont);
            theme.drawStylizedText(g2d, entry.item.name, card.x + 68, card.y + 25,
            getRarityColor(entry.item.rarestatus.rare), 2);

            String priceTxt = entry.priceCoin + "C" + (entry.priceGem > 0 ? (" + " + entry.priceGem + "G") : "") + (entry.matId > 0 ? (" + " + entry.matQty + " " + entry.matShortName) : "");
            g2d.setFont(boldFont);
            theme.drawStylizedText(g2d, priceTxt, card.x + 68, card.y + 45, new Color(255, 215, 100), 1);

            if (inBag > 0) {
                String bagTxt = "In Bag: " + inBag;
                g2d.setFont(boldFont);
                theme.drawStylizedText(g2d, bagTxt, card.x + card.width - 96, card.y + 35, new Color(135, 235, 195), 1);
            }
        }

        BufferedImage bottomBg = (theme.sectionBoxBg != null) ? theme.sectionBoxBg : theme.tooltipBg;
        theme.draw9Slice(g2d, bottomBg, 56, 522, 1168, 144, 22);

        PotionEntry sel = catalog.get(selectedPotionId);
        if (sel != null) {
            BufferedImage slotImg = theme.getRaritySlotImage(sel.item.rarestatus.rare);
            if (slotImg != null) g2d.drawImage(slotImg, 82, 550, 76, 76, null);
            if (sel.item.image != null) g2d.drawImage(sel.item.image, 94, 562, 52, 52, null);

            g2d.setFont(Fonts.get(Fonts.font1, Font.BOLD, 20f));
            theme.drawStylizedText(g2d, sel.item.name + "  (" + sel.item.rarestatus.rare.name() + ")", 178, 566,
            getRarityColor(sel.item.rarestatus.rare), 2);

            g2d.setFont(bodyFont);
            String desc = (sel.item.description != null) ? sel.item.description : "Restores vitality or grants combat blessing.";
            theme.drawStylizedText(g2d, desc, 178, 594, new Color(220, 224, 232), 1);

            int totalCoin = sel.priceCoin * buyQty;
            int totalGem = sel.priceGem * buyQty;
            int totalMat = sel.matQty * buyQty;
            if (feedbackTick > 0 && !feedbackMsg.isEmpty()) {
                g2d.setFont(Fonts.get(Fonts.font1, Font.BOLD, 14f));
                theme.drawStylizedText(g2d, feedbackMsg, 178, 632, feedbackColor, 1);
            } else {
                String priceFull = "Total (" + buyQty + "x): " + totalCoin + " Coin"
                + (totalGem > 0 ? (" + " + totalGem + " Gem") : "")
                + (sel.matId > 0 ? (" + " + totalMat + " " + sel.matShortName
                + " (Have: " + player.inventory.getMaterialCount(sel.matId) + ")") : "");
                g2d.setFont(Fonts.get(Fonts.font1, Font.BOLD, 14f));
                theme.drawStylizedText(g2d, priceFull, 178, 632, new Color(255, 215, 100), 1);
            }

            boolean qtyHov = qtyBtnRect.contains(gp.mouseHandler.mouseX, gp.mouseHandler.mouseY);
            theme.draw9SliceButton(g2d, qtyBtnRect, "QTY: x" + buyQty,
            theme.btnDarkWide != null ? theme.btnDarkWide : theme.sectionBoxBg, qtyHov, new Color(180, 235, 255), 14f, 2);

            boolean canAfford = player.inventory.coin >= totalCoin
            && player.inventory.gem >= totalGem
            && (sel.matId <= 0 || player.inventory.getMaterialCount(sel.matId) >= totalMat);
            boolean btnHov = buyBtnRect.contains(gp.mouseHandler.mouseX, gp.mouseHandler.mouseY);
            BufferedImage btnImg = canAfford ? theme.btnGreen : theme.btnRedWide;
            theme.draw9SliceButton(g2d, buyBtnRect, "BUY x" + buyQty, btnImg, btnHov, Color.WHITE, 14f, 2);
        }
    }
}
