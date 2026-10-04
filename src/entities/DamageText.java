package entities;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import main.gamepanel;

public class DamageText {
    int x, y;
    int damage;
    int lifetime = 40;
    float opacity = 1.0f;
    public boolean active = true;
    gamepanel gp;

    public DamageText(int x, int y, int damage, gamepanel gp) {
        this.x = x + (int)(Math.random() * 40 - 20); 
        this.y = y;
        this.damage = damage;
        this.gp = gp;
    }

    public void update() {
        y -= 2;
        lifetime--;
        if (lifetime < 15) {
            opacity -= 0.06f; 
            if (opacity <= 0) {
                opacity = 0;
                active = false;
            }
        }
    }

    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));
        
        g2d.setFont(new Font("Arial", Font.BOLD, 20)); 
        
        int screenX = this.x - gp.cameraX;
        int screenY = this.y - gp.cameraY;

        g2d.setColor(Color.BLACK);
        g2d.drawString(String.valueOf(damage), screenX + 2, screenY + 2);

        g2d.setColor(Color.RED);
        g2d.drawString(String.valueOf(damage), screenX, screenY);
        
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
    }
}