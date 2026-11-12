package GameStates;

import java.awt.*;
import java.awt.image.BufferedImage;

import entities.Playertest;
import main.gamepanel;

public class InventoryState extends GameState {

    public enum InventoryTabState {
        EQUIPMENT,
        ACTIVE_SKILL,
        PASSIVE_SKILL
    }

    public InventoryTabState state = InventoryTabState.EQUIPMENT;

    private final Playertest player;
    private final UITheme theme;

    // 3 thành phần con đã được đóng gói riêng biệt
    private final EquipmentPanel equipmentPanel;
    private final ActiveSkillPanel activeSkillPanel;
    private final PassiveSkillPanel passiveSkillPanel;

    private int mx, my;
    private boolean antidoubleclick = false;

    // 3 nút chuyển Tab trên cùng (GIỮ NGUYÊN TỌA ĐỘ 100%)
    private final Rectangle tabEquipRect   = new Rectangle(85, 78-50, 175+60, 36+20);
    private final Rectangle tabActiveRect  = new Rectangle(275+100+60+40, 78-50, 175+60, 36+20);
    private final Rectangle tabPassiveRect = new Rectangle(465+200+120+80, 78-50, 175+60, 36+20);

    public InventoryState(StateManager sm, gamepanel gp, Playertest player) {
        super(sm, gp);
        this.player = player;
        this.theme = new UITheme();

        this.equipmentPanel = new EquipmentPanel(player, gp, theme);
        this.activeSkillPanel = new ActiveSkillPanel(player, gp, theme);
        this.passiveSkillPanel = new PassiveSkillPanel(player, gp, theme);
    }

    @Override
    public void update() {
        // 1. Phần chung: Thoát bằng phím B & cập nhật chuột
        if (gp.keyHandler.inventory) {
            gp.keyHandler.inventory = false;
            smg.changeState(smg.playstate);
            return;
        }
        mx = gp.mouseHandler.mouseX;
        my = gp.mouseHandler.mouseY;

        // 2. Phần riêng: Update theo từng Enum State
        if (state == InventoryTabState.EQUIPMENT) {
            equipmentPanel.update(mx, my);
        } else if (state == InventoryTabState.ACTIVE_SKILL) {
            activeSkillPanel.update(mx, my);
        } else if (state == InventoryTabState.PASSIVE_SKILL) {
            passiveSkillPanel.update(mx, my);
        }

        // 3. Trigger chuột chung
        if (gp.mouseHandler.mouseClicked && gp.mouseHandler.mouseClicked != antidoubleclick) {
            handleMouseClick(mx, my);
        }
        antidoubleclick = gp.mouseHandler.mouseClicked;
    }

    private void handleMouseClick(int mx, int my) {
        // Kiểm tra chuyển Tab trước
        if (tabEquipRect.contains(mx, my)) {
            state = InventoryTabState.EQUIPMENT;
            gp.playSound(18);
            return;
        }
        if (tabActiveRect.contains(mx, my)) {
            state = InventoryTabState.ACTIVE_SKILL;
            gp.playSound(18);
            return;
        }
        if (tabPassiveRect.contains(mx, my)) {
            state = InventoryTabState.PASSIVE_SKILL;
            gp.playSound(18);
            return;
        }

        // Chuyển tiếp sự kiện Click cho đúng Panel đang mở
        if (state == InventoryTabState.EQUIPMENT) {
            equipmentPanel.handleMouseClick(mx, my);
        } else if (state == InventoryTabState.ACTIVE_SKILL) {
            activeSkillPanel.handleMouseClick(mx, my);
        } else if (state == InventoryTabState.PASSIVE_SKILL) {
            passiveSkillPanel.handleMouseClick(mx, my);
        }
    }

    @Override
    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        // 1. Phần chung: Vẽ nền mờ, khung chính và thanh Tab
        g2d.setColor(new Color(0, 0, 0, 18));
        g2d.fillRect(0, 0, gp.width, gp.height);
        if (state != InventoryTabState.PASSIVE_SKILL && theme.panelBg != null) {
            g2d.drawImage(theme.panelBg, 0, 0, gp.width, gp.height, null);
        }

        // Chèn ảnh button 9-slice vào 3 nút Tab (đang chọn dùng btnRedWide nổi bật, chưa chọn dùng btnDarkWide)
        BufferedImage activeBtnImg = (theme.btnRedWide != null) ? theme.btnRedWide : theme.button1;
        BufferedImage idleBtnImg   = (theme.btnDarkWide != null) ? theme.btnDarkWide : theme.button1;

        drawTabButton(g2d, tabEquipRect, "EQUIPMENT", state == InventoryTabState.EQUIPMENT,
                state == InventoryTabState.EQUIPMENT ? activeBtnImg : idleBtnImg);
        drawTabButton(g2d, tabActiveRect, "ACTIVE SKILL", state == InventoryTabState.ACTIVE_SKILL,
                state == InventoryTabState.ACTIVE_SKILL ? activeBtnImg : idleBtnImg);
        drawTabButton(g2d, tabPassiveRect, "PASSIVE SKILL", state == InventoryTabState.PASSIVE_SKILL,
                state == InventoryTabState.PASSIVE_SKILL ? activeBtnImg : idleBtnImg);

        // 2. Phần riêng: Draw theo từng Enum State
        if (state == InventoryTabState.EQUIPMENT) {
            equipmentPanel.draw(g2d, mx, my);
        } else if (state == InventoryTabState.ACTIVE_SKILL) {
            activeSkillPanel.draw(g2d, mx, my);
        } else if (state == InventoryTabState.PASSIVE_SKILL) {
            passiveSkillPanel.draw(g2d, mx, my);
        }
    }

    private void drawTabButton(Graphics2D g2d, Rectangle rect, String text, boolean active, BufferedImage slot) {
        boolean hovered = rect.contains(mx, my);
        Color textColor = active ? new Color(255, 235, 120) : (hovered ? Color.WHITE : new Color(205, 210, 220));
        theme.draw9SliceButton(g2d, rect, text, slot, hovered, textColor, 15f, active ? 2 : 1);
    }
}