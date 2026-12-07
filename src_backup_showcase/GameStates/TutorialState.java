package GameStates;

import java.awt.*;
import java.awt.image.BufferedImage;
import font.Fonts;
import main.gamepanel;

public class TutorialState extends GameState {
    private final UITheme theme;
    private int activeTab = 0;
    private int hoverTab = -1;
    private boolean antidoubleclick = false;

    private static final String[] TAB_TITLES = {
        "CONTROLS & KEYS",
        "STATUS & REACTIONS",
        "SOUL & SKILLS",
        "WORLD & NPCs"
    };

    private static final Color[] TAB_ACCENTS = {
        new Color(115, 215, 255),
        new Color(255, 165, 75),
        new Color(185, 130, 255),
        new Color(125, 240, 175)
    };

    private final Rectangle mainPanelRect = new Rectangle(56, 168, 1168, 496);
    private final Rectangle closeBtnRect = new Rectangle(1108, 42, 114, 36);

    public TutorialState(StateManager sm, gamepanel gp) {
        super(sm, gp);
        this.theme = new UITheme();
    }

    @Override
    public void enter() {
        antidoubleclick = gp.mouseHandler.mouseClicked;
    }

    private Rectangle getTabRect(int idx) {
        int tabW = 277;
        int gap = 20;
        return new Rectangle(56 + idx * (tabW + gap), 112, tabW, 46);
    }

    @Override
    public void update() {
        if (gp.keyHandler.esc || gp.keyHandler.inventory) {
            gp.keyHandler.esc = false;
            gp.keyHandler.inventory = false;
            smg.changeState(smg.playstate);
            return;
        }

        int mx = gp.mouseHandler.mouseX;
        int my = gp.mouseHandler.mouseY;
        hoverTab = -1;
        for (int i = 0; i < TAB_TITLES.length; i++) {
            if (getTabRect(i).contains(mx, my)) {
                hoverTab = i;
                break;
            }
        }

        if (gp.mouseHandler.mouseClicked && !antidoubleclick) {
            if (closeBtnRect.contains(mx, my)) {
                gp.playSound(entities.SoundURL.UI_CLOSE);
                smg.changeState(smg.playstate);
                return;
            }
            for (int i = 0; i < TAB_TITLES.length; i++) {
                if (getTabRect(i).contains(mx, my)) {
                    if (activeTab != i) {
                        activeTab = i;
                        gp.playSound(entities.SoundURL.UI_CLICK);
                    }
                    break;
                }
            }
        }
        antidoubleclick = gp.mouseHandler.mouseClicked;
    }

