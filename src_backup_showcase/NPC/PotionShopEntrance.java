package NPC;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

import GameStates.PlayState;
import entities.Entity;
import entities.SoundURL;
import font.Fonts;
import main.gamepanel;

public class PotionShopEntrance extends Npc {
    public Runnable onEnter;

    public PotionShopEntrance(int drawx, int drawy, Entity e, gamepanel gp, Runnable onEnter) {
        super(0, 0, drawx, drawy, null, e, gp);
        this.name = "Apothecary's Cottage";
        this.onEnter = onEnter;
    }

    @Override
    public void update() {
        if (p == null && gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps) {
            p = ps.player;
        }
        if (p == null) return;

        int dx = p.centerX - this.drawx;
        int dy = p.centerY - this.drawy;
        drawtriggertext = (dx * dx + dy * dy) < (110 * 110);

        if (drawtriggertext && gp != null && gp.keyHandler != null && gp.keyHandler.interact) {
            gp.keyHandler.interact = false;
            triggerState();
        }
    }

    @Override
    public void triggerState() {
        if (gp != null) {
            gp.playSound(SoundURL.DOOR_WOOD_OPEN);
        }
        if (onEnter != null) {
            onEnter.run();
        }
    }

    @Override
    public void draw(Graphics g) {
        if (!drawtriggertext || gp == null) return;
        Graphics2D g2 = (Graphics2D) g;

        String label = this.name;
        String interactText = "[E] Enter";

        if (Fonts.font1 != null) {
            g2.setFont(Fonts.get(Fonts.font1, Font.BOLD, 15f));
        } else {
            g2.setFont(new Font("Arial", Font.BOLD, 14));
        }

        FontMetrics fm = g2.getFontMetrics();
        int screenX = this.drawx - gp.cameraX;
        int topY = (this.drawy - gp.cameraY) - 65;

        int labelW = fm.stringWidth(label);
        int labelX = screenX - labelW / 2;
        int labelY = topY - 22;
        g2.setColor(Color.BLACK);
        g2.drawString(label, labelX + 1, labelY + 1);
        g2.setColor(new Color(140, 245, 175));
        g2.drawString(label, labelX, labelY);

        int textW = fm.stringWidth(interactText);
        int textX = screenX - textW / 2;
        int textY = topY - 4;
        g2.setColor(Color.BLACK);
        g2.drawString(interactText, textX + 1, textY + 1);
        g2.setColor(Color.YELLOW);
        g2.drawString(interactText, textX, textY);
    }
}
