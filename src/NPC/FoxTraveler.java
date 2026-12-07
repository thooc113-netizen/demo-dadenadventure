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

public class FoxTraveler extends Npc {
    public FoxTraveler(int offsetx, int offsety, int drawx, int drawy, Entity e, gamepanel gp) {
        super(offsetx, offsety, drawx, drawy, new GetImageClass().loadFoxTraveler(), e, gp);
        this.name = "Vaelen the Wandering Scholar";
        this.vfxscale = 2.6;
        this.speed = 3;
        this.anchorBottom = true;
    }

    @Override
    public void triggerState() {
        if (!(gp.smg.currentstate instanceof GameStates.PlayState ps)) return;
        gp.playSound(entities.SoundURL.NPC_GREET_CHIME);

        java.awt.image.BufferedImage portrait = (this.vfxeffect != null && this.vfxeffect.length > 0) ? cropPortrait(this.vfxeffect[0], 40, 44, 80, 80) : null;
        dialogue.DialogueNode root = new dialogue.DialogueNode(
        this.name,
        "Gió từ những tàn tích cổ lại thổi qua trang giấy cũ rồi. Kẻ lữ hành, ngươi đến để đánh thức cổ ngữ đang ngủ trong linh hồn mình, hay muốn nghe kẻ lang bạt này kể chuyện trần gian?",
        portrait
        ).withVoice(entities.SoundURL.VOICE_VAELEN_GREET);
        root.addChoice("Mua Cuộn Kỹ Năng (Skill Scrolls)", () -> gp.smg.changeState(gp.smg.scrollSellingState));
        root.addChoice("Nói chuyện", () -> {
            dialogue.DialogueNode lore1 = new dialogue.DialogueNode(
            this.name,
            "Những cuộn giấy này không được viết bằng mực thường. Mỗi nét cổ ngữ đều được khắc bằng tro tàn ký ức của những pháp sư từng bước vào Sporewood và không bao giờ trở ra.",
            portrait
            ).withVoice(entities.SoundURL.VOICE_VAELEN_LORE_1);
            dialogue.DialogueNode lore2 = new dialogue.DialogueNode(
            this.name,
            "Người đời săn tìm sức mạnh như đuổi theo ánh chớp giữa đêm đen, mà quên mất rằng phép thuật chỉ thực sự đáp lời kẻ biết lắng nghe nhịp đập của Linh Hồn mình.",
            portrait
            ).withVoice(entities.SoundURL.VOICE_VAELEN_LORE_2);
            dialogue.DialogueNode lore3 = new dialogue.DialogueNode(
            this.name,
            "Ta giữ chúng không phải để cất giấu trong bóng tối, mà để chờ một đôi tay đủ kiên định mở niêm phong—biết đâu, ngươi chính là chương tiếp theo của trang sử bị xé dở ấy.",
            portrait
            ).withVoice(entities.SoundURL.VOICE_VAELEN_LORE_3);
            lore1.then(lore2).then(lore3);
            ps.dialogueManager.startDialogue(lore1);
        });
        root.addChoice("Hỏi về các vùng đất cổ", () -> {
            dialogue.DialogueNode world1 = new dialogue.DialogueNode(
            this.name,
            "Từ rêu phong ẩm lạnh của The Botane, ánh tà dương cháy rực nơi Sunset Valley, đến những vách đá obsidian ở Rocky Pass—mỗi vùng đất đều đang ghi nhớ một vết thương riêng.",
            portrait
            ).withVoice(entities.SoundURL.VOICE_VAELEN_WORLD_1);
            dialogue.DialogueNode world2 = new dialogue.DialogueNode(
            this.name,
            "Nếu bước chân vào sâu hơn, hãy mang theo cả thép của Orik, ngọc của Elara, thuốc của Lyra... và một chút minh triết để không đánh mất chính mình giữa cơn bão nguyên tố.",
            portrait
            ).withVoice(entities.SoundURL.VOICE_VAELEN_WORLD_2);
            world1.then(world2);
            ps.dialogueManager.startDialogue(world1);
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
            g2.setColor(new Color(120, 225, 175));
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
