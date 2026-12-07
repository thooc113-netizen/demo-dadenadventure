package GameStates;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;
import Skill.ActiveSkill;
import Skill.SkillCategory;
import entities.Playertest;
import main.gamepanel;

public class ActiveSkillPanel {
    private static final int SOUL_RELEASE_ID = 5;

    private final Playertest player;
    private final gamepanel gp;
    private final UITheme theme;

    private SkillCategory selectedCategory = SkillCategory.SOUL_SKILL;
    private int selectedSkillId = SOUL_RELEASE_ID;
    private int hoverSkillId = -1;
    private int hoverEquippedSlot = -1;
    private int hoverCategoryIdx = -1;

    private final int LIST_START_X;
    private final Rectangle upgradeBtnRect = new Rectangle(130, 594, 370, 44);
    private final Rectangle[] loadoutRects = {
        new Rectangle(128, 198, 56, 56),
        new Rectangle(228, 198, 56, 56),
        new Rectangle(328, 198, 56, 56),
        new Rectangle(428, 198, 56, 56),
        new Rectangle(128, 278, 56, 56),
        new Rectangle(228, 278, 56, 56),
        new Rectangle(328, 278, 56, 56),
        new Rectangle(428, 278, 56, 56)
    };

    public ActiveSkillPanel(Playertest player, gamepanel gp, UITheme theme) {
        this.player = player;
        this.gp = gp;
        this.theme = theme;
        this.LIST_START_X = gp.width / 2 + 50;
        selectFirstInCategory(selectedCategory);
    }

    private Rectangle getCategoryTabRect(int idx) {
        int tabW = 156;
        int gap = 11;
        return new Rectangle(LIST_START_X + idx * (tabW + gap), 138, tabW, 38);
    }

    private int getListCols(int count) {
        return (count <= 4) ? 1 : 2;
    }

    private Rectangle getSkillCardRect(int index, int totalCount) {
        int cols = getListCols(totalCount);
        if (cols == 1) {
            return new Rectangle(LIST_START_X, 195 + index * 108, 490, 94);
        }
        int col = index % 2;
        int row = index / 2;
        int cardW = 238;
        int cardH = 82;
        int gapX = 14;
        int gapY = 12;
        return new Rectangle(LIST_START_X + col * (cardW + gapX), 195 + row * (cardH + gapY), cardW, cardH);
    }

    private void selectFirstInCategory(SkillCategory cat) {
        List<ActiveSkill> list = player.smng.getLearnedSkillsByCategory(cat);
        if (!list.isEmpty()) {
            selectedSkillId = list.get(0).id;
        } else {
            selectedSkillId = -1;
        }
    }

    private boolean isGateOpen() {
        return player != null && player.smng != null && player.smng.isSoulReleaseUnlocked();
    }

    public void update(int mx, int my) {
        hoverSkillId = -1;
        hoverEquippedSlot = -1;
        hoverCategoryIdx = -1;

        boolean unlockedGate = isGateOpen();
        if (!unlockedGate) {
            selectedCategory = SkillCategory.SOUL_SKILL;
            ActiveSkill sr = player.smng.skillDatabase.get(SOUL_RELEASE_ID);
            selectedSkillId = (sr != null && sr.learned) ? SOUL_RELEASE_ID : -1;
        } else if (selectedSkillId == -1) {
            selectFirstInCategory(selectedCategory);
        }

        SkillCategory[] cats = SkillCategory.values();
        for (int i = 0; i < cats.length; i++) {
            if (!unlockedGate && cats[i] != SkillCategory.SOUL_SKILL) continue;
            if (getCategoryTabRect(i).contains(mx, my)) {
                hoverCategoryIdx = i;
                break;
            }
        }

        List<ActiveSkill> list = player.smng.getLearnedSkillsByCategory(selectedCategory);
        for (int i = 0; i < list.size(); i++) {
            ActiveSkill sk = list.get(i);
            if (!unlockedGate && sk.id != SOUL_RELEASE_ID) continue;
            if (getSkillCardRect(i, list.size()).contains(mx, my)) {
                hoverSkillId = sk.id;
                break;
            }
        }

        if (unlockedGate) {
            for (int s = 0; s < loadoutRects.length; s++) {
                if (loadoutRects[s].contains(mx, my)) {
                    hoverEquippedSlot = s;
                    break;
                }
            }
        }
    }