    @Override
    public void draw(Graphics g) {
        if (smg.playstate != null) {
            smg.playstate.draw(g);
        }

        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

        g2d.setColor(new Color(6, 8, 16, 215));
        g2d.fillRect(0, 0, gp.width, gp.height);

        if (theme.panelBg != null) {
            g2d.drawImage(theme.panelBg, 0, 0, gp.width, gp.height, null);
        }

        g2d.setFont(Fonts.get(Fonts.font1, Font.BOLD, 24f));
        theme.drawStylizedText(g2d, "SANCTUARY CODEX — ADVENTURER'S TUTORIAL", 58, 68, new Color(255, 224, 132), 3);

        boolean closeHov = closeBtnRect.contains(gp.mouseHandler.mouseX, gp.mouseHandler.mouseY);
        theme.draw9SliceButton(g2d, closeBtnRect, "CLOSE [ESC]", theme.btnRedWide, closeHov, Color.WHITE, 12f, 2);

        for (int i = 0; i < TAB_TITLES.length; i++) {
            Rectangle tab = getTabRect(i);
            boolean isActive = (i == activeTab);
            boolean isHov = (i == hoverTab);
            BufferedImage tabBg = isActive
                ? (theme.btnAmber != null ? theme.btnAmber : theme.btnGreen)
                : (theme.btnDarkWide != null ? theme.btnDarkWide : theme.sectionBoxBg);
            theme.draw9SliceButton(g2d, tab, TAB_TITLES[i], tabBg, isHov,
                isActive ? new Color(255, 245, 195) : TAB_ACCENTS[i], 14f, 2);
            if (isActive) {
                g2d.setColor(TAB_ACCENTS[i]);
                g2d.drawRoundRect(tab.x + 2, tab.y + 2, tab.width - 4, tab.height - 4, 10, 10);
            }
        }

        BufferedImage secBg = (theme.sectionBoxBg != null) ? theme.sectionBoxBg : theme.tooltipBg;
        theme.draw9Slice(g2d, secBg, mainPanelRect.x, mainPanelRect.y, mainPanelRect.width, mainPanelRect.height, 22);
        Color accent = TAB_ACCENTS[activeTab];
        g2d.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 145));
        g2d.drawRoundRect(mainPanelRect.x + 2, mainPanelRect.y + 2, mainPanelRect.width - 4, mainPanelRect.height - 4, 12, 12);

        switch (activeTab) {
            case 0 -> drawControlsPanel(g2d);
            case 1 -> drawStatusPanel(g2d);
            case 2 -> drawSkillsPanel(g2d);
            case 3 -> drawWorldPanel(g2d);
        }
    }

    private void drawCardBox(Graphics2D g2d, int x, int y, int w, int h, String title, Color titleCol) {
        BufferedImage bg = (theme.btnDarkWide != null) ? theme.btnDarkWide : theme.sectionBoxBg;
        theme.draw9Slice(g2d, bg, x, y, w, h, 14);
        g2d.setColor(new Color(titleCol.getRed(), titleCol.getGreen(), titleCol.getBlue(), 120));
        g2d.drawRoundRect(x + 1, y + 1, w - 2, h - 2, 10, 10);
        g2d.setFont(Fonts.get(Fonts.font1, Font.BOLD, 16f));
        theme.drawStylizedText(g2d, title, x + 18, y + 30, titleCol, 2);
    }

    private void drawRow(Graphics2D g2d, int x, int y, String key, Color keyCol, String desc) {
        g2d.setFont(Fonts.get(Fonts.font1, Font.BOLD, 13f));
        theme.drawStylizedText(g2d, key, x, y, keyCol, 1);
        g2d.setFont(Fonts.get(Fonts.font1, Font.PLAIN, 13f));
        theme.drawStylizedText(g2d, desc, x + 150, y, new Color(225, 230, 240), 1);
    }

    private void drawControlsPanel(Graphics2D g2d) {
        int lx = mainPanelRect.x + 22;
        int rx = mainPanelRect.x + 594;
        int ty = mainPanelRect.y + 20;

        drawCardBox(g2d, lx, ty, 552, 220, "MOVEMENT & EVASION", new Color(115, 215, 255));
        drawRow(g2d, lx + 18, ty + 62,  "[A] / [D]",      new Color(255, 225, 115), "Move Left / Move Right");
        drawRow(g2d, lx + 18, ty + 90,  "[SHIFT] + A/D",  new Color(255, 225, 115), "Sprint (faster ground traversal)");
        drawRow(g2d, lx + 18, ty + 118, "[SPACE]",        new Color(255, 225, 115), "Jump & Double Jump (with Coyote Time)");
        drawRow(g2d, lx + 18, ty + 146, "[CTRL]",         new Color(255, 225, 115), "Air Dash / Ground Slide");
        drawRow(g2d, lx + 18, ty + 174, "[Q]",            new Color(255, 225, 115), "Back Dodge (evade incoming hits)");
        drawRow(g2d, lx + 18, ty + 202, "[N] (Mid-Air)",  new Color(255, 225, 115), "Air Slam downward strike");

        drawCardBox(g2d, rx, ty, 552, 220, "COMBAT & SKILLS", new Color(255, 165, 95));
        drawRow(g2d, rx + 18, ty + 62,  "[LEFT CLICK]",   new Color(255, 225, 115), "Melee Combo (Ground, Air & Dodge attacks)");
        drawRow(g2d, rx + 18, ty + 90,  "[1] - [6]",      new Color(255, 225, 115), "Cast Active Skills in Slots 1 to 6");
        drawRow(g2d, rx + 18, ty + 118, "[R] / [E]",      new Color(255, 225, 115), "Cast Active Skill Slots 7 & 8");
        drawRow(g2d, rx + 18, ty + 146, "[Z] / [X] / [C]",new Color(255, 225, 115), "Use Quick Potion Slots 1, 2, 3");
        drawRow(g2d, rx + 18, ty + 174, "[E] (Near NPC)", new Color(255, 225, 115), "Interact with NPCs, Doors, Portals & Obelisks");
        drawRow(g2d, rx + 18, ty + 202, "Soul Gauge",     new Color(115, 230, 255), "Land melee hits to recharge Soul for spells");

        drawCardBox(g2d, lx, ty + 236, 1124, 218, "MENUS, HOTKEYS & DIALOGUE", new Color(145, 240, 175));
        drawRow(g2d, lx + 18, ty + 280, "[B]",            new Color(255, 225, 115), "Open Inventory, Equipment, Active Skills & Passive Skill Tree");
        drawRow(g2d, lx + 18, ty + 310, "[ESC]",          new Color(255, 225, 115), "Open Pause / System Menu or close active shop/inventory windows");
        drawRow(g2d, lx + 18, ty + 340, "[F11]",          new Color(255, 225, 115), "Toggle Borderless Fullscreen (1280x720 scaled)");
        drawRow(g2d, lx + 18, ty + 370, "[W] / [S] / [ENTER]", new Color(255, 225, 115), "Navigate dialogue choices & menu options");
        drawRow(g2d, lx + 18, ty + 400, "Auto-Save",      new Color(145, 240, 175), "Progress auto-saves on map changes, level-ups, closing shops, and Quit");
    }

    private void drawStatusPanel(Graphics2D g2d) {
        int lx = mainPanelRect.x + 22;
        int rx = mainPanelRect.x + 594;
        int ty = mainPanelRect.y + 20;

        drawCardBox(g2d, lx, ty, 552, 454, "CHANNEL 1: DUAL-STATUS REACTIONS", new Color(255, 165, 75));
        g2d.setFont(Fonts.get(Fonts.font1, Font.PLAIN, 12f));
        theme.drawStylizedText(g2d, "Combine two active elemental statuses on a target to detonate:", lx + 18, ty + 52, new Color(200, 205, 220), 1);

        drawRow(g2d, lx + 18, ty + 84,  "THERMAL SHOCK!",    new Color(255, 165, 65),  "Burn + Frozen -> Fire burst + 120px AoE + Debuff");
        drawRow(g2d, lx + 18, ty + 118, "VENOM DETONATE!",   new Color(110, 235, 90),  "Poison + Burn -> Detonates Poison ticks + 160px AoE");
        drawRow(g2d, lx + 18, ty + 152, "OVERLOAD!",         new Color(255, 230, 65),  "Stun + (Burn/Judgment) -> +Stun + 150px Lightning AoE");
        drawRow(g2d, lx + 18, ty + 186, "DIVINE EXECUTION!", new Color(255, 240, 165), "Judgment + Curse -> True Holy execute (Crit <25% HP)");
        drawRow(g2d, lx + 18, ty + 220, "SANCTUARY!",        new Color(125, 250, 195), "(Nature + Heal) or (Shield + Buff) -> Cleanse + HP/Shield");

        g2d.setFont(Fonts.get(Fonts.font1, Font.BOLD, 14f));
        theme.drawStylizedText(g2d, "CHANNEL 2: HIT-TRIGGER REACTIONS", lx + 18, ty + 270, new Color(135, 225, 255), 2);
        drawRow(g2d, lx + 18, ty + 302, "SHATTER!",          new Color(85, 235, 255),  "Heavy hit (>=130% DMG) on Frozen -> 1.6x DMG + Debuff");
        drawRow(g2d, lx + 18, ty + 336, "NIGHTMARE!",        new Color(195, 110, 255), "Any hit on Sleep or Charm -> 2.0x DMG + inflicts Curse");

        g2d.setFont(Fonts.get(Fonts.font1, Font.BOLD, 12f));
        theme.drawStylizedText(g2d, "Tip: Fire Fist (Burn) + Ice Lance (Frozen) or Dark Blister (Poison) = instant AoE!",
            lx + 18, ty + 402, new Color(255, 220, 120), 1);
        theme.drawStylizedText(g2d, "Tip: Vine Whip (Nature) + Cooper's Heal aura triggers Sanctuary automatically!",
            lx + 18, ty + 426, new Color(145, 245, 175), 1);

        drawCardBox(g2d, rx, ty, 552, 454, "CORE STATUS EFFECTS GUIDE", new Color(255, 220, 115));
        drawRow(g2d, rx + 18, ty + 62,  "Burn",     new Color(255, 130, 40),  "Fire DoT + shreds Defense; fuels 3 reactions");
        drawRow(g2d, rx + 18, ty + 96,  "Frozen",   new Color(85, 235, 255),  "Locks movement/attacks; enables Shatter & Thermal");
        drawRow(g2d, rx + 18, ty + 130, "Poison",   new Color(110, 235, 90),  "Deals %HP + flat DoT; detonated by Burn");
        drawRow(g2d, rx + 18, ty + 164, "Stun",     new Color(255, 230, 65),  "Interrupts & locks enemies; chains into Overload");
        drawRow(g2d, rx + 18, ty + 198, "Judgment", new Color(255, 240, 165), "Holy mark from Light Blaster; fuels Divine/Overload");
        drawRow(g2d, rx + 18, ty + 232, "Curse",    new Color(195, 110, 255), "Dark mark from Necro Ball; pairs with Judgment");
        drawRow(g2d, rx + 18, ty + 266, "Nature",   new Color(110, 235, 90),  "Restores HP/Stamina/Shield + boosts Mobility & Haste");
        drawRow(g2d, rx + 18, ty + 300, "Heal/Buff",new Color(125, 250, 195), "Granted by Pet Cooper & pets; pairs for Sanctuary");
        drawRow(g2d, rx + 18, ty + 334, "Debuff",   new Color(255, 115, 115), "Applied by Shatter/Thermal; weakens enemy defenses");
        drawRow(g2d, rx + 18, ty + 368, "Sleep/Charm",new Color(215, 145, 255),"CC marks that shatter for 2.0x Nightmare damage");
    }

    private void drawSkillsPanel(Graphics2D g2d) {
        int lx = mainPanelRect.x + 22;
        int rx = mainPanelRect.x + 594;
        int ty = mainPanelRect.y + 20;

        drawCardBox(g2d, lx, ty, 552, 454, "HOW TO UNLOCK & CAST SKILLS (IMPORTANT)", new Color(185, 130, 255));
        drawRow(g2d, lx + 18, ty + 66,  "1. Buy Scrolls",     new Color(255, 225, 115), "Visit Vaelen (Fox Scholar, right side of Sanctuary)");
        drawRow(g2d, lx + 18, ty + 104, "2. Soul Release!",   new Color(100, 235, 255), "MUST buy & unlock [Scroll of Soul Release] FIRST!");
        drawRow(g2d, lx + 18, ty + 142, "3. Consume Scroll",  new Color(255, 225, 115), "Press [B] -> Equipment/Bag -> use Scroll to learn it");
        drawRow(g2d, lx + 18, ty + 180, "4. Spend Skill Pts", new Color(255, 225, 115), "Open [B] -> Active Skill -> click UNLOCK / UPGRADE");
        drawRow(g2d, lx + 18, ty + 218, "5. Equip to Slot",   new Color(255, 225, 115), "Select a learned skill, then click Slot [1..6, R, E]");
        drawRow(g2d, lx + 18, ty + 262, "Why Locked?",        new Color(255, 125, 115), "All Arcane/Ultimate tabs stay sealed until Soul Release!");
        drawRow(g2d, lx + 18, ty + 300, "Skill Books",        new Color(145, 240, 175), "Enemies drop Active & Passive Skill Books for extra SP");

        drawCardBox(g2d, rx, ty, 552, 454, "PASSIVE TREE, HASTE & GEAR STATS", new Color(255, 205, 110));
        drawRow(g2d, rx + 18, ty + 66,  "Passive Tree",       new Color(255, 225, 115), "Open [B] -> Passive Skill to invest Passive Points");
        drawRow(g2d, rx + 18, ty + 104, "Keystones",          new Color(255, 165, 95),  "Unlock major nodes (Blood Frenzy, Emergency Shield, etc.)");
        drawRow(g2d, rx + 18, ty + 142, "Haste Stat",         new Color(115, 215, 255), "Speeds up both melee swings and spell cast animations");
        drawRow(g2d, rx + 18, ty + 180, "Energy Shield",      new Color(195, 145, 255), "Purple bar absorbs damage before HP & recharges");
        drawRow(g2d, rx + 18, ty + 218, "Weapons & Gems",     new Color(145, 240, 175), "Equip weapons/shields & socket Gems in [B] -> Equipment");
    }

    private void drawWorldPanel(Graphics2D g2d) {
        int lx = mainPanelRect.x + 22;
        int rx = mainPanelRect.x + 594;
        int ty = mainPanelRect.y + 20;

        drawCardBox(g2d, lx, ty, 552, 454, "SANCTUARY NPCs & TRAINING ARENA", new Color(125, 240, 175));
        drawRow(g2d, lx + 18, ty + 64,  "Orik (Blacksmith)",  new Color(255, 185, 105), "Upgrade, Reforge, Craft biome gear & Salvage items");
        drawRow(g2d, lx + 18, ty + 102, "Elara (Jeweler)",    new Color(135, 215, 255), "Fuse Gems into higher tiers & socket them into gear");
        drawRow(g2d, lx + 18, ty + 140, "Lyra (Potion Sage)", new Color(145, 245, 165), "Sells HP, Stamina & combat potions for slots [Z/X/C]");
        drawRow(g2d, lx + 18, ty + 178, "Vaelen (Scholar)",   new Color(255, 225, 115), "Sells Skill Scrolls (Soul, Arcane, Ultimate Arts)");
        drawRow(g2d, lx + 18, ty + 216, "Training Arena",     new Color(255, 225, 115), "Wooden door on upper ledge -> infinite-HP Dummies!");
        drawRow(g2d, lx + 18, ty + 254, "Obelisk Portal",     new Color(185, 130, 255), "Press [E] at the Obelisk to enter Biome 1: The Botane");

        drawCardBox(g2d, rx, ty, 552, 454, "BIOME PROGRESSION & PET COOPER", new Color(255, 195, 115));
        drawRow(g2d, rx + 18, ty + 64,  "4 Biomes",           new Color(255, 225, 115), "The Botane -> Sunset Valley -> Rocky Pass -> Sporewood");
        drawRow(g2d, rx + 18, ty + 102, "Stage Portals",      new Color(135, 215, 255), "Clear Stage 1 -> 2 -> 3 -> Boss Arena in each biome");
        drawRow(g2d, rx + 18, ty + 140, "Pet Cooper",         new Color(145, 245, 165), "Locked at start! Find Marek in Sunset Valley Spawn");
        drawRow(g2d, rx + 18, ty + 178, "Rescue Cost",        new Color(255, 215, 100), "2,500 Coin + 5 Solar Ember Shard + 3 Magic Dust");
        drawRow(g2d, rx + 18, ty + 216, "Cooper's Aura",      new Color(125, 250, 195), "Grants HealStatus (20s) -> pairs with Vine Whip!");
        drawRow(g2d, rx + 18, ty + 254, "Death Recovery",     new Color(255, 145, 145), "Defeat returns you safely to Sanctuary with full HP");
    }
}
