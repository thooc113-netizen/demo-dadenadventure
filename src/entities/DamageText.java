package entities;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import main.gamepanel;
import java.awt.Font;
import java.io.InputStream;

public class DamageText {
    int x, y;
    int damage;
    String displayText;
    Color textColor;
    int fontSize;
    int lifetime = 40;
    float opacity = 1.0f;
    public boolean active = true;
    gamepanel gp;
    public static Font gameFont;

    public DamageText(int x, int y, int damage, boolean isCrit, boolean isBlocked, gamepanel gp) {
        this.x = x + (int) (Math.random() * 40 - 20);
        this.y = y;
        this.damage = damage;
        this.gp = gp;
        if (gameFont == null) {
            try {

                InputStream is = getClass().getResourceAsStream("/font/upheavtt.ttf");

                Font baseFont = Font.createFont(Font.TRUETYPE_FONT, is);

                gameFont = baseFont.deriveFont(Font.PLAIN, 32f);

            } catch (Exception e) {
                System.out.println("Lỗi load font: " + e.getMessage());
                gameFont = new Font("Arial", Font.BOLD, 24); 
            }
        }

        if (isBlocked) {
            this.displayText = "" + damage;
            this.textColor = new Color(100, 210, 255);
            this.fontSize = 24;
        } else if (isCrit) {
            this.displayText = damage + "";
            this.textColor = Color.YELLOW;
            this.fontSize = 48;
            this.lifetime = 50;
        } else {
            this.displayText = String.valueOf(damage);
            this.textColor = Color.RED;
            this.fontSize = 20;
        }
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
        g2d.setFont(gameFont.deriveFont(Font.ITALIC, (float) fontSize));

        int screenX = this.x - gp.cameraX;  
        int screenY = this.y - gp.cameraY;

        g2d.setColor(Color.BLACK);
        g2d.drawString(displayText, screenX + 2, screenY + 2);

        g2d.setColor(textColor);
        g2d.drawString(displayText, screenX, screenY);

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
    }
}