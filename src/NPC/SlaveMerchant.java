package NPC;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Iterator;

import GameStates.PlayState;
import dialogue.DialogueNode;
import entities.Entity;
import entities.GetImageClass;
import entities.SoundURL;
import font.Fonts;
import items.Inventory;
import items.Item;
import items.Material;
import main.gamepanel;
import save.SaveManager;

public class SlaveMerchant extends Npc {
    private static final int RESCUE_COIN_COST = 2500;
    private static final int MAT_SOLAR_SHARD_ID = 232;
    private static final int MAT_SOLAR_SHARD_REQ = 5;
    private static final int MAT_MAGIC_DUST_ID = 55;
    private static final int MAT_MAGIC_DUST_REQ = 3;

    public SlaveMerchant(int offsetx, int offsety, int drawx, int drawy, Entity e, gamepanel gp) {
        super(offsetx, offsety, drawx, drawy, new GetImageClass().loadSlaveMerchant(), e, gp);
        this.name = "Marek the Flesh Broker";
        this.vfxscale = 1.0;
        this.drawScale = 1.8;
        this.speed = 8;
        this.anchorBottom = true;
    }

    private int countMaterial(Inventory inv, int itemId) {
        if (inv == null || inv.items == null) return 0;
        int total = 0;
        for (Item it : inv.items) {
            if (it instanceof Material m && m.id == itemId) {
                total += Math.max(1, m.count);
            }
        }
        return total;
    }

    private void consumeMaterial(Inventory inv, int itemId, int amount) {
        if (inv == null || inv.items == null || amount <= 0) return;
        int remain = amount;
        Iterator<Item> it = inv.items.iterator();
        while (it.hasNext() && remain > 0) {
            Item item = it.next();
            if (item instanceof Material m && m.id == itemId) {
                if (m.count > remain) {
                    m.count -= remain;
                    remain = 0;
                } else {
                    remain -= m.count;
                    it.remove();
                }
            }
        }
    }

