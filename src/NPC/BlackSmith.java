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

    public BlackSmith(int offsetx, int offsety, int drawx, int drawy, Entity e, gamepanel gp) {
        super(0, 0, drawx, drawy, new GetImageClass().loadBlacksmith(), e, gp);
        this.name = "Orik the Runesmith";
    }

    @Override
    public void triggerState() {
        gp.playSound(entities.SoundURL.INVENTORY_OPEN);
        gp.smg.changeState(gp.smg.blacksmithstate);
        return;
    }

    @Override 
    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        super.draw(g2);

        if (drawtriggertext) {
            String interactText = "[E] Interact";
            String npcName = this.name;

            if (gp != null && Fonts.font1 != null) {
                g2.setFont(Fonts.font1.deriveFont(Font.BOLD, 14f));
            } else {
                g2.setFont(new Font("Arial", Font.BOLD, 14));
            }

            FontMetrics fm = g2.getFontMetrics();

            int nameWidth = fm.stringWidth(npcName);
            int nameX = (int) (this.drawx - nameWidth / 2);
            int nameY = (int) (this.drawy - 30); 

            g2.setColor(Color.BLACK);
            g2.drawString(npcName, nameX + 1 + 67 - gp.cameraX, nameY + 84 + 1 - gp.cameraY);
            g2.setColor(new Color(255, 140, 0)); // Màu cam đậm (hợp hệ rèn đúc)
            g2.drawString(npcName, nameX + 67 - gp.cameraX, nameY + 84 - gp.cameraY);

            int textWidth = fm.stringWidth(interactText);
            int textX = (int) (this.drawx - textWidth / 2);
            int textY = (int) (this.drawy - 15);

            g2.setColor(Color.BLACK);
            g2.drawString(interactText, textX + 1 + 67 - gp.cameraX, textY + 84 + 1 - gp.cameraY);
            g2.setColor(Color.YELLOW);
            g2.drawString(interactText, textX + 67 - gp.cameraX, textY + 84 - gp.cameraY);
        }
    }
}