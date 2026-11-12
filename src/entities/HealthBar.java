package entities;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;

import javax.imageio.ImageIO;

import GameStates.PlayState;
import main.*;
import states.*;
import tiles.TileManager;
public class HealthBar {
   // DÙNG STATIC ĐỂ CHỈ LOAD 1 LẦN DUY NHẤT CHO MỌI ENTITY
    private static BufferedImage[] uiaui;
    private static BufferedImage[] energyShieldBar;
    private static Font fontSoul14Bold;

    double shieldpercentage;
    int shieldBarFrame = 0;
    Entity e;
    gamepanel gp;
    double healthpercentage;
    double staminapercentage;
    double exppercentage;
    int statusbarframe = 2;
    int count;

    public static void preloadResources() {
        if (uiaui != null) return;
        uiaui = new BufferedImage[8];
        energyShieldBar = new BufferedImage[11];

        try (InputStream is3 = HealthBar.class.getResourceAsStream("/font/AncientModernTales-a7Po.ttf")) {
            if (is3 != null) {
                Font baseFont3 = Font.createFont(Font.TRUETYPE_FONT, is3);
                fontSoul14Bold = baseFont3.deriveFont(Font.BOLD, 14f);
            }
        } catch (Exception e) {
            fontSoul14Bold = new Font("Arial", Font.BOLD, 14);
        }

        try {
            try (InputStream s1 = HealthBar.class.getResourceAsStream("/statusbar/RPG Style (1).png")) {
                BufferedImage sheet = ImageIO.read(s1);
                uiaui[0] = copySubImage(sheet, 1, 41, 90, 16);
                uiaui[1] = copySubImage(sheet, 15, 19, 74, 8);
            }
            try (InputStream s2 = HealthBar.class.getResourceAsStream("/statusbar/HeartSpriteSheet.png")) {
                BufferedImage sheet = ImageIO.read(s2);
                uiaui[2] = copySubImage(sheet, 0, 0, 90, 28);
                uiaui[3] = copySubImage(sheet, 90, 0, 90, 28);
            }
            try (InputStream s3 = HealthBar.class.getResourceAsStream("/statusbar/Health Bar Empty.png")) {
                BufferedImage sheet = ImageIO.read(s3);
                uiaui[4] = copySubImage(sheet, 26, 6, 62, 20);
            }
            try (InputStream s4 = HealthBar.class.getResourceAsStream("/statusbar/Health Bar Full.png")) {
                BufferedImage sheet = ImageIO.read(s4);
                uiaui[5] = copySubImage(sheet, 26, 6, 62, 10);
                uiaui[6] = copySubImage(sheet, 26, 16, 62, 10);
            }
            try (InputStream s5 = HealthBar.class.getResourceAsStream("/statusbar/BarBlue.png")) {
                BufferedImage sheet = ImageIO.read(s5);
                int fw = sheet.getWidth() / 4;
                int fh = sheet.getHeight() / 16;
                for (int i = 0; i < 11; i++) {
                    energyShieldBar[i] = copySubImage(sheet, 0, i * fh, fw, fh);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Copy sang BufferedImage độc lập để giải phóng ảnh gốc khỏi RAM
    private static BufferedImage copySubImage(BufferedImage src, int x, int y, int w, int h) {
        BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = dst.createGraphics();
        g2.drawImage(src, 0, 0, w, h, x, y, x + w, y + h, null);
        g2.dispose();
        return dst;
    }

    public HealthBar(Entity e, gamepanel gp) {
        preloadResources();
        this.e = e;
        this.gp = gp;
    }

    public void update() {
        healthpercentage = Math.max(0.0, Math.min(1.0, (double) e.stats.hp / e.stats.basemaxhp));
        staminapercentage = Math.max(0.0, Math.min(1.0, (double) e.stats.stamina / e.stats.basestamina));
        if (e.stats.expToNextLevel > 0) {
            exppercentage = (double) e.stats.exp / e.stats.expToNextLevel;
        }

        if (e.stats.maxenergyshield > 0) {
            shieldpercentage = (double) e.stats.energyshield / e.stats.maxenergyshield;
            shieldBarFrame = Math.max(0, Math.min(10, 10 - (int) (shieldpercentage * 10)));
        }

        if (e instanceof Playertest) {
            count++;
            int threshold = Math.max(1, (int) (healthpercentage * 45));
            if (count >= threshold) {
                statusbarframe++;
                if (statusbarframe >= 4) statusbarframe = 2;
                count = 0;
            }
        }
    }

    public void draw(Graphics g) {
        if (e instanceof Playertest) {
            Graphics2D g2d = (Graphics2D) g;
            g2d.setFont(fontSoul14Bold);
            String sellText = (int) e.stats.soulEnergy + "/" + (int) e.stats.maxsoulEnergy;
            drawStylizedText(g2d, sellText, (27 - 1) * 3 + 190, (7 - 1) * 3, Color.CYAN, 4);

            g.drawImage(uiaui[statusbarframe], 0, 0, uiaui[statusbarframe].getWidth() * 3, uiaui[statusbarframe].getHeight() * 3, null);
            g.drawImage(uiaui[4], 78, 18, uiaui[4].getWidth() * 3, uiaui[4].getHeight() * 3, null);

            // VẼ TRỰC TIẾP BẰNG CẮT TỌA ĐỘ (KHÔNG DÙNG getSubimage MỖI FRAME)
            int hpW = (int) (62 * healthpercentage);
            if (hpW > 0) {
                g.drawImage(uiaui[5], 78, 18, 78 + hpW * 3, 18 + 30, 0, 0, hpW, 10, null);
            }

            int stamW = (int) (62 * staminapercentage);
            if (stamW > 0) {
                g.drawImage(uiaui[6], 78, 48, 78 + stamW * 3, 48 + 30, 0, 0, stamW, 10, null);
            }

            if (e.stats.maxenergyshield > 0 && energyShieldBar != null) {
                BufferedImage shieldImg = energyShieldBar[shieldBarFrame];
                g.drawImage(shieldImg, 78, 81, shieldImg.getWidth() * 2, shieldImg.getHeight() * 2, null);
            }

            int expBarX = 78;
            int expBarY = 14;
            int maxExpWidth = 62 * 3 - 2;
            g.setColor(Color.DARK_GRAY);
            g.fillRect(expBarX, expBarY, maxExpWidth, 2);
            if (exppercentage > 0) {
                g.setColor(Color.YELLOW);
                g.fillRect(expBarX, expBarY, (int) (maxExpWidth * exppercentage), 2);
            }
        } else if (!(e instanceof DropItem)) {
            int drawX = e.collisionbox.x - gp.cameraX;
            int drawY = e.collisionbox.y - uiaui[0].getHeight() - gp.cameraY;
            g.drawImage(uiaui[0], drawX, drawY, uiaui[0].getWidth(), uiaui[0].getHeight(), null);

            int enemyHpW = (int) (74 * healthpercentage);
            if (enemyHpW > 0) {
                g.drawImage(uiaui[1], drawX + 14, drawY + 2, drawX + 14 + enemyHpW, drawY + 10, 0, 0, enemyHpW, 8, null);
            }
        }
    }

    private void drawStylizedText(Graphics2D g2d, String text, int x, int y, Color textColor, int style) {
        // shadow
        if (style == 1) {
            g2d.setColor(new Color(0, 0, 0, 220));
            g2d.drawString(text, x + 2, y + 2);
        } else if (style == 2) {
            // viền đen 4 hướng
            g2d.setColor(Color.BLACK);
            g2d.drawString(text, x - 1, y);
            g2d.drawString(text, x + 1, y);
            g2d.drawString(text, x, y - 1);
            g2d.drawString(text, x, y + 1);
        } else if (style == 3) {
            // dập khổi nổi 3d
            g2d.setColor(new Color(0, 0, 0, 200));
            g2d.drawString(text, x + 1, y + 1);
            g2d.setColor(new Color(255, 255, 255, 100));
            g2d.drawString(text, x - 1, y - 1);
        } else if (style == 4) {
            // khổi nổi AAA
            g2d.setColor(new Color(0, 0, 0, 240));
            g2d.drawString(text, x - 1, y - 1);
            g2d.drawString(text, x + 1, y - 1);
            g2d.drawString(text, x - 1, y + 1);
            g2d.drawString(text, x + 1, y + 1);
            g2d.drawString(text, x - 1, y);
            g2d.drawString(text, x + 1, y);
            g2d.drawString(text, x, y - 1);
            g2d.drawString(text, x, y + 1);

            g2d.drawString(text, x + 2, y + 2);

            g2d.setColor(textColor.darker());
            g2d.drawString(text, x, y + 1);

            g2d.setColor(textColor.brighter());
            g2d.drawString(text, x, y);

            return;
        }

        g2d.setColor(textColor);
        g2d.drawString(text, x, y);
    }

    
}
