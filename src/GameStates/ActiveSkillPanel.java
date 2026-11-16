package GameStates;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import Skill.ActiveSkill;
import entities.Playertest;
import main.gamepanel;

public class ActiveSkillPanel {
    private final Playertest player;
    private final gamepanel gp;
    private final UITheme theme;

    private int selectedSkillId = 1;
    private int hoverSkillId = -1;
    private int hoverEquippedSlot = -1;

    // GIỮ NGUYÊN TỌA ĐỘ CÁC NÚT & Ô KỸ NĂNG
    private final int LIST_START_X;
    private final Rectangle upgradeBtnRect = new Rectangle(130, 580, 370, 44);
    private final Rectangle[] loadoutRects = {
            new Rectangle(125, 215, 88, 88),
            new Rectangle(250, 215, 88, 88),
            new Rectangle(375, 215, 88, 88)
    };

    public ActiveSkillPanel(Playertest player, gamepanel gp, UITheme theme) {
        this.player = player;
        this.gp = gp;
        this.theme = theme;
        this.LIST_START_X = gp.width / 2 + 50;
    }

    private Rectangle getSkillCardRect(int index) {
        return new Rectangle(LIST_START_X, 195 + index * 108, 490, 94);
    }

    public void update(int mx, int my) {
        hoverSkillId = -1;
        hoverEquippedSlot = -1;

        List<Integer> ids = new ArrayList<>(player.smng.skillDatabase.keySet());
        for (int i = 0; i < ids.size(); i++) {
            if (getSkillCardRect(i).contains(mx, my)) {
                hoverSkillId = ids.get(i);
                break;
            }
        }
        for (int s = 0; s < 3; s++) {
            if (loadoutRects[s].contains(mx, my)) {
                hoverEquippedSlot = s;
                break;
            }
        }
    }

