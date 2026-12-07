package NPC;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

import entities.Entity;
import entities.GetImageClass;
import font.Fonts;
import main.gamepanel;

public class BlackSmith extends Npc {

    private int lastAnvilSfxFrame = -1;

    public BlackSmith(int offsetx, int offsety, int drawx, int drawy, Entity e, gamepanel gp) {
        super(0, 0, drawx, drawy, new GetImageClass().loadBlacksmith(), e, gp);
        this.name = "Orik the Runesmith";
        this.vfxscale = 1.4;
        this.speed = 6;
        this.anchorBottom = true;
    }

    @Override
    public void update() {
        super.update();
        // Frame #2 la khoanh khac bua giang xuong de toa tia lua vang -> phat tieng sat ngan vang
        if (this.currentframe == 2 && lastAnvilSfxFrame != 2) {
            if (gp != null && p != null) {
                int dx = p.centerX - this.drawx;
                int dy = p.centerY - this.drawy;
                if (dx * dx + dy * dy <= 650 * 650) {
                    gp.playSound(entities.SoundURL.BLACKSMITH_FORGE);
                }
            }
        }
        lastAnvilSfxFrame = this.currentframe;
    }

    @Override
    public void triggerState() {
        if (!(gp.smg.currentstate instanceof GameStates.PlayState ps)) return;
        gp.playSound(entities.SoundURL.NPC_GREET_CHIME);

        java.awt.image.BufferedImage portrait = (this.vfxeffect != null && this.vfxeffect.length > 0) ? cropPortrait(this.vfxeffect[0], 114, 8, 70, 70) : null;
        dialogue.DialogueNode root = new dialogue.DialogueNode(
            this.name,
            "Nghe thấy tiếng búa ngân chứ? Chừng nào tay ta còn giáng xuống đe, bóng tối này vẫn chưa thắng nổi đâu. Đặt thanh kiếm của ngươi lên đây.",
            portrait
        ).withVoice(entities.SoundURL.VOICE_ORIK_GREET);
        root.addChoice("Rèn & Nâng cấp", () -> gp.smg.changeState(gp.smg.blacksmithstate));
        root.addChoice("Nói chuyện", () -> {
            dialogue.DialogueNode lore1 = new dialogue.DialogueNode(
                this.name,
                "Ta từng rèn kiếm cho cả một quân đoàn tiến vào The Botane. Không một ai trở về—chỉ có những mảnh cổ ngữ vỡ nát trôi dạt lại trước cửa lò.",
                portrait
            ).withVoice(entities.SoundURL.VOICE_ORIK_LORE_1);
            dialogue.DialogueNode lore2 = new dialogue.DialogueNode(
                this.name,
                "Thợ rèn không cầu nguyện cho bình yên; ta tôi luyện thép để kẻ khác sống sót qua cơn bão. Đưa ta sắt thô, ta sẽ trả lại ngươi một cơ hội sống.",
                portrait
            ).withVoice(entities.SoundURL.VOICE_ORIK_LORE_2);
            lore1.then(lore2);
            ps.dialogueManager.startDialogue(lore1);
        });
        root.addChoice("Rời đi", null);

        ps.dialogueManager.startDialogue(root);
    }

    @Override 
    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        super.draw(g2);

        if (drawtriggertext) {
            String interactText = "[E] Interact";
            String npcName = this.name;

            if (gp != null && Fonts.font1 != null) {
                g2.setFont(Fonts.get(Fonts.font1, Font.BOLD, 15f));
            } else {
                g2.setFont(new Font("Arial", Font.BOLD, 14));
            }

            FontMetrics fm = g2.getFontMetrics();
            int spriteH = (vfxeffect != null && currentframe >= 0 && currentframe < vfxeffect.length && vfxeffect[currentframe] != null)
                    ? (int) (vfxeffect[currentframe].getHeight() * (ignoreEntityScale ? 1.0 : e.scale) * drawScale / vfxscale)
                    : 80;
            int screenX = this.drawx - gp.cameraX;
            int topY = (this.drawy - gp.cameraY) - spriteH;

            int nameWidth = fm.stringWidth(npcName);
            int nameX = screenX - nameWidth / 2;
            int nameY = topY - 30;

            g2.setColor(Color.BLACK);
            g2.drawString(npcName, nameX + 1, nameY + 1);
            g2.setColor(new Color(255, 140, 0));
            g2.drawString(npcName, nameX, nameY);

            int textWidth = fm.stringWidth(interactText);
            int textX = screenX - textWidth / 2;
            int textY = topY - 12;

            g2.setColor(Color.BLACK);
            g2.drawString(interactText, textX + 1, textY + 1);
            g2.setColor(Color.YELLOW);
            g2.drawString(interactText, textX, textY);
        }
    }
}