package GameStates;

import Skill.KeyStone;
import Skill.PassiveNode;
import Skill.PassiveNode.NodeType;
import Skill.PassiveSkillManager;
import entities.Playertest;
import main.gamepanel;

import java.awt.*;
import java.awt.image.BufferedImage;

public class PassiveSkillPanel {
    private final Playertest player;
    private final gamepanel gp;
    private final UITheme theme;

    private int selectedNodeId = 0;
    private int hoveredNodeId = -1;
    private float pulseTick = 0f;

    private static final Color COLOR_MINOR    = new Color(120, 200, 255);
    private static final Color COLOR_MAJOR    = new Color(255, 195, 55);
    private static final Color COLOR_KEYSTONE = new Color(245, 75, 185);

    private final Rectangle bottomBarRect = new Rectangle(40, 646, 1200, 60);
    private final Rectangle unlockBtnRect = new Rectangle(975, 658, 135, 36);
    private final Rectangle resetBtnRect  = new Rectangle(1120, 658, 100, 36);

    public PassiveSkillPanel(Playertest player, gamepanel gp, UITheme theme) {
        this.player = player;
        this.gp = gp;
        this.theme = theme;
    }

    private PassiveSkillManager getManager() {
        return player.psmng;
    }

    private Color getTierColor(PassiveNode node) {
        if (node == null) return COLOR_MINOR;
        return switch (node.nodetype) {
            case KEYSTONE -> COLOR_KEYSTONE;
            case MAJOR    -> COLOR_MAJOR;
            case MINOR    -> COLOR_MINOR;
        };
    }

    private int getNodeHitRadius(PassiveNode node) {
        if (node == null) return 11;
        return switch (node.nodetype) {
            case KEYSTONE -> 19;
            case MAJOR    -> 15;
            case MINOR    -> 11;
        };
    }

    private int getNodeCost(PassiveNode node) {
        if (node == null) return 1;
        return (node.nodetype == NodeType.KEYSTONE) ? 3 : (node.nodetype == NodeType.MAJOR ? 2 : 1);
    }

    public void update(int mx, int my) {
        pulseTick += 0.05f;
        if (pulseTick > Math.PI * 200) pulseTick = 0f;

        hoveredNodeId = -1;
        PassiveSkillManager psm = getManager();
        if (psm == null || psm.nodes == null) return;

        double bestDist = Double.MAX_VALUE;
        for (int i = 0; i < psm.MAX_NODES; i++) {
            PassiveNode node = psm.nodes[i];
            if (node == null) continue;
            double d = Math.hypot(mx - node.drawX, my - node.drawY);
            if (d <= getNodeHitRadius(node) && d < bestDist) {
                bestDist = d;
                hoveredNodeId = i;
            }
        }
    }

    public void handleMouseClick(int mx, int my) {
        PassiveSkillManager psm = getManager();
        if (psm == null || psm.nodes == null) return;

        if (unlockBtnRect.contains(mx, my)) {
            if (!psm.unlockNode(selectedNodeId)) {
                gp.playSound(entities.SoundURL.UI_ERROR);
            }
            return;
        }

        if (resetBtnRect.contains(mx, my)) {
            resetAllPassives(psm);
            return;
        }

        int clickedId = -1;
        double bestDist = Double.MAX_VALUE;
        for (int i = 0; i < psm.MAX_NODES; i++) {
            PassiveNode node = psm.nodes[i];
            if (node == null) continue;
            double d = Math.hypot(mx - node.drawX, my - node.drawY);
            if (d <= getNodeHitRadius(node) && d < bestDist) {
                bestDist = d;
                clickedId = i;
            }
        }

        if (clickedId != -1) {
            if (selectedNodeId == clickedId && psm.canUnlock(clickedId)) {
                psm.unlockNode(clickedId);
            } else {
                selectedNodeId = clickedId;
                gp.playSound(entities.SoundURL.UI_CLICK);
            }
        }
    }

