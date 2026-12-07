package GameStates;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

import entities.StatModifier;
import items.Equipment;
import items.Item;
import items.Rarity.rarity;
import main.gamepanel;

public class ItemTooltip {
    private final gamepanel gp;
    private final UITheme theme;

    public ItemTooltip(gamepanel gp, UITheme theme) {
        this.gp = gp;
        this.theme = theme;
    }

    public void draw(Graphics2D g2d, Item hoveredItem, Equipment equippedCompare, boolean isEquippedItem, int mx, int my) {
        if (hoveredItem == null) return;

        List<String> lines = new ArrayList<>();
        List<Color> colors = new ArrayList<>();
        Color rarityColor = theme.getRarityColor(
        hoveredItem.rarestatus != null ? hoveredItem.rarestatus.rare : rarity.COMMON);

        if (hoveredItem instanceof Equipment eq) {
            String upgStr = (eq.upgradelevel > 0) ? " +" + eq.upgradelevel : "";
            lines.add(eq.name + upgStr);
            colors.add(rarityColor);

            lines.add("[" + eq.rarestatus.rare.name() + " " + eq.equipType.name() + "]  •  Lv. " + eq.level);
            colors.add(new Color(180, 180, 190));

            String gsLine = "Gear Score: " + eq.gearScore;
            Color gsColor = new Color(255, 215, 70);
            if (!isEquippedItem) {
                int equippedGS = (equippedCompare != null) ? equippedCompare.gearScore : 0;
                int diff = eq.gearScore - equippedGS;
                if (diff > 0) {
                    gsLine += "  (+" + diff + ")";
                    gsColor = new Color(90, 240, 110);
                } else if (diff < 0) {
                    gsLine += "  (" + diff + ")";
                    gsColor = new Color(255, 90, 90);
                }
            }
            lines.add(gsLine);
            colors.add(gsColor);

            lines.add("---SEPARATOR---");
            colors.add(Color.GRAY);

            addStatLineIfPositive(lines, colors, "ATK: +", eq.finalatkBonus);
            addStatLineIfPositive(lines, colors, "DEF: +", eq.finaldefBonus);
            addStatLineIfPositive(lines, colors, "Max HP: +", eq.finalhpBonus);
            addStatLineIfPositive(lines, colors, "Energy Shield: +", eq.finalEnergyShieldBonus);
            addStatLineIfPositive(lines, colors, "Max Stamina: +", eq.finalManaBonus);
            addStatLineIfPositive(lines, colors, "Soul Energy: +", eq.finalSoulEnergyBonus);

            addPercentLineIfPositive(lines, colors, "Haste", eq.finalHasteBonus);
            addPercentLineIfPositive(lines, colors, "Crit Rate", eq.finalCritRateBonus);
            addPercentLineIfPositive(lines, colors, "Crit DMG", eq.finalCritSeverityBonus);

            if (eq.substats != null && !eq.substats.isEmpty()) {
                lines.add("---SEPARATOR---");
                colors.add(Color.GRAY);
                for (StatModifier mod : eq.substats) {
                    String subText = formatSubstatLine(mod);
                    if (!subText.isEmpty()) {
                        lines.add("• " + subText);
                        colors.add(new Color(110, 210, 255));
                    }
                }
            }

            lines.add("---EMPTY---");
            colors.add(Color.BLACK);
            lines.add("Durability: " + eq.Durability + "/" + eq.MaxDurability);
            colors.add(Color.WHITE);
        }

        else {
            lines.add(hoveredItem.name);
            colors.add(rarityColor);
            lines.add("---SEPARATOR---");
            colors.add(Color.GRAY);
            if (hoveredItem.description != null && !hoveredItem.description.isEmpty()) {
                g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 15f));
                FontMetrics descFm = g2d.getFontMetrics();
                int maxDescW = 300;
                for (String para : hoveredItem.description.split("\\n")) {
                    StringBuilder cur = new StringBuilder();
                    for (String word : para.split(" ")) {
                        String test = cur.length() == 0 ? word : cur + " " + word;
                        if (descFm.stringWidth(test) > maxDescW && cur.length() > 0) {
                            lines.add(cur.toString());
                            colors.add(Color.LIGHT_GRAY);
                            cur = new StringBuilder(word);
                        } else {
                            cur = new StringBuilder(test);
                        }
                    }
                    if (cur.length() > 0) {
                        lines.add(cur.toString());
                        colors.add(Color.LIGHT_GRAY);
                    }
                }
            }
            lines.add("---EMPTY---");
            colors.add(Color.BLACK);
        }

        int paddingX = 30;
        int paddingTop = 50;
        int lineHeight = 22;
        int boxWidth = 280;
        int boxHeight = paddingTop + 20;

        g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 15f));
        for (String line : lines) {
            if (line.equals("---SEPARATOR---")) {
                boxHeight += 12;
            } else if (line.equals("---EMPTY---")) {
                boxHeight += 20;
            } else {
                boxHeight += lineHeight;
                int strW = g2d.getFontMetrics().stringWidth(line);
                if (strW + paddingX * 2 > boxWidth) {
                    boxWidth = strW + paddingX * 2;
                }
            }
        }
        boxWidth += 35;

        int tipX = mx + 20;
        int tipY = my + 20;
        if (tipX + boxWidth > gp.width - 15) tipX = mx - boxWidth - 15;
        if (tipY + boxHeight > gp.height - 15) tipY = gp.height - boxHeight - 15;

        if (theme.tooltipBg != null) {
            theme.draw9Slice(g2d, theme.tooltipBg, tipX, tipY, boxWidth, boxHeight, 12);
        } else {
            g2d.setColor(new Color(15, 15, 20, 240));
            g2d.fillRoundRect(tipX, tipY, boxWidth, boxHeight, 8, 8);
            g2d.setColor(rarityColor);
            g2d.drawRoundRect(tipX, tipY, boxWidth, boxHeight, 8, 8);
        }

        if (hoveredItem.image != null) {
            int iconSize = 46;
            int iconX = tipX + boxWidth - iconSize - paddingX + 5;
            int iconY = tipY + paddingX - 2;

            g2d.setColor(new Color(255, 255, 255, 25));
            g2d.fillRoundRect(iconX, iconY, iconSize, iconSize, 6, 6);
            g2d.drawImage(hoveredItem.image, iconX, iconY, iconSize, iconSize, null);
            g2d.setColor(rarityColor);
            g2d.drawRoundRect(iconX, iconY, iconSize, iconSize, 6, 6);
        }

        int currentY = tipY + paddingTop;
        for (int i = 0; i < lines.size(); i++) {
            String text = lines.get(i);
            if (text.equals("---SEPARATOR---")) {
                if (theme.divider != null) {
                    g2d.drawImage(theme.divider, tipX + paddingX, currentY - 8, boxWidth - (paddingX * 2), 4, null);
                } else {
                    g2d.setColor(new Color(255, 255, 255, 60));
                    g2d.drawLine(tipX + paddingX, currentY - 5, tipX + boxWidth - paddingX, currentY - 5);
                }
                currentY += 12;
                continue;
            }
            if (text.equals("---EMPTY---")) {
                currentY += 20;
                continue;
            }

            if (i == 0) {
                g2d.setFont(theme.fontTitle.deriveFont(Font.BOLD, 22f));
                if (theme.namePanel != null) {
                    theme.draw9Slice(g2d, theme.namePanel, tipX + paddingX - 8, currentY - 21, boxWidth - (paddingX * 2) - 45, 28, 6);
                }
                theme.drawStylizedText(g2d, text, tipX + paddingX, currentY, colors.get(i), 4);
                currentY += lineHeight + 4;
                continue;
            } else if (text.startsWith("Gear Score")) {
                g2d.setFont(theme.fontTitle.deriveFont(Font.BOLD, 16f));
            } else if (text.startsWith("[")) {
                g2d.setFont(theme.fontText.deriveFont(Font.ITALIC, 13f));
            } else {
                g2d.setFont(theme.fontText.deriveFont(Font.PLAIN, 15f));
            }

            theme.drawStylizedText(g2d, text, tipX + paddingX, currentY, colors.get(i), 1);
            currentY += lineHeight;
        }

        int sellPrice = hoveredItem.id * 15 + 10;
        String sellText = "Sell Value: " + sellPrice;
        g2d.setFont(theme.fontText.deriveFont(Font.BOLD, 14f));
        int sellW = g2d.getFontMetrics().stringWidth(sellText);
        int sellX = tipX + boxWidth - sellW - paddingX - 22;
        theme.drawStylizedText(g2d, sellText, sellX, tipY + boxHeight - 24, Color.WHITE, 1);

        g2d.setColor(new Color(255, 215, 0));
        g2d.fillOval(sellX + sellW + 6, tipY + boxHeight - 36, 14, 14);
        g2d.setColor(new Color(180, 130, 0));
        g2d.drawOval(sellX + sellW + 6, tipY + boxHeight - 36, 14, 14);
    }

    private void addStatLineIfPositive(List<String> lines, List<Color> colors, String prefix, int value) {
        if (value > 0) {
            lines.add(prefix + value);
            colors.add(Color.WHITE);
        }
    }

    private void addPercentLineIfPositive(List<String> lines, List<Color> colors, String label, double value) {
        if (value > 0) {
            lines.add(String.format("%s: +%.1f%%", label, value * 100));
            colors.add(Color.WHITE);
        }
    }

    private String formatSubstatLine(StatModifier mod) {
        if (mod == null) return "";
        if (mod.damage > 0)          return "ATK: +" + Math.round(mod.damage);
        if (mod.defense > 0)         return "DEF: +" + Math.round(mod.defense);
        if (mod.maxHp > 0)           return "HP: +" + Math.round(mod.maxHp);
        if (mod.maxEnergyShield > 0) return "Shield: +" + Math.round(mod.maxEnergyShield);
        if (mod.maxMana > 0)         return "Stamina: +" + Math.round(mod.maxMana);
        if (mod.maxSoulEnergy > 0)   return "Soul: +" + Math.round(mod.maxSoulEnergy);
        if (mod.hpRegen > 0)         return String.format("Sub HP Regen: +%.1f/s", mod.hpRegen);
        if (mod.staminaRegen > 0)    return String.format("Stamina Regen: +%.1f/s", mod.staminaRegen);
        if (mod.haste > 0)           return String.format("Haste: +%.1f%%", mod.haste * 100);
        if (mod.armorPen > 0)        return String.format("Armor Pen: +%.1f%%", mod.armorPen * 100);
        if (mod.critRate > 0)        return String.format("Crit Rate: +%.1f%%", mod.critRate * 100);
        if (mod.critSeverity > 0)    return String.format("Crit DMG: +%.1f%%", mod.critSeverity * 100);
        if (mod.skillRecovery > 0)   return String.format("Cooldown: +%.1f%%", mod.skillRecovery * 100);
        if (mod.controlPower > 0)    return String.format("CC Power: +%.1f%%", mod.controlPower * 100);
        if (mod.blockRate > 0)       return String.format("Block Rate: +%.1f%%", mod.blockRate * 100);
        if (mod.blockSeverity > 0)   return String.format("Block Power: +%.1f%%", mod.blockSeverity * 100);
        if (mod.controlResist > 0)   return String.format("CC Resist: +%.1f%%", mod.controlResist * 100);
        if (mod.mobility > 0)        return String.format("Mobility: +%.1f%%", mod.mobility * 100);
        if (mod.expGain > 0)         return String.format("EXP Gain: +%.1f%%", mod.expGain * 100);
        return "";
    }
}
