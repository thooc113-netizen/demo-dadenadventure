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

public class TutorialNpc extends Npc {
    public TutorialNpc(int offsetx, int offsety, int drawx, int drawy, Entity e, gamepanel gp) {
        super(offsetx, offsety, drawx, drawy, new GetImageClass().loadTutorialNpc(), e, gp);
        this.name = "Elder Mycel";
        this.vfxscale = 1.0;
        this.drawScale = 1.35;
        this.speed = 8;
        this.anchorBottom = true;
    }

    @Override
    public void triggerState() {
        if (!(gp.smg.currentstate instanceof GameStates.PlayState ps)) return;
        gp.playSound(entities.SoundURL.NPC_GREET_CHIME);

        java.awt.image.BufferedImage portrait = (this.vfxeffect != null && this.vfxeffect.length > 0)
            ? cropPortrait(this.vfxeffect[0], 8, 8, 48, 48)
            : null;

        dialogue.DialogueNode root = new dialogue.DialogueNode(
            this.name,
            "Chỉ có thép thôi thì không cứu nổi ngươi đâu—thung lũng này vẫn nhớ mùi máu của những kẻ liều lĩnh. Trước khi bước vào bóng tối, để ta chỉ cho ngươi cách hòa Linh Hồn vào lưỡi kiếm.",
            portrait
        ).withVoice(entities.SoundURL.VOICE_TUTORIAL_NPC);
        root.addChoice("Xem Hướng Dẫn", () -> gp.smg.changeState(gp.smg.tutorialState));
        root.addChoice("Rời Đi", null);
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
                : 64;
            int screenX = this.drawx - gp.cameraX;
            int topY = (this.drawy - gp.cameraY) - spriteH;

            int nameWidth = fm.stringWidth(npcName);
            int nameX = screenX - nameWidth / 2;
            int nameY = topY - 30;

            g2.setColor(Color.BLACK);
            g2.drawString(npcName, nameX + 1, nameY + 1);
            g2.setColor(new Color(145, 240, 175));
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