    public void handleMouseClick(int mx, int my) {
        List<Integer> ids = new ArrayList<>(player.smng.skillDatabase.keySet());
        for (int i = 0; i < ids.size(); i++) {
            if (getSkillCardRect(i).contains(mx, my)) {
                selectedSkillId = ids.get(i);
                gp.playSound(entities.SoundURL.UI_CLICK);
                return;
            }
        }

        if (upgradeBtnRect.contains(mx, my)) {
            boolean ok = player.smng.unlockOrUpgradeSkill(selectedSkillId);
            gp.playSound(ok ? entities.SoundURL.JEWELER_SOCKET : entities.SoundURL.UI_ERROR);
            return;
        }

        for (int s = 0; s < 3; s++) {
            if (loadoutRects[s].contains(mx, my)) {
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
        g2d.setFont(theme.fontTitle.deriveFont(Font.BOLD, 24f));
        theme.drawStylizedText(g2d, "Active Skill Points: " + player.stats.activeSkillPoints,
                110, 160, new Color(100, 235, 255), 4);

        // Vẽ 3 ô phím tắt U, I, O bằng khung slot viền đồng
        String[] keys = { "Slot 1 [U]", "Slot 2 [I]", "Slot 3 [O]" };
        for (int s = 0; s < 3; s++) {
            Rectangle r = loadoutRects[s];
            ActiveSkill eq = player.smng.equippedSlots[s];
            BufferedImage slotImg = (hoverEquippedSlot == s && theme.bsSlotSelected != null)
                    ? theme.bsSlotSelected
                    : (eq != null
                            ? (theme.bsSlotGold != null ? theme.bsSlotGold : theme.slotEpic)
                            : (theme.bsSlotNormal != null ? theme.bsSlotNormal : theme.slotBlank));

            if (slotImg != null) {
                g2d.drawImage(slotImg, r.x, r.y, r.width, r.height, null);
            }
            if (eq != null && eq.icon != null) {
                g2d.drawImage(eq.icon, r.x + 12, r.y + 12, r.width - 24, r.height - 24, null);
            }
            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
            theme.drawStylizedText(g2d, keys[s], r.x + 8, r.y + r.height + 20, Color.WHITE, 1);
            if (eq != null) {
                theme.drawStylizedText(g2d, "R." + eq.rank, r.x + 8, r.y + 18, new Color(255, 230, 90), 2);
            }
        }

        // Vẽ khung chi tiết & nút nâng cấp 9-slice bên trái
        ActiveSkill sel = player.smng.skillDatabase.get(selectedSkillId);
        if (sel != null) {
            BufferedImage detailBoxImg = (theme.sectionBoxBg != null) ? theme.sectionBoxBg : theme.tooltipBg;
            theme.draw9Slice(g2d, detailBoxImg, 105, 350, 420, 300, 28);

            g2d.setFont(theme.fontTitle.deriveFont(Font.BOLD, 24f));
            String tag = sel.isUnlocked ? (" [Rank " + sel.rank + "/" + sel.maxRank + "]") : " [LOCKED]";
            theme.drawStylizedText(g2d, sel.name + tag, 129, 392, sel.themeColor, 4);

            g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 14f));
            theme.drawStylizedText(g2d, sel.description, 129, 424, Color.LIGHT_GRAY, 1);

            int req = sel.getRequiredSkillPoints();
            boolean isMax = sel.isUnlocked && sel.rank >= sel.maxRank;
            boolean canPay = player.stats.activeSkillPoints >= req;

            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 14f));
            theme.drawStylizedText(g2d, String.format("• Damage: %.0f%%  |  Stamina: %d  |  Soul: %d",
                    sel.getCurrentDmgMulti() * 100f, sel.getCurrentStaminaCost(), sel.soulCost),
                    129, 465, new Color(110, 240, 130), 1);
            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 13f));
            theme.drawStylizedText(g2d, String.format("• DMG: %.0f%%  |  Pierce: %d  |  CD: %.1fs",
                    sel.getCurrentDmgMulti() * 100f, sel.getCurrentPierce(), sel.getEffectiveCooldown(player) / 60f),
                    129, 450, new Color(110, 240, 130), 1);
            theme.drawStylizedText(g2d, String.format("• Cost: %d Stamina  |  %d Soul",
                    sel.getCurrentStaminaCost(), sel.getCurrentSoulCost()),
                    129, 480, new Color(135, 215, 255), 1);

            if (!isMax) {
                theme.drawStylizedText(g2d, "Required Points: " + req + " SP", 129, 500,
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

        // Vẽ danh sách skill bên phải bằng khung thẻ 9-slice
        List<Integer> ids = new ArrayList<>(player.smng.skillDatabase.keySet());
        for (int i = 0; i < ids.size(); i++) {
            ActiveSkill sk = player.smng.skillDatabase.get(ids.get(i));
            Rectangle card = getSkillCardRect(i);
            boolean isSel = (sk.id == selectedSkillId);
            boolean isHov = (sk.id == hoverSkillId);

            BufferedImage cardBg = isSel
                    ? (theme.btnRedWide != null ? theme.btnRedWide : theme.btnAmber)
                    : (theme.btnDarkWide != null ? theme.btnDarkWide : theme.sectionBoxBg);
            theme.draw9Slice(g2d, cardBg, card.x, card.y, card.width, card.height, 14);

            if (isSel || isHov) {
                g2d.setColor(isSel ? new Color(255, 215, 70, 220) : new Color(200, 210, 255, 140));
                g2d.drawRoundRect(card.x + 2, card.y + 2, card.width - 4, card.height - 4, 8, 8);
            }

            int ix = card.x + 18, iy = card.y + 15;
            BufferedImage iconFrame = sk.isUnlocked
                    ? (theme.bsSlotGold != null ? theme.bsSlotGold : theme.slotRare)
                    : (theme.bsSlotNormal != null ? theme.bsSlotNormal : theme.slotBlank);
            if (iconFrame != null) {
                g2d.drawImage(iconFrame, ix, iy, 64, 64, null);
            }
            if (sk.icon != null) {
                g2d.drawImage(sk.icon, ix + 8, iy + 8, 48, 48, null);
            }

            g2d.setFont(theme.fontTitle.deriveFont(Font.BOLD, 21f));
            theme.drawStylizedText(g2d, sk.name, ix + 80, card.y + 36, sk.isUnlocked ? sk.themeColor : Color.LIGHT_GRAY,
                    4);

            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 14f));
            String st = sk.isUnlocked ? ("Rank " + sk.rank + "/" + sk.maxRank)
                    : ("Locked • Cost: " + sk.unlockCost + " SP");
            theme.drawStylizedText(g2d, st, ix + 80, card.y + 64,
                    sk.isUnlocked ? new Color(110, 240, 130) : new Color(255, 185, 100), 1);
        }
    }
}