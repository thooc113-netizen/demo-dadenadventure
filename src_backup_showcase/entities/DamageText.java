package entities;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.io.InputStream;
import font.Fonts;
import main.gamepanel;

public class DamageText {
    double x, y;
    double vx, vy;
    int damage;
    String displayText;
    Color textColor;
    int fontSize;
    boolean isCritFlag;
    int lifetime = 40;
    int age = 0;
    float opacity = 1.0f;
    public boolean active = true;
    gamepanel gp;
    public static Font gameFont;

    private void ensureFontLoaded() {
        if (gameFont == null) {
            try (InputStream is = getClass().getResourceAsStream("/font/upheavtt.ttf")) {
                if (is != null) {
                    Font baseFont = Font.createFont(Font.TRUETYPE_FONT, is);
                    gameFont = baseFont.deriveFont(Font.PLAIN, 32f);
                } else {
                    gameFont = new Font("Arial", Font.BOLD, 24);
                }
            } catch (Exception e) {
                System.out.println("Lỗi load font: " + e.getMessage());
                gameFont = new Font("Arial", Font.BOLD, 24);
            }
        }
    }

    public DamageText(int x, int y, int damage, boolean isCrit, boolean isBlocked, gamepanel gp) {
        this(x, y, damage, isCrit, isBlocked, Element.NONE, gp);
    }

    public DamageText(int x, int y, int damage, boolean isCrit, boolean isBlocked, Element element, gamepanel gp) {
        this.x = x + (Math.random() * 56 - 28);
        this.y = y + (Math.random() * 16 - 8);
        this.vx = (Math.random() - 0.5) * 2.4;
        this.vy = isCrit ? -6.8 : -5.0;
        this.damage = damage;
        this.gp = gp;
        ensureFontLoaded();

        Element elem = (element != null) ? element : Element.NONE;
        boolean hasElem = (elem != Element.NONE);

        if (isBlocked) {
            this.displayText = String.valueOf(damage);
            this.textColor = new Color(100, 210, 255);
            this.fontSize = 24;
        } else if (isCrit) {
            this.isCritFlag = true;
            this.displayText = hasElem ? (damage + "!") : String.valueOf(damage);
            this.textColor = hasElem ? elem.color : Color.RED;
            this.fontSize = 48;
            this.lifetime = 50;
        } else {
            this.displayText = String.valueOf(damage);
            this.textColor = hasElem ? elem.color : Color.WHITE;
            this.fontSize = hasElem ? 24 : 20;
        }
    }

    public DamageText(int x, int y, String text, Color color, gamepanel gp) {
        this(x, y, text, color, 22, false, gp);
    }

    public DamageText(int x, int y, String text, Color color, int fontSize, boolean isCrit, gamepanel gp) {
        this.x = x + (Math.random() * 44 - 22);
        this.y = y + (Math.random() * 14 - 7);
        this.vx = (Math.random() - 0.5) * 1.8;
        this.vy = isCrit ? -6.4 : -4.8;
        this.damage = 0;
        this.displayText = (text != null) ? text : "";
        this.textColor = (color != null) ? color : Color.WHITE;
        this.fontSize = Math.max(12, fontSize);
        this.isCritFlag = isCrit;
        this.lifetime = isCrit ? 52 : 42;
        this.gp = gp;
        ensureFontLoaded();
    }

    public void update() {
        age++;
        x += vx;
        y += vy;
        vy += 0.28;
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
        if (gp == null || displayText == null || displayText.isEmpty()) return;
        Graphics2D g2d = (Graphics2D) g;

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));
        float popScale = (age < 6) ? (1.45f - 0.075f * age) : 1.0f;
        float scaledSize = fontSize * popScale;
        Font f = isCritFlag ? Fonts.get(Fonts.font4, Font.BOLD, scaledSize) : gameFont.deriveFont(Font.ITALIC, scaledSize);
        g2d.setFont(f);

        int screenX = (int) this.x - gp.cameraX;
        int screenY = (int) this.y - gp.cameraY;

        g2d.setColor(Color.BLACK);
        g2d.drawString(displayText, screenX + 2, screenY + 2);

        g2d.setColor(textColor);
        g2d.drawString(displayText, screenX, screenY);

        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
    }
}
