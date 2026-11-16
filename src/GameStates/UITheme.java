package GameStates;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;
import items.Equipment;
import items.Item;
import items.Rarity.rarity;

public class UITheme {
    public Font fontText, fontTitle;
    public BufferedImage panelBg, tooltipBg, namePanel, divider;
    public BufferedImage slotBlank, slotCommon, slotUncommon, slotRare, slotEpic, slotLegendary, slotMythical;
    public BufferedImage slotWeapon, slotArmor, slotBoots, slotHelmet, slotShield, slotRing, slotGloves, slotArtifact, button1;

    public BufferedImage btnRedWide;
    public BufferedImage btnDark;
    public BufferedImage btnAmber;
    public BufferedImage btnGreen;
    public BufferedImage btnRed;
    public BufferedImage forgePedestal;
    public BufferedImage anvilImg;
    public BufferedImage bsSlotNormal;
    public BufferedImage bsSlotSelected;
    public BufferedImage bsSlotGold;
    public BufferedImage bsSlotBulkMark;
    public BufferedImage iconCoin;
    public BufferedImage iconGem;
    public BufferedImage iconIronScrap;
    public BufferedImage iconEnhanceStone;
    public BufferedImage iconMagicDust;
    public BufferedImage iconLockCrystal;
    public BufferedImage iconSoulCore;
    public BufferedImage sectionBoxBg;
    public BufferedImage btnDarkWide;
    public BufferedImage passiveBg;

    public static final int SLOT_SIZE = 64;

    public UITheme() {
        loadFonts();
        loadImages();
    }

    private void loadFonts() {
        try {
            InputStream is1 = getClass().getResourceAsStream("/font/SVN-Determination-Sans.otf");
            fontText = Font.createFont(Font.TRUETYPE_FONT, is1).deriveFont(Font.PLAIN, 14f);

            InputStream is3 = getClass().getResourceAsStream("/font/AncientModernTales-a7Po.ttf");
            fontTitle = Font.createFont(Font.TRUETYPE_FONT, is3).deriveFont(Font.PLAIN, 22f);
        } catch (Exception e) {
            fontText = new Font("Arial", Font.PLAIN, 14);
            fontTitle = new Font("Arial", Font.BOLD, 22);
        }
    }

