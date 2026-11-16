package entities;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;
import main.gamepanel;

public class HealthBar {
    private static BufferedImage[] uiaui;
    private static Font fontSoul14Bold;
    private static Font fontBarValue;

    double shieldpercentage;
    Entity e;
    gamepanel gp;
    double healthpercentage;
    double staminapercentage;
    double exppercentage;
    int statusbarframe = 2;
    int count;

    public static void preloadResources() {
        if (uiaui != null) return;
        uiaui = new BufferedImage[9];

        try (InputStream is3 = HealthBar.class.getResourceAsStream("/font/AncientModernTales-a7Po.ttf")) {
            if (is3 != null) {
                Font baseFont3 = Font.createFont(Font.TRUETYPE_FONT, is3);
                fontSoul14Bold = baseFont3.deriveFont(Font.BOLD, 14f);
            }
        } catch (Exception e) {
            fontSoul14Bold = new Font("Arial", Font.BOLD, 14);
        }

        try (InputStream is1 = HealthBar.class.getResourceAsStream("/font/SVN-Determination-Sans.otf")) {
            if (is1 != null) {
                Font baseFont1 = Font.createFont(Font.TRUETYPE_FONT, is1);
                fontBarValue = baseFont1.deriveFont(Font.BOLD, 12f);
            }
        } catch (Exception ignored) {
        }
        if (fontBarValue == null) {
            fontBarValue = new Font("Arial", Font.BOLD, 12);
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
            try (InputStream s5 = HealthBar.class.getResourceAsStream("/statusbar/EnergyShield Bar Empty.png")) {
                if (s5 != null) {
                    uiaui[7] = ImageIO.read(s5);
                }
            }
            try (InputStream s6 = HealthBar.class.getResourceAsStream("/statusbar/EnergyShield Bar Full.png")) {
                if (s6 != null) {
                    uiaui[8] = ImageIO.read(s6);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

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
        healthpercentage = Math.max(0.0, Math.min(1.0, (double) e.stats.hp / Math.max(1, e.stats.basemaxhp)));
        staminapercentage = Math.max(0.0, Math.min(1.0, (double) e.stats.stamina / Math.max(1, e.stats.basestamina)));
        if (e.stats.expToNextLevel > 0) {
            exppercentage = Math.max(0.0, Math.min(1.0, (double) e.stats.exp / e.stats.expToNextLevel));
        }

        if (e.stats.maxenergyshield > 0) {
            shieldpercentage = Math.max(0.0, Math.min(1.0, (double) e.stats.energyshield / e.stats.maxenergyshield));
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
            g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            g2d.setFont(fontSoul14Bold);
            String soulText = "Soul: " + (int) e.stats.soulEnergy + "/" + (int) e.stats.maxsoulEnergy;
            drawStylizedText(g2d, soulText, 274, 24, Color.CYAN, 4);

            String lvText = "Lv." + e.stats.level;
            drawStylizedText(g2d, lvText, 14, 105, new Color(255, 225, 110), 4);

            g.drawImage(uiaui[statusbarframe], 0, 0, uiaui[statusbarframe].getWidth() * 3, uiaui[statusbarframe].getHeight() * 3, null);
            g.drawImage(uiaui[4], 78, 18, uiaui[4].getWidth() * 3, uiaui[4].getHeight() * 3, null);

            int hpW = (int) (62 * healthpercentage);
            if (hpW > 0) {
                g.drawImage(uiaui[5], 78, 18, 78 + hpW * 3, 18 + 30, 0, 0, hpW, 10, null);
            }

            int stamW = (int) (62 * staminapercentage);
            if (stamW > 0) {
                g.drawImage(uiaui[6], 78, 48, 78 + stamW * 3, 48 + 30, 0, 0, stamW, 10, null);
            }

            if (e.stats.maxenergyshield > 0 && uiaui[7] != null && uiaui[8] != null) {
                int esY = 86;
                g.drawImage(uiaui[7], 78, esY, 78 + 62 * 3, esY + 30, 0, 0, 62, 10, null);
                int shieldW = (int) (62 * shieldpercentage);
                if (shieldW > 0) {
                    g.drawImage(uiaui[8], 78, esY, 78 + shieldW * 3, esY + 30, 0, 0, shieldW, 10, null);
                }

                g2d.setFont(fontBarValue);
                FontMetrics fmShield = g2d.getFontMetrics();
                String shieldText = e.stats.energyshield + " / " + e.stats.maxenergyshield;
                int shieldTx = 78 + (62 * 3 - fmShield.stringWidth(shieldText)) / 2;
                drawStylizedText(g2d, shieldText, shieldTx, esY + 19, new Color(235, 200, 255), 2);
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

            g2d.setFont(fontBarValue);
            FontMetrics fm = g2d.getFontMetrics();
            int barWidth = 62 * 3;

            String hpText = e.stats.hp + " / " + e.stats.basemaxhp;
            int hpTx = 78 + (barWidth - fm.stringWidth(hpText)) / 2;
            drawStylizedText(g2d, hpText, hpTx, 37, Color.WHITE, 2);

            String stamText = e.stats.stamina + " / " + e.stats.basestamina;
            int stamTx = 78 + (barWidth - fm.stringWidth(stamText)) / 2;
            drawStylizedText(g2d, stamText, stamTx, 67, new Color(210, 255, 210), 2);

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
        if (style == 1) {
            g2d.setColor(new Color(0, 0, 0, 220));
            g2d.drawString(text, x + 2, y + 2);
        } else if (style == 2) {
            g2d.setColor(Color.BLACK);
            g2d.drawString(text, x - 1, y);
            g2d.drawString(text, x + 1, y);
            g2d.drawString(text, x, y - 1);
            g2d.drawString(text, x, y + 1);
        } else if (style == 3) {
            g2d.setColor(new Color(0, 0, 0, 200));
            g2d.drawString(text, x + 1, y + 1);
            g2d.setColor(new Color(255, 255, 255, 100));
            g2d.drawString(text, x - 1, y - 1);
        } else if (style == 4) {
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