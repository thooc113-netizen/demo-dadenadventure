package NPC;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import entities.Entity;
import entities.GetImageClass;
import font.Fonts;
import main.gamepanel;

public class PotionSeller extends Npc {
    public PotionSeller(int offsetx, int offsety, int drawx, int drawy, Entity e, gamepanel gp) {
        super(offsetx, offsety, drawx, drawy, new GetImageClass().loadPotionSeller(), e, gp);
        this.name = "Lyra the Alchemist";
        this.vfxscale = 1.5;
        this.speed = 5;
        this.anchorBottom = true;
        this.enterfacingleft = true;
    }

    @Override
    public void triggerState() {
        if (!(gp.smg.currentstate instanceof GameStates.PlayState ps)) return;
        gp.playSound(entities.SoundURL.NPC_GREET_CHIME);

        BufferedImage portrait = (this.vfxeffect != null && this.vfxeffect.length > 0)
        ? cropPortrait(this.vfxeffect[0], 78, 86, 86, 86)
        : null;

        dialogue.DialogueNode root = new dialogue.DialogueNode(
        this.name,
        "Ngọn lửa lam trong vạc vừa dịu xuống như hơi thở của màn đêm. Lại gần đây, kẻ lữ hành—để xem trong hành trang ngươi còn thiếu giọt sương tái sinh nào trước khi bước tiếp vào bóng tối?",
        portrait
        ).withVoice(entities.SoundURL.VOICE_LYRA_GREET);
        root.addChoice("Mua Thuốc & Bình Hồi Phục", () -> gp.smg.changeState(gp.smg.potionSellingState));
        root.addChoice("Nói chuyện", () -> {
            dialogue.DialogueNode lore1 = new dialogue.DialogueNode(
            this.name,
            "Người đời tưởng luyện kim chỉ là trò pha trộn cỏ cây, nhưng thực chất đó là nghệ thuật chắt lọc nỗi đau của đất trời thành sự sống.",
            portrait
            ).withVoice(entities.SoundURL.VOICE_LYRA_LORE_1);
            dialogue.DialogueNode lore2 = new dialogue.DialogueNode(
            this.name,
            "Mỗi giọt Elixir đỏ thẫm trong lọ pha lê này đều từng trải qua trăm lần sôi sục và nguội lạnh—cũng giống như trái tim của kẻ dám đi xuyên qua vực thẳm mà không ngoái đầu.",
            portrait
            ).withVoice(entities.SoundURL.VOICE_LYRA_LORE_2);
            dialogue.DialogueNode lore3 = new dialogue.DialogueNode(
            this.name,
            "Thép của Orik giữ ngươi đứng vững trước đao kiếm, ngọc của Elara thắp sáng hồn cốt, còn thuốc của ta... là thứ kéo ngươi trở về từ ranh giới sinh tử khi cả hai thứ kia đều đã chạm ngưỡng.",
            portrait
            ).withVoice(entities.SoundURL.VOICE_LYRA_LORE_3);
            lore1.then(lore2).then(lore3);
            ps.dialogueManager.startDialogue(lore1);
        });
        root.addChoice("Hỏi về tinh chất vùng đất", () -> {
            dialogue.DialogueNode mat1 = new dialogue.DialogueNode(
            this.name,
            "Lõi rêu Botane giữ giọt sương nguyên thủy, mảnh tàn dương Sunset Valley cất giữ hơi ấm mặt trời đã tắt, còn quặng Obsidian và trái tim Sporewood lại mang nhịp đập của cổ rừng.",
            portrait
            ).withVoice(entities.SoundURL.VOICE_LYRA_MAT_1);
            dialogue.DialogueNode mat2 = new dialogue.DialogueNode(
            this.name,
            "Những bình thuốc tối thượng không thể sinh ra từ nước suối tầm thường. Nếu muốn chạm tới tinh chất bất diệt, hãy mang về đây hơi thở của chính những vùng đất ngươi đã đi qua.",
            portrait
            ).withVoice(entities.SoundURL.VOICE_LYRA_MAT_2);
            mat1.then(mat2);
            ps.dialogueManager.startDialogue(mat1);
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
            : 150;
            int screenX = this.drawx - gp.cameraX;
            int topY = (this.drawy - gp.cameraY) - spriteH;

            int nameWidth = fm.stringWidth(npcName);
            int nameX = screenX - nameWidth / 2;
            int nameY = topY - 26;

            g2.setColor(Color.BLACK);
            g2.drawString(npcName, nameX + 1, nameY + 1);
            g2.setColor(new Color(125, 245, 210));
            g2.drawString(npcName, nameX, nameY);

            int textWidth = fm.stringWidth(interactText);
            int textX = screenX - textWidth / 2;
            int textY = topY - 8;

            g2.setColor(Color.BLACK);
            g2.drawString(interactText, textX + 1, textY + 1);
            g2.setColor(Color.YELLOW);
            g2.drawString(interactText, textX, textY);
        }
    }
}