    public void handleMouseClick(int mx, int my) {
        boolean unlockedGate = isGateOpen();

        SkillCategory[] cats = SkillCategory.values();
        for (int i = 0; i < cats.length; i++) {
            if (getCategoryTabRect(i).contains(mx, my)) {
                if (!unlockedGate && cats[i] != SkillCategory.SOUL_SKILL) {
                    gp.playSound(entities.SoundURL.UI_ERROR);
                    return;
                }
                if (selectedCategory != cats[i]) {
                    selectedCategory = cats[i];
                    selectFirstInCategory(selectedCategory);
                }
                gp.playSound(entities.SoundURL.UI_CLICK);
                return;
            }
        }

        List<ActiveSkill> list = player.smng.getLearnedSkillsByCategory(selectedCategory);
        for (int i = 0; i < list.size(); i++) {
            if (getSkillCardRect(i, list.size()).contains(mx, my)) {
                ActiveSkill clicked = list.get(i);
                if (!unlockedGate && clicked.id != SOUL_RELEASE_ID) {
                    gp.playSound(entities.SoundURL.UI_ERROR);
                    return;
                }
                selectedSkillId = clicked.id;
                gp.playSound(entities.SoundURL.UI_CLICK);
                return;
            }
        }

        if (upgradeBtnRect.contains(mx, my)) {
            if (!unlockedGate && selectedSkillId != SOUL_RELEASE_ID) {
                gp.playSound(entities.SoundURL.UI_ERROR);
                return;
            }
            boolean ok = player.smng.unlockOrUpgradeSkill(selectedSkillId);
            gp.playSound(ok ? entities.SoundURL.SKILL_UPGRADE : entities.SoundURL.UI_ERROR);
            return;
        }

        for (int s = 0; s < loadoutRects.length; s++) {
            if (loadoutRects[s].contains(mx, my)) {
                if (!unlockedGate) {
                    gp.playSound(entities.SoundURL.UI_ERROR);
                    return;
                }
                ActiveSkill chosen = player.smng.skillDatabase.get(selectedSkillId);
                if (chosen != null && chosen.isUnlocked) {
                    player.smng.equipToSlot(s, selectedSkillId);
                    gp.playSound(entities.SoundURL.UI_CLICK);
                } else {
                    gp.playSound(entities.SoundURL.UI_ERROR);
                }
                return;
            }
        }
    }

