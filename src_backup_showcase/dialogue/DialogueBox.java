package dialogue;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import font.Fonts;
import main.gamepanel;

public class DialogueBox {
    private static final Color OUTER_SHADOW     = new Color(4, 5, 10, 215);
    private static final Color PANEL_TOP        = new Color(13, 15, 23, 238);
    private static final Color PANEL_BOTTOM     = new Color(20, 22, 32, 244);
    private static final Color BORDER_DARK      = new Color(6, 7, 12);
    private static final Color BORDER_IRON      = new Color(64, 68, 84);
    private static final Color TRIM_GOLD        = new Color(152, 122, 72);
    private static final Color TRIM_GOLD_BRIGHT = new Color(206, 174, 110);

    private static final Color NAME_BG          = new Color(26, 16, 22, 245);
    private static final Color NAME_TEXT        = new Color(238, 214, 162);
    private static final Color BODY_TEXT        = new Color(226, 222, 212);
    private static final Color MUTED_HINT       = new Color(140, 138, 148);

    private static final Color CHOICE_BG        = new Color(14, 16, 24, 242);
    private static final Color CHOICE_SEL_BG    = new Color(36, 26, 32, 248);
    private static final Color CHOICE_TEXT      = new Color(172, 170, 178);

    private int animTick = 0;

    public DialogueBox() {
    }

