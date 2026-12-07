package GameStates;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.imageio.ImageIO;
import Skill.ActiveSkill;
import Skill.SkillCategory;
import entities.Playertest;
import font.Fonts;
import items.Item;
import items.ItemRegistry;
import items.SkillScroll;
import main.gamepanel;

public class ScrollSellingState extends GameState {
    private final Playertest player;
    private final UITheme theme;
    private BufferedImage customBg;

    private static final int[][] PANEL_SCROLL_IDS = {
        { 105, 106 },
        { 107, 108, 111, 112, 113, 114 },
        { 109, 110 }
    };

    private final Map<Integer, SkillScroll> catalog = new LinkedHashMap<>();
    private int activePanel = 0;
    private int selectedScrollId = 105;
    private int hoverScrollId = -1;
    private int hoverTab = -1;
    private boolean antidoubleclick = false;
    private String feedbackMsg = "";
    private Color feedbackColor = new Color(140, 240, 175);
    private int feedbackTick = 0;

    private final Rectangle mainPanelRect = new Rectangle(56, 168, 1168, 338);
    private final Rectangle buyBtnRect = new Rectangle(915, 588, 275, 48);
    private final Rectangle closeBtnRect = new Rectangle(1108, 42, 114, 36);

    public ScrollSellingState(StateManager sm, gamepanel gp) {
        super(sm, gp);
        this.player = ((PlayState) sm.playstate).player;
        this.theme = new UITheme();
        loadCustomBg();
        loadCatalog();
    }

    private void loadCustomBg() {
        try (InputStream is = getClass().getResourceAsStream("/Inventory/scroll_shop_bg.png")) {
            if (is != null) {
                customBg = ImageIO.read(is);
            }
        } catch (Exception ignored) {
        }
    }

    private void loadCatalog() {
        catalog.clear();
        for (int[] group : PANEL_SCROLL_IDS) {
            for (int id : group) {
                Item it = ItemRegistry.createItem(id, 1);
                if (it instanceof SkillScroll sc) {
                    catalog.put(id, sc);
                }
            }
        }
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
        return new Rectangle(56 + tabIdx * (tabW + gap), 112, tabW, 46);
    }

    private int getColsInActivePanel() {
        int len = PANEL_SCROLL_IDS[activePanel].length;
        return (len <= 4) ? 2 : 3;
    }