    private BufferedImage loadSafeImage(String... paths) {
        for (String p : paths) {
            if (p == null) continue;
            try (InputStream is = getClass().getResourceAsStream(p)) {
                if (is != null) {
                    return ImageIO.read(is);
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private BufferedImage loadCodeGenImage(String exactFileName, boolean cleanWhiteFringe) {
        BufferedImage img = loadSafeImage(
                "/" + exactFileName,
                "/Inventory/" + exactFileName,
                "/ItemAndResources/" + exactFileName,
                "/UI/" + exactFileName
        );
        if (img != null && cleanWhiteFringe) {
            return cleanOuterBrightFringe(img);
        }
        return img;
    }

    private BufferedImage cleanOuterBrightFringe(BufferedImage src) {
        int w = src.getWidth();
        int h = src.getHeight();
        BufferedImage dst = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = dst.createGraphics();
        g2.drawImage(src, 0, 0, null);
        g2.dispose();

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                boolean nearOuterEdge = (x < 6 || x >= w - 6 || y < 6 || y >= h - 6)
                        || ((x < 22 || x >= w - 22) && (y < 65 || y >= h - 65));
                if (!nearOuterEdge) continue;

                int argb = dst.getRGB(x, y);
                int a = (argb >> 24) & 0xff;
                if (a == 0) continue;
                int r = (argb >> 16) & 0xff;
                int g = (argb >> 8) & 0xff;
                int b = argb & 0xff;
                if (r > 175 && g > 175 && b > 175) {
                    dst.setRGB(x, y, 0x00000000);
                }
            }
        }
        return dst;
    }

    private void loadImages() {
        try {
            panelBg = loadSafeImage("/Inventory/Inventory_mold.png");
            slotHelmet = loadSafeImage("/Inventory/Inventory_Slot_4.png");
            slotWeapon = loadSafeImage("/Inventory/Inventory_Slot_2.png");
            slotArmor = loadSafeImage("/Inventory/Inventory_Slot_5.png");
            slotShield = loadSafeImage("/Inventory/Inventory_Slot_3.png");
            slotBoots = loadSafeImage("/Inventory/Inventory_Slot_8.png");
            slotRing = loadSafeImage("/Inventory/Inventory_Slot_9.png");
            slotGloves = loadSafeImage("/Inventory/Inventory_Slot_7.png");
            slotArtifact = loadSafeImage("/Inventory/Inventory_Slot_10.png");

            slotBlank = loadSafeImage("/Inventory/EmptySlot.png");
            slotCommon = loadSafeImage("/Inventory/CommonSlot.png");
            slotUncommon = loadSafeImage("/Inventory/UncommonSlot.png");
            slotRare = loadSafeImage("/Inventory/RareSlot.png");
            slotEpic = loadSafeImage("/Inventory/EpicSlot.png");
            slotLegendary = loadSafeImage("/Inventory/LegendarySlot.png");
            slotMythical = loadSafeImage("/Inventory/MythicalSlot.png");

            tooltipBg = loadSafeImage("/RPG Tooltip/TooltipBackground.png");
            namePanel = loadSafeImage("/RPG Tooltip/NamePanel.png");
            divider = loadSafeImage("/RPG Tooltip/Divider.png");
            button1 = loadSafeImage("/Inventory/Button1.png", "/Code_Generated_Image (30).png");
            passiveBg = loadSafeImage("/Inventory/PassiveSkillBg.png");

            btnRedWide       = loadCodeGenImage("Code_Generated_Image (10).png", false);
            btnDark          = loadCodeGenImage("Code_Generated_Image (12).png", false);
            btnAmber         = loadCodeGenImage("Code_Generated_Image (13).png", false);
            btnGreen         = loadCodeGenImage("Code_Generated_Image (14).png", false);
            btnRed           = loadCodeGenImage("Code_Generated_Image (15).png", false);
            forgePedestal    = loadCodeGenImage("Code_Generated_Image (16).png", false);
            anvilImg         = loadCodeGenImage("Code_Generated_Image (17).png", false);
            bsSlotNormal     = loadCodeGenImage("Code_Generated_Image (18).png", false);
            bsSlotSelected   = loadCodeGenImage("Code_Generated_Image (19).png", false);
            bsSlotGold       = loadCodeGenImage("Code_Generated_Image (20).png", false);
            bsSlotBulkMark   = loadCodeGenImage("Code_Generated_Image (21).png", false);
            iconCoin         = loadCodeGenImage("Code_Generated_Image (22).png", false);
            iconGem          = loadCodeGenImage("Code_Generated_Image (23).png", false);
            iconIronScrap    = loadCodeGenImage("Code_Generated_Image (24).png", false);
            iconEnhanceStone = loadCodeGenImage("Code_Generated_Image (25).png", false);
            iconMagicDust    = loadCodeGenImage("Code_Generated_Image (26).png", false);
            iconLockCrystal  = loadCodeGenImage("Code_Generated_Image (27).png", false);
            iconSoulCore     = loadCodeGenImage("Code_Generated_Image (28).png", false);
            sectionBoxBg     = loadCodeGenImage("Code_Generated_Image (29).jpg", true);
            btnDarkWide      = (button1 != null) ? button1 : loadCodeGenImage("Code_Generated_Image (30).png", true);

            if (button1 == null) {
                button1 = btnDarkWide;
            }
            if (slotBlank == null) {
                slotBlank = bsSlotNormal;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public Color getRarityColor(rarity r) {
        if (r == null)
            return Color.WHITE;
        return switch (r) {
            case COMMON -> new Color(215, 215, 215);
            case UNCOMMON -> new Color(85, 225, 105);
            case RARE -> new Color(75, 165, 255);
            case EPIC -> new Color(195, 95, 255);
            case LEGENDARY -> new Color(255, 180, 45);
            case MYTHIC -> new Color(255, 65, 95);
        };
    }

    public BufferedImage getRaritySlotImage(rarity r) {
        if (r == null)
            return slotBlank;
        BufferedImage img = switch (r) {
            case COMMON -> slotCommon;
            case UNCOMMON -> slotUncommon;
            case RARE -> slotRare;
            case EPIC -> slotEpic;
            case LEGENDARY -> slotLegendary;
            case MYTHIC -> slotMythical;
        };
        return (img != null) ? img : (bsSlotNormal != null ? bsSlotNormal : slotBlank);
    }

    public void drawItemInSlot(Graphics2D g, Item item, int x, int y, int size) {
        if (item == null)
            return;
        BufferedImage bg = getRaritySlotImage(item.rarestatus != null ? item.rarestatus.rare : rarity.COMMON);
        if (bg != null) {
            g.drawImage(bg, x, y, size, size, null);
        }
        if (item.image != null) {
            int pad = 7;
            g.drawImage(item.image, x + pad, y + pad, size - pad * 2, size - pad * 2, null);
        }
        if (item instanceof Equipment eq) {
            drawDurabilityVignette(g, x, y, size, size, eq);
        }
        if (item instanceof items.Material mat) {
            String stackText = "x" + mat.count;
            g.setFont(fontText.deriveFont(Font.BOLD, 12f));
            int textW = g.getFontMetrics().stringWidth(stackText);
            int tx = x + size - textW - 5;
            int ty = y + size - 6;

            g.setColor(new Color(0, 0, 0, 185));
            g.fillRoundRect(tx - 2, ty - 11, textW + 4, 13, 4, 4);

            drawStylizedText(g, stackText, tx, ty, new Color(255, 240, 150), 1);
        }
    }

    public void drawStylizedText(Graphics2D g2d, String text, int x, int y, Color textColor, int style) {
        if (style == 1) {
            g2d.setColor(new Color(0, 0, 0, 220));
            g2d.drawString(text, x + 2, y + 2);
        } else if (style == 2) {
            g2d.setColor(Color.BLACK);
            g2d.drawString(text, x - 1, y);
            g2d.drawString(text, x + 1, y);
            g2d.drawString(text, x, y - 1);
            g2d.drawString(text, x, y + 1);
        } else if (style == 4) {
            g2d.setColor(new Color(0, 0, 0, 240));
            for (int dx = -1; dx <= 1; dx++)
                for (int dy = -1; dy <= 1; dy++)
                    if (dx != 0 || dy != 0)
                        g2d.drawString(text, x + dx, y + dy);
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

    public void drawWrappedText(Graphics2D g, String text, int x, int y, int maxWidth, int lineHeight, Color color) {
        String line = "";
        for (String word : text.split("\\s+")) {
            String next = line.isEmpty() ? word : line + " " + word;
            if (!line.isEmpty() && g.getFontMetrics().stringWidth(next) > maxWidth) {
                drawStylizedText(g, line, x, y, color, 1);
                y += lineHeight;
                line = word;
            } else line = next;
        }
        if (!line.isEmpty()) drawStylizedText(g, line, x, y, color, 1);
    }

    public void draw9Slice(Graphics2D g, BufferedImage img, int x, int y, int width, int height, int edge) {
        if (img == null || width <= 0 || height <= 0)
            return;
        int w = img.getWidth();
        int h = img.getHeight();

        int srcX, srcY;
        if (w > 500 && (double) w / Math.max(1, h) >= 3.2) {
            srcX = (int) Math.round(w * 0.11);
            srcY = (int) Math.round(h * 0.28);
        } else if (w > 500 && h < 200) {
            srcX = (int) Math.round(w * 0.165);
            srcY = (int) Math.round(h * 0.40);
        } else if (w > 500 && h < 350) {
            srcX = (int) Math.round(w * 0.16);
            srcY = (int) Math.round(h * 0.38);
        } else if (w >= 600 && h >= 600) {
            srcX = (int) Math.round(w * 0.23);
            srcY = (int) Math.round(h * 0.22);
        } else if (w >= 350 && h >= 350) {
            srcX = (int) Math.round(w * 0.26);
            srcY = (int) Math.round(h * 0.26);
        } else if (w >= 200 && h >= 200) {
            srcX = (int) Math.round(w * 0.30);
            srcY = (int) Math.round(h * 0.30);
        } else if (w >= 120 && h >= 120) {
            srcX = (int) Math.round(w * 0.28);
            srcY = (int) Math.round(h * 0.28);
        } else {
            srcX = Math.max(1, Math.min(edge, w / 3));
            srcY = Math.max(1, Math.min(edge, h / 3));
        }

        int dstX, dstY;
        if (w < 120) {
            dstX = Math.max(1, Math.min(edge, width / 2));
            dstY = Math.max(1, Math.min(edge, height / 2));
        } else if (height <= 120) {
            dstY = Math.min(Math.max(1, height / 2 - 1), Math.max(edge, (int) Math.round(height * (srcY / (double) h))));
            dstX = Math.min(Math.max(1, width / 2 - 1), Math.max(edge, (int) Math.round(dstY * (srcX / (double) srcY))));
        } else {
            dstY = Math.min(height / 3, Math.max(edge, 38));
            dstX = Math.min(width / 3, Math.max(edge, (int) Math.round(dstY * (srcX / (double) srcY))));
        }

        g.drawImage(img, x, y, x + dstX, y + dstY, 0, 0, srcX, srcY, null);
        g.drawImage(img, x + width - dstX, y, x + width, y + dstY, w - srcX, 0, w, srcY, null);
        g.drawImage(img, x, y + height - dstY, x + dstX, y + height, 0, h - srcY, srcX, h, null);
        g.drawImage(img, x + width - dstX, y + height - dstY, x + width, y + height, w - srcX, h - srcY, w, h, null);

        g.drawImage(img, x + dstX, y, x + width - dstX, y + dstY, srcX, 0, w - srcX, srcY, null);
        g.drawImage(img, x + dstX, y + height - dstY, x + width - dstX, y + height, srcX, h - srcY, w - srcX, h, null);
        g.drawImage(img, x, y + dstY, x + dstX, y + height - dstY, 0, srcY, srcX, h - srcY, null);
        g.drawImage(img, x + width - dstX, y + dstY, x + width, y + height - dstY, w - srcX, srcY, w, h - srcY, null);

        g.drawImage(img, x + dstX, y + dstY, x + width - dstX, y + height - dstY, srcX, srcY, w - srcX, h - srcY, null);
    }

    public void draw9SliceButton(Graphics2D g2d, Rectangle rect, String text, BufferedImage btnImg,
                                 boolean hovered, Color textColor, float fontSize, int textStyle) {
        BufferedImage targetImg = (btnImg != null) ? btnImg : (button1 != null ? button1 : btnDark);
        if (targetImg != null) {
            draw9Slice(g2d, targetImg, rect.x, rect.y, rect.width, rect.height, 8);
        } else {
            g2d.setColor(new Color(35, 38, 52, 230));
            g2d.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 8, 8);
            g2d.setColor(new Color(170, 140, 90));
            g2d.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 8, 8);
        }

        if (hovered) {
            Composite oldComp = g2d.getComposite();
            Stroke oldStroke = g2d.getStroke();
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.14f));
            g2d.setColor(new Color(255, 240, 175));
            g2d.fillRoundRect(rect.x + 3, rect.y + 3, Math.max(1, rect.width - 6), Math.max(1, rect.height - 6), 6, 6);
            g2d.setComposite(oldComp);

            g2d.setColor(new Color(255, 220, 110, 210));
            g2d.setStroke(new BasicStroke(1.5f));
            g2d.drawRoundRect(rect.x + 1, rect.y + 1, rect.width - 3, rect.height - 3, 6, 6);
            g2d.setStroke(oldStroke);
        }

        if (text != null && !text.isEmpty()) {
            g2d.setFont(fontText.deriveFont(Font.BOLD, fontSize));
            FontMetrics fm = g2d.getFontMetrics();
            int tw = fm.stringWidth(text);
            int tx = rect.x + (rect.width - tw) / 2;
            int ty = rect.y + (rect.height - fm.getHeight()) / 2 + fm.getAscent();
            drawStylizedText(g2d, text, tx, ty, textColor, textStyle);
        }
    }

    public void drawDurabilityVignette(Graphics2D g, int x, int y, int width, int height, Equipment eq) {
        if (eq == null || eq.MaxDurability <= 0 || eq.Durability >= eq.MaxDurability)
            return;
        float ratio = Math.max(0.0f, Math.min(1.0f, (float) eq.Durability / eq.MaxDurability));
        float missing = 1.0f - ratio;

        Color midColor, edgeColor;
        if (ratio == 0.0f) {
            midColor = new Color(15, 15, 20, 140);
            edgeColor = new Color(5, 5, 10, 235);
        } else {
            Color base = Color.getHSBColor(ratio * 0.11f, 0.85f + missing * 0.15f, 0.85f - missing * 0.30f);
            int alpha = (int) (220 * Math.pow(missing, 1.2));
            if (ratio < 0.25f) {
                alpha = Math.min(245, Math.max(100, alpha + (int) (30 * Math.sin(System.currentTimeMillis() * 0.008))));
            }
            midColor = new Color(base.getRed(), base.getGreen(), base.getBlue(), 0);
            edgeColor = new Color(base.getRed(), base.getGreen(), base.getBlue(), alpha);
        }

        RadialGradientPaint p = new RadialGradientPaint(
                x + width / 2f, y + height / 2f, width / 2f,
                new float[] { 0.0f, 0.45f, 1.0f },
                new Color[] { new Color(0, 0, 0, 0), midColor, edgeColor });
        Paint old = g.getPaint();
        g.setPaint(p);
        g.fillRoundRect(x + 4, y + 4, width - 8, height - 8, 8, 8);
        g.setPaint(old);
    }
}