    private void resetAllPassives(PassiveSkillManager psm) {
        int refunded = 0;
        for (int i = 1; i < psm.MAX_NODES; i++) {
            PassiveNode node = psm.nodes[i];
            if (node != null && node.unlocked) {
                refunded += getNodeCost(node);
                node.unlocked = false;
                if (node instanceof KeyStone ks) {
                    ks.active = false;
                    ks.activetime = 0;
                }
            }
        }
        if (refunded > 0) {
            player.stats.passiveSkillPoints += refunded;
            player.stats.updatePlayerStats(player);
            gp.playSound(entities.SoundURL.PASSIVE_RESET);
        } else {
            gp.playSound(entities.SoundURL.UI_ERROR);
        }
    }

    public void draw(Graphics2D g2d, int mx, int my) {
        PassiveSkillManager psm = getManager();
        if (psm == null || psm.nodes == null) return;

        Stroke oldStroke = g2d.getStroke();

        g2d.setColor(new Color(14, 15, 24, 245));
        g2d.fillRect(0, 86, gp.width, gp.height - 86);

        drawConnections(g2d, psm);
        drawNodes(g2d, psm);
        drawMinimalBottomBar(g2d, psm, mx, my);

        g2d.setStroke(oldStroke);
    }

    private void drawConnections(Graphics2D g2d, PassiveSkillManager psm) {
        for (int i = 0; i < psm.MAX_NODES; i++) {
            PassiveNode child = psm.nodes[i];
            if (child == null || child.parentIds == null) continue;

            for (int parentId : child.parentIds) {
                if (parentId < 0 || parentId >= psm.MAX_NODES) continue;
                PassiveNode parent = psm.nodes[parentId];
                if (parent == null) continue;

                boolean bothUnlocked = parent.unlocked && child.unlocked;
                boolean oneUnlocked  = parent.unlocked ^ child.unlocked;

                if (bothUnlocked) {
                    g2d.setColor(new Color(255, 255, 255, 45));
                    g2d.setStroke(new BasicStroke(4.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2d.drawLine(parent.drawX, parent.drawY, child.drawX, child.drawY);

                    g2d.setColor(new Color(245, 248, 255, 230));
                    g2d.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2d.drawLine(parent.drawX, parent.drawY, child.drawX, child.drawY);
                } else if (oneUnlocked) {
                    g2d.setColor(new Color(240, 245, 255, 115));
                    g2d.setStroke(new BasicStroke(1.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2d.drawLine(parent.drawX, parent.drawY, child.drawX, child.drawY);
                } else {
                    g2d.setColor(new Color(210, 215, 230, 50));
                    g2d.setStroke(new BasicStroke(1.1f));
                    g2d.drawLine(parent.drawX, parent.drawY, child.drawX, child.drawY);
                }
            }
        }
    }

    private void drawNodes(Graphics2D g2d, PassiveSkillManager psm) {
        for (int i = 0; i < psm.MAX_NODES; i++) {
            PassiveNode node = psm.nodes[i];
            if (node == null) continue;

            boolean isSelected = (i == selectedNodeId);
            boolean isHovered  = (i == hoveredNodeId);
            boolean canUnlock  = psm.canUnlock(i);

            switch (node.nodetype) {
                case MINOR    -> drawMinorNode(g2d, node, isSelected, isHovered, canUnlock);
                case MAJOR    -> drawMajorNode(g2d, node, isSelected, isHovered, canUnlock);
                case KEYSTONE -> drawKeystoneNode(g2d, node, isSelected, isHovered, canUnlock);
            }
        }
    }

    private void drawMinorNode(Graphics2D g2d, PassiveNode node, boolean selected, boolean hovered, boolean canUnlock) {
        int x = node.drawX;
        int y = node.drawY;
        int r = 6;
        Color c = COLOR_MINOR;

        if (node.unlocked) {
            g2d.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 55));
            g2d.fillOval(x - r - 3, y - r - 3, (r + 3) * 2, (r + 3) * 2);

            g2d.setColor(new Color(28, 48, 78, 245));
            g2d.fillOval(x - r, y - r, r * 2, r * 2);

            g2d.setColor(c);
            g2d.fillOval(x - 3, y - 3, 6, 6);
        } else {
            g2d.setColor(new Color(26, 28, 40, 240));
            g2d.fillOval(x - r, y - r, r * 2, r * 2);
            if (canUnlock) {
                g2d.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 130));
                g2d.fillOval(x - 2, y - 2, 4, 4);
            }
        }

        g2d.setStroke(new BasicStroke((selected || hovered) ? 2.0f : 1.3f));
        if (selected || hovered) {
            g2d.setColor(Color.WHITE);
        } else if (node.unlocked) {
            g2d.setColor(new Color(220, 240, 255));
        } else if (canUnlock) {
            g2d.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 185));
        } else {
            g2d.setColor(new Color(95, 102, 128, 180));
        }
        g2d.drawOval(x - r, y - r, r * 2, r * 2);

        if (selected) {
            drawSelectionRing(g2d, x, y, r + 4);
        }
    }

    private void drawMajorNode(Graphics2D g2d, PassiveNode node, boolean selected, boolean hovered, boolean canUnlock) {
        int x = node.drawX;
        int y = node.drawY;
        int r = 11;
        Color c = COLOR_MAJOR;

        Polygon hexOuter = createHexagon(x, y, r);
        Polygon hexInner = createHexagon(x, y, r - 3);

        if (node.unlocked) {
            g2d.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 65));
            g2d.fillOval(x - r - 4, y - r - 4, (r + 4) * 2, (r + 4) * 2);

            g2d.setColor(new Color(65, 48, 18, 245));
            g2d.fillPolygon(hexOuter);

            g2d.setColor(c);
            g2d.fillPolygon(hexInner);

            if (node.id == 0) {
                g2d.setColor(Color.WHITE);
                g2d.setStroke(new BasicStroke(2.2f));
                g2d.drawOval(x - 4, y - 4, 8, 8);
            } else {
                g2d.setColor(new Color(255, 245, 200));
                g2d.fillOval(x - 2, y - 2, 4, 4);
            }
        } else {
            g2d.setColor(new Color(32, 30, 46, 240));
            g2d.fillPolygon(hexOuter);
            g2d.setColor(new Color(65, 62, 85));
            g2d.setStroke(new BasicStroke(1.0f));
            g2d.drawPolygon(hexInner);
        }

        g2d.setStroke(new BasicStroke((selected || hovered) ? 2.2f : 1.6f));
        if (selected || hovered) {
            g2d.setColor(Color.WHITE);
        } else if (node.unlocked) {
            g2d.setColor(new Color(255, 235, 150));
        } else if (canUnlock) {
            g2d.setColor(c);
        } else {
            g2d.setColor(new Color(115, 112, 140, 190));
        }
        g2d.drawPolygon(hexOuter);

        if (selected) {
            drawSelectionRing(g2d, x, y, r + 4);
        }
    }

    private void drawKeystoneNode(Graphics2D g2d, PassiveNode node, boolean selected, boolean hovered, boolean canUnlock) {
        int x = node.drawX;
        int y = node.drawY;
        int r = 15;
        Color c = COLOR_KEYSTONE;

        Polygon hexOuter = createHexagon(x, y, r);
        Polygon hexInner = createHexagon(x, y, r - 4);
        Polygon gemCore  = createDiamond(x, y, 5);

        if (node.unlocked) {
            int glowR = r + 4 + (int) (Math.sin(pulseTick * 2.5) * 2);
            g2d.setColor(new Color(c.getRed(), c.getGreen(), c.getBlue(), 75));
            g2d.fillOval(x - glowR, y - glowR, glowR * 2, glowR * 2);

            g2d.setColor(new Color(68, 22, 58, 245));
            g2d.fillPolygon(hexOuter);

            g2d.setColor(c);
            g2d.fillPolygon(hexInner);

            g2d.setColor(Color.WHITE);
            g2d.fillPolygon(gemCore);
        } else {
            g2d.setColor(new Color(38, 28, 48, 245));
            g2d.fillPolygon(hexOuter);
            g2d.setColor(new Color(62, 45, 78));
            g2d.fillPolygon(hexInner);
        }

        g2d.setStroke(new BasicStroke((selected || hovered) ? 2.5f : 1.8f));
        if (selected || hovered) {
            g2d.setColor(Color.WHITE);
        } else if (node.unlocked) {
            g2d.setColor(new Color(255, 220, 115));
        } else if (canUnlock) {
            g2d.setColor(c);
        } else {
            g2d.setColor(new Color(135, 110, 155, 195));
        }
        g2d.drawPolygon(hexOuter);

        if (node instanceof KeyStone ks && ks.unlocked && (ks.active || ks.cooldowntime > 0)) {
            g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 10f));
            String badge = ks.active
            ? String.format("ON %.1fs", ks.activetime / 60.0)
            : String.format("CD %ds", ks.cooldowntime / 60);
            Color badgeCol = ks.active ? new Color(110, 255, 150) : new Color(255, 180, 90);
            int tw = g2d.getFontMetrics().stringWidth(badge);
            theme.drawStylizedText(g2d, badge, x - tw / 2, y + r + 11, badgeCol, 1);
        }

        if (selected) {
            drawSelectionRing(g2d, x, y, r + 5);
        }
    }

    private void drawSelectionRing(Graphics2D g2d, int x, int y, int r) {
        g2d.setColor(new Color(255, 255, 255, 220));
        g2d.setStroke(new BasicStroke(1.4f));
        g2d.drawOval(x - r, y - r, r * 2, r * 2);
    }

    private void drawMinimalBottomBar(Graphics2D g2d, PassiveSkillManager psm, int mx, int my) {
        int activeId = (hoveredNodeId != -1) ? hoveredNodeId : selectedNodeId;
        PassiveNode node = (activeId >= 0 && activeId < psm.MAX_NODES && psm.nodes[activeId] != null)
        ? psm.nodes[activeId] : psm.nodes[0];

        g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 12f));
        java.util.List<String> descLines = (node != null)
        ? wrapTextLines(g2d, node.description, 720)
        : java.util.Collections.emptyList();
        int extraH = Math.max(0, descLines.size() - 1) * 16;
        int barY = bottomBarRect.y - extraH;
        int barH = bottomBarRect.height + extraH;

        if (theme.btnDarkWide != null) {
            theme.draw9Slice(g2d, theme.btnDarkWide, bottomBarRect.x, barY,
            bottomBarRect.width, barH, 14);
        } else {
            g2d.setColor(new Color(18, 20, 32, 235));
            g2d.fillRoundRect(bottomBarRect.x, barY, bottomBarRect.width, barH, 10, 10);
            g2d.setColor(new Color(90, 98, 128, 190));
            g2d.drawRoundRect(bottomBarRect.x, barY, bottomBarRect.width, barH, 10, 10);
        }

        if (node == null) return;

        Color tierCol = getTierColor(node);
        String tierName = switch (node.nodetype) {
            case KEYSTONE -> "KEYSTONE";
            case MAJOR    -> "MAJOR";
            case MINOR    -> "MINOR";
        };
        int cost = getNodeCost(node);

        int leftX = bottomBarRect.x + 28;
        int titleY = barY + 24;
        int descStartY = barY + 46;
        int topRowY = bottomBarRect.y + 24;
        int botRowY = bottomBarRect.y + 46;

        g2d.setFont(theme.fontCursed.deriveFont(Font.BOLD, 16f));
        String title = node.name.toUpperCase();
        theme.drawStylizedText(g2d, title, leftX, titleY, tierCol, 1);

        int tagX = leftX + g2d.getFontMetrics().stringWidth(title) + 12;
        g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 12f));
        String meta = "[" + tierName + " • " + cost + " SP]";
        if (node instanceof KeyStone ks && ks.unlocked) {
            String status = ks.active ? " • ACTIVE" : (ks.cooldowntime > 0 ? " • CD " + (ks.cooldowntime / 60) + "s" : " • READY");
            meta += status;
        }
        theme.drawStylizedText(g2d, meta, tagX, titleY, new Color(185, 195, 220), 1);

        g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 12f));
        for (int i = 0; i < descLines.size(); i++) {
            theme.drawStylizedText(g2d, descLines.get(i), leftX, descStartY + i * 16, Color.WHITE, 1);
        }

        int unlockedCount = 0;
        for (int i = 0; i < psm.MAX_NODES; i++) {
            if (psm.nodes[i] != null && psm.nodes[i].unlocked) unlockedCount++;
        }

        int statX = 815;
        g2d.setFont(theme.fontTitle.deriveFont(Font.BOLD, 15f));
        theme.drawStylizedText(g2d, "SP: " + player.stats.passiveSkillPoints, statX, topRowY, new Color(120, 245, 155), 1);
        g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 12f));
        theme.drawStylizedText(g2d, "Nodes: " + unlockedCount + "/" + psm.MAX_NODES, statX, botRowY, new Color(200, 205, 225), 1);

        PassiveNode selNode = psm.nodes[selectedNodeId];
        boolean canUnlockSel = psm.canUnlock(selectedNodeId);
        boolean hoverUnlock = unlockBtnRect.contains(mx, my);

        String uLabel;
        BufferedImage uBtnImg;
        Color uText;
        if (selNode != null && selNode.unlocked) {
            uLabel = "UNLOCKED";
            uBtnImg = theme.btnGreen;
            uText = new Color(210, 255, 220);
        } else if (canUnlockSel) {
            uLabel = "UNLOCK (" + getNodeCost(selNode) + " SP)";
            uBtnImg = theme.btnAmber;
            uText = Color.WHITE;
        } else {
            uLabel = "LOCKED (" + getNodeCost(selNode) + " SP)";
            uBtnImg = theme.btnDark;
            uText = new Color(175, 180, 195);
        }
        theme.draw9SliceButton(g2d, unlockBtnRect, uLabel, uBtnImg, hoverUnlock, uText, 12f, 1);

        boolean hoverReset = resetBtnRect.contains(mx, my);
        theme.draw9SliceButton(g2d, resetBtnRect, "RESET", theme.btnRed, hoverReset, Color.WHITE, 12f, 1);
    }

    private Polygon createHexagon(int cx, int cy, int r) {
        int[] xs = new int[6];
        int[] ys = new int[6];
        for (int i = 0; i < 6; i++) {
            double angle = Math.PI / 6.0 + (i * Math.PI / 3.0);
            xs[i] = cx + (int) Math.round(Math.cos(angle) * r);
            ys[i] = cy + (int) Math.round(Math.sin(angle) * r);
        }
        return new Polygon(xs, ys, 6);
    }

    private Polygon createDiamond(int cx, int cy, int r) {
        return new Polygon(
        new int[]{ cx, cx + r, cx, cx - r },
        new int[]{ cy - r, cy, cy + r, cy },
        4
        );
    }

    private String fitText(Graphics2D g2d, String text, int maxWidth) {
        if (text == null) return "";
        FontMetrics fm = g2d.getFontMetrics();
        if (fm.stringWidth(text) <= maxWidth) return text;
        String ellipsis = "...";
        int len = text.length();
        while (len > 0 && fm.stringWidth(text.substring(0, len) + ellipsis) > maxWidth) {
            len--;
        }
        return text.substring(0, Math.max(0, len)) + ellipsis;
    }

    private java.util.List<String> wrapTextLines(Graphics2D g2d, String text, int maxW) {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (text == null || text.isEmpty()) return out;
        FontMetrics fm = g2d.getFontMetrics();
        for (String para : text.split("\\n")) {
            StringBuilder cur = new StringBuilder();
            for (String word : para.split(" ")) {
                String test = cur.length() == 0 ? word : cur + " " + word;
                if (fm.stringWidth(test) > maxW && cur.length() > 0) {
                    out.add(cur.toString());
                    cur = new StringBuilder(word);
                } else {
                    cur = new StringBuilder(test);
                }
            }
            if (cur.length() > 0) out.add(cur.toString());
        }
        return out;
    }
}