    private Rectangle getCardRect(int indexInPanel) {
        int cols = getColsInActivePanel();
        int col = indexInPanel % cols;
        int row = indexInPanel / cols;
        int cardW = (cols == 2) ? 554 : 364;
        int cardH = (cols == 2) ? 142 : 94;
        int gapX = (cols == 2) ? 20 : 18;
        int gapY = (cols == 2) ? 16 : 14;
        int startX = mainPanelRect.x + 20;
        int startY = mainPanelRect.y + ((cols == 2) ? 18 : 14);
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
        hoverScrollId = -1;

        for (int t = 0; t < PANEL_SCROLL_IDS.length; t++) {
            if (getTabRect(t).contains(mx, my)) {
                hoverTab = t;
                break;
            }
        }

        int[] currentIds = PANEL_SCROLL_IDS[activePanel];
        for (int i = 0; i < currentIds.length; i++) {
            if (getCardRect(i).contains(mx, my)) {
                hoverScrollId = currentIds[i];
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

        for (int t = 0; t < PANEL_SCROLL_IDS.length; t++) {
            if (getTabRect(t).contains(mx, my)) {
                if (activePanel != t) {
                    activePanel = t;
                    if (PANEL_SCROLL_IDS[t].length > 0) {
                        selectedScrollId = PANEL_SCROLL_IDS[t][0];
                    }
                    feedbackMsg = "";
                    gp.playSound(entities.SoundURL.UI_CLICK);
                }
                return;
            }
        }

        int[] currentIds = PANEL_SCROLL_IDS[activePanel];
        for (int i = 0; i < currentIds.length; i++) {
            if (getCardRect(i).contains(mx, my)) {
                selectedScrollId = currentIds[i];
                gp.playSound(entities.SoundURL.UI_CLICK);
                return;
            }
        }

        if (buyBtnRect.contains(mx, my)) {
            attemptBuy(selectedScrollId);
        }
    }

    private boolean isSkillLearned(int skillId) {
        if (player == null || player.smng == null) return false;
        ActiveSkill sk = player.smng.skillDatabase.get(skillId);
        return sk != null && sk.learned;
    }

    private boolean hasScrollInBag(int scrollId) {
        if (player == null || player.inventory == null) return false;
        for (Item it : player.inventory.items) {
            if (it != null && it.id == scrollId) return true;
        }
        return false;
    }

    private void attemptBuy(int scrollId) {
        SkillScroll sc = catalog.get(scrollId);
        if (sc == null || player == null || player.inventory == null) return;

        if (isSkillLearned(sc.targetSkillId)) {
            gp.playSound(entities.SoundURL.UI_ERROR);
            setFeedback("You already learned this skill!", new Color(255, 195, 95));
            return;
        }
        if (hasScrollInBag(scrollId)) {
            gp.playSound(entities.SoundURL.UI_ERROR);
            setFeedback("Already in your bag — open Inventory [B] to consume it!", new Color(255, 195, 95));
            return;
        }
        if (player.inventory.coin < sc.priceCoin || player.inventory.gem < sc.priceGem) {
            gp.playSound(entities.SoundURL.UI_ERROR);
            setFeedback("Not enough Coin or Gem!", new Color(255, 105, 105));
            return;
        }

        Item bought = ItemRegistry.createItem(scrollId, 1);
        if (bought == null || !player.inventory.addItem(bought)) {
            gp.playSound(entities.SoundURL.UI_ERROR);
            setFeedback("Inventory is full!", new Color(255, 105, 105));
            return;
        }

        player.inventory.coin -= sc.priceCoin;
        player.inventory.gem -= sc.priceGem;
        gp.playSound(entities.SoundURL.SHOP_BUY);
        setFeedback("Purchased [" + sc.name + "]! Use it in Inventory [B] to learn.", new Color(120, 245, 165));
    }

    private void setFeedback(String msg, Color col) {
        this.feedbackMsg = msg;
        this.feedbackColor = col;
        this.feedbackTick = 180;
    }

    @Override
    public void draw(Graphics g) {
        if (smg.playstate != null) {
            smg.playstate.draw(g);
        }

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        g2d.setColor(new Color(6, 8, 16, 200));
        g2d.fillRect(0, 0, gp.width, gp.height);

        if (customBg != null) {
            g2d.drawImage(customBg, 0, 0, gp.width, gp.height, null);
        } else if (theme.panelBg != null) {
            g2d.drawImage(theme.panelBg, 0, 0, gp.width, gp.height, null);
        }

        Font titleFont = Fonts.get(Fonts.font1, Font.BOLD, 24f);
        Font cardTitleFont = Fonts.get(Fonts.font1, Font.BOLD, 16f);
        Font bodyFont = Fonts.get(Fonts.font1, Font.PLAIN, 14f);
        Font boldFont = Fonts.get(Fonts.font1, Font.BOLD, 13f);
        Font smallFont = Fonts.get(Fonts.font1, Font.BOLD, 12f);

        g2d.setFont(titleFont);
        theme.drawStylizedText(g2d, "VAELEN'S ARCANE ARCHIVE", 58, 68, new Color(255, 224, 132), 3);

        g2d.setFont(Fonts.get(Fonts.font1, Font.BOLD, 15f));
        String wallet = "COIN: " + player.inventory.coin + "   |   GEM: " + player.inventory.gem;
        theme.drawStylizedText(g2d, wallet, 790, 66, new Color(255, 232, 140), 2);

        boolean closeHov = closeBtnRect.contains(gp.mouseHandler.mouseX, gp.mouseHandler.mouseY);
        theme.draw9SliceButton(g2d, closeBtnRect, "CLOSE [ESC]", theme.btnRedWide, closeHov, Color.WHITE, 12f, 2);

        SkillCategory[] cats = SkillCategory.values();
        for (int t = 0; t < cats.length && t < PANEL_SCROLL_IDS.length; t++) {
            Rectangle tab = getTabRect(t);
            boolean isActive = (t == activePanel);
            boolean isHov = (t == hoverTab);
            BufferedImage tabBg = isActive
            ? (theme.btnAmber != null ? theme.btnAmber : theme.btnGreen)
            : (theme.btnDarkWide != null ? theme.btnDarkWide : theme.sectionBoxBg);
            theme.draw9SliceButton(g2d, tab, cats[t].displayName.toUpperCase() + " (" + PANEL_SCROLL_IDS[t].length + ")",
            tabBg, isHov, isActive ? new Color(255, 245, 195) : cats[t].accentColor, 16f, 2);
            if (isActive) {
                g2d.setColor(cats[t].accentColor);
                g2d.drawRoundRect(tab.x + 2, tab.y + 2, tab.width - 4, tab.height - 4, 10, 10);
            }
        }

        SkillCategory activeCat = cats[Math.min(activePanel, cats.length - 1)];
        BufferedImage secBg = (theme.sectionBoxBg != null) ? theme.sectionBoxBg : theme.tooltipBg;
        theme.draw9Slice(g2d, secBg, mainPanelRect.x, mainPanelRect.y, mainPanelRect.width, mainPanelRect.height, 20);
        g2d.setColor(new Color(activeCat.accentColor.getRed(), activeCat.accentColor.getGreen(), activeCat.accentColor.getBlue(), 145));
        g2d.drawRoundRect(mainPanelRect.x + 2, mainPanelRect.y + 2, mainPanelRect.width - 4, mainPanelRect.height - 4, 12, 12);

        int[] currentIds = PANEL_SCROLL_IDS[activePanel];
        for (int i = 0; i < currentIds.length; i++) {
            int sid = currentIds[i];
            SkillScroll sc = catalog.get(sid);
            if (sc == null) continue;

            Rectangle card = getCardRect(i);
            boolean isSel = (sid == selectedScrollId);
            boolean isHov = (sid == hoverScrollId);
            boolean learned = isSkillLearned(sc.targetSkillId);
            boolean owned = hasScrollInBag(sid);

            BufferedImage cardBg = isSel
            ? (theme.btnAmber != null ? theme.btnAmber : theme.btnRedWide)
            : (theme.btnDarkWide != null ? theme.btnDarkWide : theme.sectionBoxBg);
            theme.draw9Slice(g2d, cardBg, card.x, card.y, card.width, card.height, 14);

            if (isSel || isHov) {
                g2d.setColor(isSel ? new Color(255, 225, 110, 230) : new Color(200, 215, 255, 140));
                g2d.drawRoundRect(card.x + 1, card.y + 1, card.width - 2, card.height - 2, 10, 10);
            }

            boolean compact = (getColsInActivePanel() == 3);
            int slotSize = compact ? 56 : 72;
            int iconSize = compact ? 38 : 48;
            int slotX = card.x + (compact ? 12 : 16);
            int slotY = card.y + (card.height - slotSize) / 2;
            int iconX = slotX + (slotSize - iconSize) / 2;
            int iconY = slotY + (slotSize - iconSize) / 2;
            int textX = slotX + slotSize + (compact ? 12 : 16);

            BufferedImage slotImg = theme.getRaritySlotImage(sc.rarestatus.rare);
            if (slotImg != null) {
                g2d.drawImage(slotImg, slotX, slotY, slotSize, slotSize, null);
            }
            if (sc.image != null) {
                g2d.drawImage(sc.image, iconX, iconY, iconSize, iconSize, null);
            }

            g2d.setFont(compact ? Fonts.get(Fonts.font1, Font.BOLD, 14f) : cardTitleFont);
            theme.drawStylizedText(g2d, sc.name, textX, card.y + (compact ? 30 : 44),
            learned ? new Color(130, 245, 175) : Color.WHITE, 2);

            String priceTxt = sc.priceCoin + " Coin" + (sc.priceGem > 0 ? (" + " + sc.priceGem + " Gem") : "");
            g2d.setFont(compact ? Fonts.get(Fonts.font1, Font.BOLD, 12f) : boldFont);
            theme.drawStylizedText(g2d, priceTxt, textX, card.y + (compact ? 53 : 74), new Color(255, 215, 100), 1);

            String statusTxt;
            Color statusCol;
            if (learned) {
                statusTxt = "LEARNED";
                statusCol = new Color(120, 245, 165);
            } else if (owned) {
                statusTxt = "IN BAG (CONSUME IN [B])";
                statusCol = new Color(135, 215, 255);
            } else if (sid == 105) {
                statusTxt = "* BUY FIRST - CORE AWAKENING";
                statusCol = new Color(100, 235, 255);
            } else {
                statusTxt = "AVAILABLE";
                statusCol = new Color(210, 215, 225);
            }
            g2d.setFont(compact ? Fonts.get(Fonts.font1, Font.BOLD, 11f) : smallFont);
            theme.drawStylizedText(g2d, statusTxt, textX, card.y + (compact ? 74 : 102), statusCol, 1);
        }

        BufferedImage bottomBg = (theme.sectionBoxBg != null) ? theme.sectionBoxBg : theme.tooltipBg;
        theme.draw9Slice(g2d, bottomBg, 56, 520, 1168, 146, 22);

        SkillScroll sel = catalog.get(selectedScrollId);
        if (sel != null) {
            BufferedImage slotImg = theme.getRaritySlotImage(sel.rarestatus.rare);
            if (slotImg != null) g2d.drawImage(slotImg, 82, 548, 76, 76, null);
            if (sel.image != null) g2d.drawImage(sel.image, 94, 560, 52, 52, null);

            g2d.setFont(Fonts.get(Fonts.font1, Font.BOLD, 20f));
            theme.drawStylizedText(g2d, sel.name + "  (" + sel.rarestatus.rare.name() + ")", 178, 566,
            new Color(255, 225, 125), 2);

            g2d.setFont(bodyFont);
            theme.drawStylizedText(g2d, sel.description, 178, 594, new Color(220, 224, 232), 1);

            if (feedbackTick > 0 && !feedbackMsg.isEmpty()) {
                g2d.setFont(Fonts.get(Fonts.font1, Font.BOLD, 14f));
                theme.drawStylizedText(g2d, feedbackMsg, 178, 632, feedbackColor, 1);
            } else {
                String priceFull = "Price: " + sel.priceCoin + " Coin"
                + (sel.priceGem > 0 ? (" + " + sel.priceGem + " Gem") : "");
                g2d.setFont(Fonts.get(Fonts.font1, Font.BOLD, 14f));
                theme.drawStylizedText(g2d, priceFull, 178, 632, new Color(255, 215, 100), 1);
            }

            boolean learned = isSkillLearned(sel.targetSkillId);
            boolean owned = hasScrollInBag(sel.id);
            boolean canAfford = player.inventory.coin >= sel.priceCoin && player.inventory.gem >= sel.priceGem;
            boolean btnHov = buyBtnRect.contains(gp.mouseHandler.mouseX, gp.mouseHandler.mouseY);

            String btnTxt = learned ? "ALREADY LEARNED" : (owned ? "IN INVENTORY [B]" : "BUY SCROLL");
            BufferedImage btnImg = (learned || owned) ? theme.btnDarkWide : (canAfford ? theme.btnGreen : theme.btnRedWide);
            theme.draw9SliceButton(g2d, buyBtnRect, btnTxt, btnImg, btnHov, Color.WHITE, 14f, 2);
        }
    }
}