    public void draw(Graphics2D g2, gamepanel gp, DialogueNode node, int visibleChars, int selectedChoice) {
        if (node == null || gp == null) return;
        animTick++;

        Object oldAA = g2.getRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        boolean hasPortrait = (node.portrait != null);
        int marginX = hasPortrait ? 76 : 120;
        int frameSize = 148;
        int boxH = 140;

        int frameX = marginX;
        int frameY = gp.height - frameSize - 28;

        int boxX = hasPortrait ? (frameX + frameSize + 12) : marginX;
        int boxW = (gp.width - marginX) - boxX;
        int boxY = gp.height - boxH - 32;

        drawGothicPanel(g2, boxX, boxY, boxW, boxH, true);

        if (hasPortrait) {
            drawGothicPanel(g2, frameX, frameY, frameSize, frameSize, true);

            g2.setColor(new Color(8, 9, 14, 220));
            g2.fillRect(frameX + 8, frameY + 8, frameSize - 16, frameSize - 16);

            int pad = 14;
            int inner = frameSize - pad * 2;
            Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.drawImage(node.portrait, frameX + pad, frameY + pad, inner, inner, null);
            if (oldInterp != null) g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
        }

        if (node.speaker != null && !node.speaker.isEmpty()) {
            g2.setFont(Fonts.get(Fonts.font1, Font.BOLD, 16f));
            FontMetrics fmName = g2.getFontMetrics();
            int nameW = fmName.stringWidth(node.speaker);
            int bannerW = Math.max(150, nameW + 40);
            int bannerH = 34;
            int bannerX = boxX + 16;
            int bannerY = boxY - 20;

            g2.setColor(BORDER_DARK);
            g2.fillRect(bannerX - 2, bannerY - 2, bannerW + 4, bannerH + 4);
            g2.setColor(NAME_BG);
            g2.fillRect(bannerX, bannerY, bannerW, bannerH);
            g2.setColor(TRIM_GOLD);
            g2.drawRect(bannerX, bannerY, bannerW - 1, bannerH - 1);
            g2.setColor(BORDER_IRON);
            g2.drawRect(bannerX + 2, bannerY + 2, bannerW - 5, bannerH - 5);

            g2.setColor(TRIM_GOLD_BRIGHT);
            g2.fillRect(bannerX + 7, bannerY + bannerH / 2 - 2, 4, 4);
            g2.fillRect(bannerX + bannerW - 11, bannerY + bannerH / 2 - 2, 4, 4);

            g2.setColor(BORDER_DARK);
            g2.drawString(node.speaker, bannerX + 21, bannerY + 23);
            g2.setColor(NAME_TEXT);
            g2.drawString(node.speaker, bannerX + 20, bannerY + 22);
        }

        String fullText = node.text != null ? node.text : "";
        String shown = fullText.substring(0, Math.min(visibleChars, fullText.length()));
        g2.setFont(Fonts.get(Fonts.font1, Font.PLAIN, 18f));
        int textX = boxX + 26;
        int textY = boxY + 42;
        int maxTextW = boxW - 52;
        drawWrappedText(g2, shown, textX, textY, maxTextW, 27);

        boolean finishedTyping = visibleChars >= fullLenSafe(fullText);
        if (finishedTyping && !node.choices.isEmpty()) {
            drawChoices(g2, node.choices, selectedChoice, boxX + boxW - 330, boxY - 14);
        } else if (finishedTyping) {
            int pulse = (animTick / 18) % 2;
            int cx = boxX + boxW - 30;
            int cy = boxY + boxH - 22 + pulse * 2;

            g2.setColor(TRIM_GOLD_BRIGHT);
            g2.fillPolygon(
            new int[]{ cx, cx + 6, cx, cx - 6 },
            new int[]{ cy - 6, cy, cy + 6, cy },
            4
            );
            g2.setFont(Fonts.get(Fonts.font1, Font.PLAIN, 12f));
            g2.setColor(MUTED_HINT);
            g2.drawString("[E / Space]", cx - 86, cy + 4);
        }

        if (oldAA != null) {
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, oldAA);
        }
    }

    private void drawGothicPanel(Graphics2D g2, int x, int y, int w, int h, boolean withCorners) {
        g2.setColor(OUTER_SHADOW);
        g2.fillRect(x - 4, y - 4, w + 8, h + 8);

        GradientPaint gpFill = new GradientPaint(x, y, PANEL_TOP, x, y + h, PANEL_BOTTOM);
        Paint oldPaint = g2.getPaint();
        g2.setPaint(gpFill);
        g2.fillRect(x, y, w, h);
        g2.setPaint(oldPaint);

        g2.setColor(BORDER_DARK);
        g2.drawRect(x, y, w - 1, h - 1);
        g2.setColor(BORDER_IRON);
        g2.drawRect(x + 2, y + 2, w - 5, h - 5);
        g2.setColor(TRIM_GOLD);
        g2.drawRect(x + 4, y + 4, w - 9, h - 9);

        if (withCorners) {
            drawCornerOrnament(g2, x + 2, y + 2, 1, 1);
            drawCornerOrnament(g2, x + w - 3, y + 2, -1, 1);
            drawCornerOrnament(g2, x + 2, y + h - 3, 1, -1);
            drawCornerOrnament(g2, x + w - 3, y + h - 3, -1, -1);
        }
    }

    private void drawCornerOrnament(Graphics2D g2, int cx, int cy, int dx, int dy) {
        g2.setColor(TRIM_GOLD_BRIGHT);
        g2.fillRect(cx - (dx < 0 ? 3 : 0), cy - (dy < 0 ? 3 : 0), 4, 4);
        g2.setColor(TRIM_GOLD);
        g2.fillRect(cx + dx * 6 - (dx < 0 ? 5 : 0), cy - (dy < 0 ? 1 : 0), 6, 2);
        g2.fillRect(cx - (dx < 0 ? 1 : 0), cy + dy * 6 - (dy < 0 ? 5 : 0), 2, 6);
    }

    private int fullLenSafe(String s) {
        return s != null ? s.length() : 0;
    }

    private void drawChoices(Graphics2D g2, List<DialogueNode.Choice> choices, int selected, int x, int bottomY) {
        int rowH = 38;
        int padY = 12;
        int w = 320;
        int h = choices.size() * rowH + padY * 2;
        int y = bottomY - h;

        drawGothicPanel(g2, x, y, w, h, false);

        g2.setFont(Fonts.get(Fonts.font1, Font.BOLD, 15f));
        for (int i = 0; i < choices.size(); i++) {
            int rowY = y + padY + i * rowH;
            boolean isSel = (i == selected);

            int rowX = x + 12;
            int rowW = w - 24;
            int boxH = 28;

            g2.setColor(isSel ? CHOICE_SEL_BG : CHOICE_BG);
            g2.fillRect(rowX, rowY + 4, rowW, boxH);
            g2.setColor(isSel ? TRIM_GOLD_BRIGHT : BORDER_IRON);
            g2.drawRect(rowX, rowY + 4, rowW - 1, boxH - 1);

            if (isSel) {
                int dx = rowX + 12;
                int dy = rowY + 18;
                g2.setColor(TRIM_GOLD_BRIGHT);
                g2.fillPolygon(
                new int[]{ dx - 4, dx, dx + 4, dx },
                new int[]{ dy, dy - 4, dy, dy + 4 },
                4
                );
            }

            g2.setColor(BORDER_DARK);
            g2.drawString(choices.get(i).label, rowX + 25, rowY + 24);
            g2.setColor(isSel ? NAME_TEXT : CHOICE_TEXT);
            g2.drawString(choices.get(i).label, rowX + 24, rowY + 23);
        }
    }

    private void drawWrappedText(Graphics2D g2, String text, int x, int y, int maxW, int lineH) {
        FontMetrics fm = g2.getFontMetrics();
        List<String> lines = new ArrayList<>();
        for (String para : text.split("\\n")) {
            StringBuilder cur = new StringBuilder();
            for (String word : para.split(" ")) {
                String test = cur.length() == 0 ? word : cur + " " + word;
                if (fm.stringWidth(test) > maxW && cur.length() > 0) {
                    lines.add(cur.toString());
                    cur = new StringBuilder(word);
                } else {
                    cur = new StringBuilder(test);
                }
            }
            if (cur.length() > 0) lines.add(cur.toString());
        }
        for (int i = 0; i < lines.size(); i++) {
            g2.setColor(BORDER_DARK);
            g2.drawString(lines.get(i), x + 1, y + i * lineH + 1);
            g2.setColor(BODY_TEXT);
            g2.drawString(lines.get(i), x, y + i * lineH);
        }
    }
}