    @Override
    public void triggerState() {
        if (!(gp.smg.currentstate instanceof PlayState ps) || ps.player == null) return;
        gp.playSound(SoundURL.NPC_GREET_CHIME);

        BufferedImage portrait = (this.vfxeffect != null && this.vfxeffect.length > 0)
        ? cropPortrait(this.vfxeffect[0], 14, 2, 34, 34)
        : null;

        boolean hasCooper = (ps.player.petmng != null && ps.player.petmng.cooperUnlocked);

        if (hasCooper) {
            DialogueNode already = new DialogueNode(
            this.name,
            "Ánh sáng nhỏ bé đó vẫn đang giữ cho ngươi sống sót chứ, 'vị ân nhân'? Giữa lồng sắt của ta và cuộc chiến bất tận của ngươi, đôi khi ta tự hỏi... rốt cuộc nơi nào mới thực sự là tự do cho nó.",
            portrait
            ).withVoice(SoundURL.VOICE_MAREK_ALREADY);
            already.addChoice("Rời đi", null);
            ps.dialogueManager.startDialogue(already);
            return;
        }

        DialogueNode root = new DialogueNode(
        this.name,
        "Dưới bầu trời hoàng hôn vĩnh cửu này, thứ đắt giá nhất không phải vàng bạc—mà là một sinh linh còn biết thở ấm. Nhìn con vật nhỏ đang co ro trong góc lồng kia đi, kẻ lữ hành. Đôi mắt ngươi sáng lên vì thương xót, hay vì ngươi vừa nhận ra hơi ấm của nó có thể vá lại vết thương cho ngươi giữa những tầng địa ngục phía trước?",
        portrait
        ).withVoice(SoundURL.VOICE_MAREK_GREET);

        root.addChoice("Rescue Cooper", () -> {
            DialogueNode priceIntro = new DialogueNode(
            this.name,
            "Ồ, 'giải cứu'—một danh từ thật dịu êm để rửa sạch mùi tiền bạc. Người đời thích gọi việc trả giá bằng cái tên cao thượng, miễn sao tối đến họ vẫn ngủ yên mà không nghĩ mình vừa mua một sinh mạng.",
            portrait
            ).withVoice(SoundURL.VOICE_MAREK_PRICE_1);
            DialogueNode priceAsk = new DialogueNode(
            this.name,
            "Ta không bán sự thương hại, ta chỉ thu phí cho sự tự do của nó: 2.500 Coin, 5 Solar Ember Shard và 3 Magic Dust. Đặt đủ lên cân, lồng sắt sẽ mở—và từ giây phút đó, ngươi tự quyết định xem mình là ân nhân hay chủ nhân mới.",
            portrait
            ).withVoice(SoundURL.VOICE_MAREK_PRICE_2);
            priceIntro.then(priceAsk);

            priceAsk.addChoice("Mua", () -> {
                Inventory inv = ps.player.inventory;
                int shards = countMaterial(inv, MAT_SOLAR_SHARD_ID);
                int dust = countMaterial(inv, MAT_MAGIC_DUST_ID);

                if (inv != null && inv.coin >= RESCUE_COIN_COST && shards >= MAT_SOLAR_SHARD_REQ && dust >= MAT_MAGIC_DUST_REQ) {
                    inv.coin -= RESCUE_COIN_COST;
                    consumeMaterial(inv, MAT_SOLAR_SHARD_ID, MAT_SOLAR_SHARD_REQ);
                    consumeMaterial(inv, MAT_MAGIC_DUST_ID, MAT_MAGIC_DUST_REQ);

                    if (ps.player.petmng != null) {
                        ps.player.petmng.unlockAndEquipCooper();
                    }
                    SaveManager.save(ps);

                    DialogueNode success = new DialogueNode(
                    this.name,
                    "Tiếng khóa gãy nghe thật thanh cao, phải không? Đừng nhìn ta bằng ánh mắt khinh bỉ đó nữa—từ giờ nó sẽ theo sát gót ngươi qua tro tàn của Rocky Pass và bóng tối Sporewood. Hãy cầu mong lòng tốt của ngươi đủ sâu để không biến nó thành lá chắn cho chính mình.",
                    portrait
                    ).withVoice(SoundURL.VOICE_MAREK_BUY_SUCCESS);
                    ps.dialogueManager.startDialogue(success);
                } else {
                    String msg = String.format(
                    "Lòng trắc ẩn không trả được nợ máu đâu, lữ khách. Ngươi mới gom được %d/%d Coin, %d/%d Solar Ember Shard và %d/%d Magic Dust. Khi nào thực sự đủ sức gánh một sinh mạng, hãy quay lại đây.",
                    inv != null ? inv.coin : 0, RESCUE_COIN_COST,
                    shards, MAT_SOLAR_SHARD_REQ,
                    dust, MAT_MAGIC_DUST_REQ
                    );
                    DialogueNode fail = new DialogueNode(this.name, msg, portrait).withVoice(SoundURL.VOICE_MAREK_BUY_FAIL);
                    ps.dialogueManager.startDialogue(fail);
                }
            });
            priceAsk.addChoice("Để sau", null);
            ps.dialogueManager.startDialogue(priceIntro);
        });

        root.addChoice("Hỏi về sinh vật này", () -> {
            DialogueNode lore1 = new DialogueNode(
            this.name,
            "Ta nhặt được nó dưới tầng rễ mục của The Botane, ngay rìa nơi ánh sáng mặt trời vừa tắt lịm. Giữa bầy quái vật bị hủ hóa bởi Nhật Thực Vĩnh Cửu, chỉ mình nó vẫn giữ được thứ ánh sáng dịu lành vết thương.",
            portrait
            ).withVoice(SoundURL.VOICE_MAREK_LORE_1);
            DialogueNode lore2 = new DialogueNode(
            this.name,
            "Một sinh vật quá hiền lành để sống sót một mình ở Sunset Valley. Nếu không nằm trong lồng sắt của ta, có lẽ nó đã bị những bóng ma ngoài kia xé xác từ lâu rồi. Ít nhất, ở đây nó còn có một cái giá.",
            portrait
            ).withVoice(SoundURL.VOICE_MAREK_LORE_2);
            lore1.then(lore2);
            ps.dialogueManager.startDialogue(lore1);
        });

        root.addChoice("Triết lý của ngươi", () -> {
            DialogueNode phil1 = new DialogueNode(
            this.name,
            "Ngươi ghê tởm ta ư? Thật thú vị. Những kẻ mang kiếm như ngươi giết hàng trăm sinh linh để đổi lấy vài mảnh Soul và trang bị, rồi lại phẫn nộ khi thấy ta nhốt một con thú nhỏ để đổi lấy vài đồng Coin.",
            portrait
            ).withVoice(SoundURL.VOICE_MAREK_PHIL_1);
            DialogueNode phil2 = new DialogueNode(
            this.name,
            "Ta không giả vờ mình là thánh nhân. Còn ngươi—kẻ bước ra từ bệ đá Nữ Thần với ký ức trống rỗng—liệu bàn tay ngươi có sạch hơn bàn tay của một tên buôn lậu dưới ánh tà dương này không?",
            portrait
            ).withVoice(SoundURL.VOICE_MAREK_PHIL_2);
            phil1.then(phil2);
            ps.dialogueManager.startDialogue(phil1);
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
            g2.setColor(new Color(235, 145, 95));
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
