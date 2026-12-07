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

public class Jeweler extends Npc {
    public Jeweler(int offsetx, int offsety, int drawx, int drawy, Entity e, gamepanel gp) {
        super(0, 0, drawx, drawy, new GetImageClass().loadJeweler(), e, gp);
        this.name = "Elara the Gemcrafter";
        this.vfxscale = 1.55;
        this.speed = 6;
        this.anchorBottom = true;
    }

    @Override
    public void triggerState() {
        if (!(gp.smg.currentstate instanceof GameStates.PlayState ps)) return;
        gp.playSound(entities.SoundURL.NPC_GREET_CHIME);

        java.awt.image.BufferedImage portrait = (this.vfxeffect != null && this.vfxeffect.length > 0) ? cropPortrait(this.vfxeffect[0], 88, 14, 70, 70) : null;
        dialogue.DialogueNode root = new dialogue.DialogueNode(
        this.name,
        "Đêm nay đá quý đang thì thầm. Lại gần đây, kẻ lữ hành—để xem thứ ánh sáng nào vẫn đang ngủ yên sau những vết sẹo của ngươi.",
        portrait
        ).withVoice(entities.SoundURL.VOICE_ELARA_GREET);
        root.addChoice("Khảm & Tinh luyện Ngọc", () -> gp.smg.changeState(gp.smg.jeweryState));
        root.addChoice("Nói chuyện", () -> {
            dialogue.DialogueNode lore1 = new dialogue.DialogueNode(
            this.name,
            "Ta không chọn căn hang trống trải này. Ta chỉ đi theo những tiếng vọng cuối cùng của khu rừng cổ đại, trước khi hoàng hôn bất tận nuốt chửng bầu trời.",
            portrait
            ).withVoice(entities.SoundURL.VOICE_ELARA_LORE_1);
            dialogue.DialogueNode lore2 = new dialogue.DialogueNode(
            this.name,
            "Lưỡi kiếm chỉ biết chém gục, nhưng ngọc đá biết cách trường tồn. Hãy để ta khảm ký ức rừng già vào giáp trụ của ngươi—và mang cơn thịnh nộ ấy ra chiến trường.",
            portrait
            ).withVoice(entities.SoundURL.VOICE_ELARA_LORE_2);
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
            g2.setColor(new Color(200, 150, 255));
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