    public void draw(Graphics2D g2d, int mx, int my) {
        boolean unlockedGate = isGateOpen();
        float pulse = (float) (0.5 + 0.5 * Math.sin(System.currentTimeMillis() * 0.005));

        g2d.setFont(theme.fontGothic.deriveFont(Font.BOLD, 24f));
        theme.drawStylizedText(g2d, "Active Skill Points: " + player.stats.activeSkillPoints,
        110, 160, new Color(100, 235, 255), 4);

        if (!unlockedGate) {
            ActiveSkill sr = player.smng.skillDatabase.get(SOUL_RELEASE_ID);
            String sealMsg = (sr != null && sr.learned)
            ? "SEALED: Unlock [Soul Release] to awaken your Soul & all Magic Arts"
            : "SEALED: Buy & consume [Scroll of Soul Release] from Vaelen (Fox NPC)";
            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 12f));
            theme.drawStylizedText(g2d, sealMsg, 110, 182, new Color(255, 195, 95), 1);
        }

        String[] keys = { "[1]", "[2]", "[3]", "[4]", "[5]", "[6]", "[R]", "[E]" };
        for (int s = 0; s < loadoutRects.length; s++) {
            Rectangle r = loadoutRects[s];
            ActiveSkill eq = (s < player.smng.equippedSlots.length) ? player.smng.equippedSlots[s] : null;
            BufferedImage slotImg = (unlockedGate && hoverEquippedSlot == s && theme.bsSlotSelected != null)
            ? theme.bsSlotSelected
            : (eq != null
            ? (theme.bsSlotGold != null ? theme.bsSlotGold : theme.slotEpic)
            : (theme.bsSlotNormal != null ? theme.bsSlotNormal : theme.slotBlank));

            if (slotImg != null) {
                g2d.drawImage(slotImg, r.x, r.y, r.width, r.height, null);
            }
            if (eq != null) {
                drawSkillIcon(g2d, eq, r.x + 8, r.y + 8, r.width - 16);
            }
            if (!unlockedGate) {
                g2d.setColor(new Color(8, 10, 18, 165));
                g2d.fillRoundRect(r.x + 3, r.y + 3, r.width - 6, r.height - 6, 8, 8);
                drawLockIcon(g2d, r.x + r.width / 2 - 7, r.y + r.height / 2 - 8, new Color(255, 185, 90, 210));
            }
            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 12f));
            theme.drawStylizedText(g2d, "Slot " + keys[s], r.x + 4, r.y + r.height + 14,
            unlockedGate ? Color.WHITE : new Color(130, 135, 150), 1);
            if (eq != null) {
                g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 11f));
                theme.drawStylizedText(g2d, "R." + eq.rank, r.x + 5, r.y + 14, new Color(255, 230, 90), 2);
            }
        }

        ActiveSkill sel = player.smng.skillDatabase.get(selectedSkillId);
        if (sel != null) {
            BufferedImage detailBoxImg = (theme.sectionBoxBg != null) ? theme.sectionBoxBg : theme.tooltipBg;
            theme.draw9Slice(g2d, detailBoxImg, 105, 362, 420, 290, 28);

            g2d.setFont(theme.fontGothic.deriveFont(Font.BOLD, 24f));
            String tag = sel.isUnlocked ? (" [Rank " + sel.rank + "/" + sel.maxRank + "]") : " [LOCKED]";
            theme.drawStylizedText(g2d, sel.name + tag, 129, 398, sel.themeColor, 4);

            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 12f));
            theme.drawStylizedText(g2d, "[ " + sel.category.displayName.toUpperCase() + " ]",
            129, 420, sel.category.accentColor, 1);

            g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 13f));
            drawWrappedLine(g2d, sel.description, 129, 440, 372, 17, Color.LIGHT_GRAY);

            if (sel.id == SOUL_RELEASE_ID) {
                g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 12f));
                Color gateCol = sel.isUnlocked ? new Color(110, 240, 190)
                : new Color(255, (int) (185 + 45 * pulse), 95);
                theme.drawStylizedText(g2d, "* Mandatory Awakening: Required to manifest Soul & cast any magic.",
                129, 478, gateCol, 1);
            }

            int req = sel.getRequiredSkillPoints();
            boolean isMax = sel.isUnlocked && sel.rank >= sel.maxRank;
            boolean canPay = player.stats.activeSkillPoints >= req;

            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
            theme.drawStylizedText(g2d, String.format("• DMG: %.0f%%  |  Pierce: %d  |  CD: %.1fs",
            sel.getCurrentDmgMulti() * 100f, sel.getCurrentPierce(), sel.getEffectiveCooldown(player) / 60f),
            129, 504, new Color(110, 240, 130), 1);
            theme.drawStylizedText(g2d, String.format("• Cost: %d Stamina  |  %d Soul",
            sel.getCurrentStaminaCost(), sel.getCurrentSoulCost()),
            129, 526, new Color(135, 215, 255), 1);

            if (!isMax) {
                theme.drawStylizedText(g2d, "Required Points: " + req + " SP", 129, 552,
                canPay ? new Color(255, 215, 70) : new Color(255, 85, 85), 1);
            }

            boolean btnHov = upgradeBtnRect.contains(mx, my);
            BufferedImage upgBtnImg = isMax
            ? theme.btnDarkWide
            : (canPay ? (sel.isUnlocked ? theme.btnAmber : theme.btnGreen) : theme.btnRedWide);
            String btnTxt = isMax ? "MAX RANK"
            : (!sel.isUnlocked ? "UNLOCK (" + req + " SP)" : "UPGRADE (" + req + " SP)");
            theme.draw9SliceButton(g2d, upgradeBtnRect, btnTxt, upgBtnImg, btnHov, Color.WHITE, 14f, 2);
        }

        SkillCategory[] cats = SkillCategory.values();
        for (int i = 0; i < cats.length; i++) {
            Rectangle tr = getCategoryTabRect(i);
            boolean tabLocked = (!unlockedGate && cats[i] != SkillCategory.SOUL_SKILL);
            boolean isSel = (selectedCategory == cats[i]);
            boolean isHov = (!tabLocked && hoverCategoryIdx == i);
            BufferedImage tabImg = isSel
            ? (theme.btnAmber != null ? theme.btnAmber : theme.btnGreen)
            : (theme.btnDarkWide != null ? theme.btnDarkWide : theme.sectionBoxBg);
            String label = tabLocked ? (cats[i].displayName + " [LOCK]") : cats[i].displayName;
            theme.draw9SliceButton(g2d, tr, label, tabImg, isHov,
            tabLocked ? new Color(130, 130, 145) : (isSel ? Color.WHITE : new Color(195, 205, 220)), 12f, 2);
            if (tabLocked) {
                g2d.setColor(new Color(8, 10, 16, 145));
                g2d.fillRoundRect(tr.x + 2, tr.y + 2, tr.width - 4, tr.height - 4, 8, 8);
            } else if (isSel) {
                g2d.setColor(cats[i].accentColor);
                g2d.drawRoundRect(tr.x + 1, tr.y + 1, tr.width - 2, tr.height - 2, 8, 8);
            }
        }

        List<ActiveSkill> list = player.smng.getLearnedSkillsByCategory(selectedCategory);
        if (list.isEmpty()) {
            BufferedImage emptyBg = (theme.sectionBoxBg != null) ? theme.sectionBoxBg : theme.tooltipBg;
            theme.draw9Slice(g2d, emptyBg, LIST_START_X, 195, 490, 110, 16);
            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 14f));
            theme.drawStylizedText(g2d, "No skills learned in [" + selectedCategory.displayName + "] yet.",
            LIST_START_X + 24, 240, new Color(210, 215, 230), 1);
            g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 13f));
            theme.drawStylizedText(g2d, "Visit Vaelen (Fox Scholar) in the sanctuary to buy Skill Scrolls.",
            LIST_START_X + 24, 266, new Color(145, 210, 240), 1);
        }
        for (int i = 0; i < list.size(); i++) {
            ActiveSkill sk = list.get(i);
            Rectangle card = getSkillCardRect(i, list.size());
            boolean cardLockedByGate = (!unlockedGate && sk.id != SOUL_RELEASE_ID);
            boolean isSel = (sk.id == selectedSkillId);
            boolean isHov = (!cardLockedByGate && sk.id == hoverSkillId);

            BufferedImage cardBg = isSel
            ? (theme.btnRedWide != null ? theme.btnRedWide : theme.btnAmber)
            : (theme.btnDarkWide != null ? theme.btnDarkWide : theme.sectionBoxBg);
            theme.draw9Slice(g2d, cardBg, card.x, card.y, card.width, card.height, 14);

            if (!unlockedGate && sk.id == SOUL_RELEASE_ID) {
                int glowAlpha = (int) (140 + 100 * pulse);
                g2d.setColor(new Color(100, 235, 255, glowAlpha));
                g2d.drawRoundRect(card.x + 1, card.y + 1, card.width - 2, card.height - 2, 10, 10);
            } else if (isSel || isHov) {
                g2d.setColor(isSel ? new Color(255, 215, 70, 220) : new Color(200, 210, 255, 140));
                g2d.drawRoundRect(card.x + 2, card.y + 2, card.width - 4, card.height - 4, 8, 8);
            }

            boolean compact = (getListCols(list.size()) == 2);
            int frameSize = compact ? 48 : 64;
            int iconSize = compact ? 34 : 48;
            int ix = card.x + (compact ? 10 : 18);
            int iy = card.y + (card.height - frameSize) / 2;
            int textX = ix + frameSize + (compact ? 10 : 16);

            BufferedImage iconFrame = sk.isUnlocked
            ? (theme.bsSlotGold != null ? theme.bsSlotGold : theme.slotRare)
            : (theme.bsSlotNormal != null ? theme.bsSlotNormal : theme.slotBlank);
            if (iconFrame != null) {
                g2d.drawImage(iconFrame, ix, iy, frameSize, frameSize, null);
            }
            drawSkillIcon(g2d, sk, ix + (frameSize - iconSize) / 2, iy + (frameSize - iconSize) / 2, iconSize);

            g2d.setFont(theme.fontCursed.deriveFont(Font.BOLD, compact ? 16f : 21f));
            theme.drawStylizedText(g2d, sk.name, textX, card.y + (compact ? 33 : 34),
            cardLockedByGate ? new Color(130, 135, 150) : (sk.isUnlocked ? sk.themeColor : Color.LIGHT_GRAY), compact ? 2 : 4);

            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, compact ? 11f : 13f));
            String st;
            Color stCol;
            if (cardLockedByGate) {
                st = compact ? "SEALED" : "SEALED • Requires Soul Release";
                stCol = new Color(255, 130, 110);
            } else if (sk.isUnlocked) {
                st = "Rank " + sk.rank + "/" + sk.maxRank;
                stCol = new Color(110, 240, 130);
            } else {
                st = compact ? ("Locked • " + sk.unlockCost + " SP") : ("Locked • Cost: " + sk.unlockCost + " SP");
                stCol = new Color(255, 185, 100);
            }
            theme.drawStylizedText(g2d, st, textX, card.y + (compact ? 54 : 58), stCol, 1);

            if (sk.id == SOUL_RELEASE_ID && !compact) {
                g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 11f));
                theme.drawStylizedText(g2d, "★ Core Awakening: Unlocks Soul & all Magic Skills",
                textX, card.y + 78, new Color(120, 235, 255), 1);
            }

            if (cardLockedByGate) {
                g2d.setColor(new Color(8, 10, 16, 145));
                g2d.fillRoundRect(card.x + 2, card.y + 2, card.width - 4, card.height - 4, 10, 10);
                drawLockIcon(g2d, card.x + card.width - 38, card.y + card.height / 2 - 10, new Color(255, 175, 95, 220));
            }
        }
    }

    private void drawLockIcon(Graphics2D g2d, int x, int y, Color col) {
        g2d.setColor(col);
        g2d.drawArc(x + 2, y, 10, 10, 0, 180);
        g2d.fillRoundRect(x, y + 6, 14, 11, 3, 3);
        g2d.setColor(new Color(18, 20, 30));
        g2d.fillRect(x + 6, y + 9, 2, 5);
    }

    private void drawSkillIcon(Graphics2D g2d, ActiveSkill sk, int x, int y, int size) {
        if (sk.icon != null) {
            g2d.drawImage(sk.icon, x, y, size, size, null);
        } else {
            g2d.setColor(new Color(sk.themeColor.getRed(), sk.themeColor.getGreen(), sk.themeColor.getBlue(), 180));
            g2d.fillOval(x + 6, y + 6, size - 12, size - 12);
            g2d.setColor(Color.WHITE);
            g2d.fillOval(x + size / 3, y + size / 3, size / 3, size / 3);
        }
    }

    private void drawWrappedLine(Graphics2D g2d, String text, int x, int y, int maxW, int lineH, Color color) {
        if (text == null || text.isEmpty()) return;
        FontMetrics fm = g2d.getFontMetrics();
        StringBuilder cur = new StringBuilder();
        int curY = y;
        for (String w : text.split(" ")) {
            String next = cur.length() == 0 ? w : cur + " " + w;
            if (fm.stringWidth(next) > maxW && cur.length() > 0) {
                theme.drawStylizedText(g2d, cur.toString(), x, curY, color, 1);
                cur = new StringBuilder(w);
                curY += lineH;
            } else {
                cur = new StringBuilder(next);
            }
        }
        if (cur.length() > 0) {
            theme.drawStylizedText(g2d, cur.toString(), x, curY, color, 1);
        }
    }
}
