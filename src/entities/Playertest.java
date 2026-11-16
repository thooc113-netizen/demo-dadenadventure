package entities;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.image.BufferedImage;

import GameStates.PlayState;
import Skill.ActiveSkillManager;
import Skill.PassiveSkillManager;
import font.Fonts;
import items.Inventory;
import items.ItemRegistry;
import main.gamepanel;
import main.*;
import states.*;

public class Playertest extends Entity {
    int collisionboxX;
    int collisionboxY;
    int collisionboxWidth;
    int collisionboxHeight;
    private String combatMessage = "";
    private int combatMessageTicks;
    public void showCombatMessage(String message) { combatMessage = message; combatMessageTicks = 100; }
    public boolean canStartSkill() {
        if (!isAlive()) return false;
        return currentstate == idlestate || currentstate == walkstate || currentstate == runstate
            || currentstate == idletowalkstate || currentstate == walktoidlestate || currentstate == runstartstate
            || currentstate == runstopstate || currentstate == runturnstate || currentstate == fallstate;
    }
    public State pastatk;
    public Inventory inventory;
    int regencount;
    public Soul soul;
    public boolean SoulReleased;
    public double Soulaccumulate;
    public ActiveSkillManager smng;
    public PassiveSkillManager psmng;
    public Color darkexpandcolor = new Color(10, 10, 10, 155);
    public int expandradius;
    public int expandphase;
    public int squeezephase;
    public int expandage;
    public int maxexpandradius;
    private static BufferedImage zaWarudoSphereCache;
    private static final Color FROZEN_SPACE_TINT = new Color(15, 5, 30, 55);
    private static final java.awt.BasicStroke RING_OUTER_STROKE = new java.awt.BasicStroke(6f);
    private static final java.awt.BasicStroke RING_INNER_STROKE = new java.awt.BasicStroke(2f);
    private static final Color RING_GOLD = new Color(255, 220, 90, 210);
    private static final Color RING_CYAN = new Color(80, 255, 230, 190);
    public java.util.ArrayList<Skill.KeyStone> activeKeystones = new java.util.ArrayList<>();
    private static BufferedImage keystoneFrameImg;
    private static final java.awt.Font KEYSTONE_TIMER_FONT = Fonts.font1;

    private static BufferedImage[] hudCoinIdleFrames;
    private static BufferedImage[] hudGemIdleFrames;
    private static final Font HUD_CURRENCY_FONT = (Fonts.font1 != null)
            ? Fonts.font1.deriveFont(Font.BOLD, 18f)
            : new Font("Arial", Font.BOLD, 18);
    private static final Color HUD_COIN_COLOR = new Color(255, 225, 95);
    private static final Color HUD_GEM_COLOR  = new Color(115, 215, 255);
    private int hudCurrencyTick = 0;
    private int hudCurrencyFrame = 0;

    private static void initKeystoneFrame() {
        if (keystoneFrameImg != null)
            return;
        try (java.io.InputStream is = Playertest.class
                .getResourceAsStream("/Keystone_Icons/00_keystone_diamond_frame.png")) {
            if (is != null)
                keystoneFrameImg = javax.imageio.ImageIO.read(is);
        } catch (Exception ignored) {
        }
    }

    private static BufferedImage[] loadIdleStrip6(String path) {
        BufferedImage[] frames = new BufferedImage[6];
        try (java.io.InputStream is = Playertest.class.getResourceAsStream(path)) {
            if (is != null) {
                BufferedImage sheet = javax.imageio.ImageIO.read(is);
                if (sheet != null) {
                    int fw = sheet.getWidth() / 6;
                    int fh = sheet.getHeight();
                    for (int i = 0; i < 6; i++) {
                        frames[i] = sheet.getSubimage(i * fw, 0, fw, fh);
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return frames;
    }

    private static void initCurrencyIdleFrames() {
        if (hudCoinIdleFrames == null) {
            hudCoinIdleFrames = loadIdleStrip6("/ItemAndResources/gold.png");
        }
        if (hudGemIdleFrames == null) {
            hudGemIdleFrames = loadIdleStrip6("/ItemAndResources/gem_small.png");
        }
    }

    private static void initZaWarudoCache() {
        if (zaWarudoSphereCache != null)
            return;
        int size = 256;
        int half = size / 2;
        zaWarudoSphereCache = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = zaWarudoSphereCache.createGraphics();
        g2.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);

        float[] dist = { 0.0f, 0.72f, 0.88f, 0.95f, 1.0f };
        Color[] colors = {
                new Color(15, 5, 30, 120),
                new Color(45, 10, 85, 165),
                new Color(0, 230, 210, 210),
                new Color(255, 215, 70, 240),
                new Color(0, 0, 0, 0)
        };
        g2.setPaint(new RadialGradientPaint(half, half, half, dist, colors));
        g2.fillOval(0, 0, size, size);
        g2.dispose();
    }

    public Playertest(gamepanel gp, int x, int y, int w, int h) {
        super(gp, x, y, w, h);
        GetImageClass imageLoader = new GetImageClass();
        initZaWarudoCache();
        this.expandphase = 10;
        this.maxexpandradius = 1500;
        this.expandradius = 1;
        initKeystoneFrame();
        initCurrencyIdleFrames();
        BufferedImage[] playerIdleFrames = imageLoader.loadPlayerIdle();
        BufferedImage[] playerWalkFrames = imageLoader.loadPlayerWalk();
        BufferedImage[] idletowalkFrames = imageLoader.loadPlayerIdleToWalk();
        BufferedImage[] jumpFrames = imageLoader.loadPlayerJump();
        BufferedImage[] fallFrames = imageLoader.loadPlayerFall();
        BufferedImage[] rolllandingFrames = imageLoader.loadPlayerRollLanding();
        BufferedImage[] runstartFrames = imageLoader.loadRunStart();
        BufferedImage[] runFrames = imageLoader.loadRun();
        BufferedImage[] runstopFrames = imageLoader.loadRunStop();
        BufferedImage[] runturnFrames = imageLoader.loadRunTurn();
        BufferedImage[] doublejumpFrames = imageLoader.loadPlayerDoubleJump();
        BufferedImage[] atkFrames = imageLoader.loadPlayerAtk();
        BufferedImage[] airdashFrames = imageLoader.loadAerialDash();
        BufferedImage[] backdodgeFrames = imageLoader.loadPlayerBackDodge();
        BufferedImage[] slideFrames = imageLoader.loadPlayerSlide();
        BufferedImage[] atkno1Frames = imageLoader.loadPlayerAtkNo1();
        BufferedImage[] atkno2Frames = imageLoader.loadPlayerAtk2();
        BufferedImage[] atkno3Frames = imageLoader.loadPlayerAtk3();
        BufferedImage[] airatkno1Frames = imageLoader.loadPlayerAirAtk1();
        BufferedImage[] airatkno2Frames = imageLoader.loadPlayerAirAtk2();
        BufferedImage[] dodgeatkno1Frames = imageLoader.loadPlayerDodgeAtk1();
        BufferedImage[] dodgeatkno2Frames = imageLoader.loadPlayerDodgeAtk2();
        BufferedImage[] atkno12Frames = imageLoader.loadPlayerAtk2x1();
        BufferedImage[] atkno22Frames = imageLoader.loadPlayerAtk2x2();

        aerialdash_fxFrames = imageLoader.loadAerialDashFx();
        aerialdash_fxsmokeFrames = imageLoader.loadAerialDashSmoke();
        backdodgeatk_fxsmokeFrames = imageLoader.loadDodgeAtk1Smoke();
        jumpsmoke_fxFrames = imageLoader.loadJumpSmokeFx();
        hit_vfxFrames1 = imageLoader.loadHitFx01();
        hit_vfxFrames1 = imageLoader.loadHitFx02();
        NecroBlaster_vfx = imageLoader.loadNecroBlaster();

        this.speed = 5;
        idlestate = new IdleState(this, playerIdleFrames);
        walkstate = new WalkState(this, playerWalkFrames);
        idletowalkstate = new IdleToWalkState(this, idletowalkFrames);
        walktoidlestate = new WalkToIdleState(this, idletowalkFrames);
        jumpstate = new JumpState(this, jumpFrames);
        fallstate = new FallState(this, fallFrames);
        rolllandingstate = new RollLandingState(this, rolllandingFrames);
        runstartstate = new RunStartState(this, runstartFrames);
        runturnstate = new RunTurnState(this, runturnFrames);

        atkno1state = new AtkNo1State(this, atkno1Frames);
        atkno2state = new AtkNo2State(this, atkno2Frames);
        atkno12state = new AtkNo12State(this, atkno12Frames);
        atkno22state = new AtkNo22State(this, atkno22Frames);

        atkno3state = new AtkNo3State(this, atkno3Frames);
        airatkno1state = new AirAtkNo1State(this, airatkno1Frames);
        airatkno2state = new AirAtkNo2State(this, airatkno2Frames);
        dodgeatkno1state = new DodgeAtkNo1State(this, dodgeatkno1Frames);
        dodgeatkno2state = new DodgeAtkNo2State(this, dodgeatkno2Frames);

        runstate = new RunState(this, runFrames);
        runstopstate = new RunStopState(this, runstopFrames);
        doublejumpstate = new DoubleJumpState(this, doublejumpFrames);
        airdashstate = new AirDashState(this, airdashFrames);
        backdodgestate = new BackDodgeState(this, backdodgeFrames);
        slidestate = new SlideState(this, slideFrames);
        atkstate = new AtkState(this, atkFrames);
        hitstate = new HitState(this, imageLoader.loadPlayerNormalHit());
        deadstate = new DeadState(this, imageLoader.loadPlayerDead());
        necroblaster = new NecroBlaster(this, imageLoader.loadNecroSwing(), imageLoader.loadNecroBlaster());
        lightblaster = new LightBlast(this, imageLoader.loadNecroSwing(), imageLoader.loadLightBlasterProjectile());
        darkblist = new DarkBlist(this, imageLoader.loadNecroSwing(), imageLoader.loadDarkBlisterProjectile());
        soulrelease = new SoulRelease(this, imageLoader.loadPlayerHealing());
        hitstate.slowness = 2;

        inventory = new Inventory();
        smng = new ActiveSkillManager(this);
        psmng = new PassiveSkillManager(this);
        Skill.ActiveSkill starterSkill = smng.skillDatabase.get(1);
        starterSkill.isUnlocked = true;
        starterSkill.rank = 1;
        smng.equippedSlots[0] = starterSkill;
        SoulReleased = true;
        this.stats.maxsoulEnergy = 100;
        this.stats.soulEnergy = 60;
        this.soul = new Soul(this, gp);

        this.stats.basemaxhp = 100;
        this.stats.basedamage = 25;
        this.stats.hitrange = 50;
        atkstate.yOffset = 62;
        atkstate.xOffset = -62;
        changeState(fallstate);
        showcollisionbox = false;
        showhitbox = false;
        this.stats.basemaxhp = 100;
        this.stats.hp = this.stats.basemaxhp / 5;
        this.width = 100;
        this.height = 120;
        this.stats.basestamina = 100;
        this.stats.stamina = stats.basestamina;
        this.lightspeed = 0.2;
        this.stats.maxenergyshield = 100;
        this.stats.energyshield = 50;
        this.stats.critRate = 0.05;
        if (Boolean.getBoolean("daden.debugLoadout")) {
            inventory.addItem(ItemRegistry.createItem(1, 100));
            inventory.addItem(ItemRegistry.createItem(2, 15));
            inventory.addItem(ItemRegistry.createItem(43, 1));
            inventory.addItem(ItemRegistry.createItem(52, 1));
            inventory.addItem(ItemRegistry.createItem(60, 3)); // 3x Faceted Blood Ruby (Rare, ATK)
            inventory.addItem(ItemRegistry.createItem(66, 2)); // 2x Bastion Prism Sapphire (Epic, DEF)
            inventory.addItem(ItemRegistry.createItem(72, 2)); // 2x Royal Step-Cut Emerald (Epic, Max HP)
            inventory.addItem(ItemRegistry.createItem(77, 2)); // 2x Eight-Point Sunburst Amber (Epic, Crit Rate)
            inventory.addItem(ItemRegistry.createItem(63, 1)); // 1x Heart of the Crimson Abyss (Mythic, ATK)
            inventory.coin += 10000;
        } else {
            inventory.currentWeapon = (items.Equipment) ItemRegistry.createItem(1, 1);
            inventory.currentWeapon.Durability = inventory.currentWeapon.MaxDurability;
        }
        stats.updatePlayerStats(this);
        this.stats.hp = this.stats.basemaxhp;
        this.stats.energyshield = this.stats.maxenergyshield;
        this.stats.stamina = this.stats.basestamina;
    }

    public void ableToMove() {
        int targetX = this.x;
        int effectiveSpeed = Math.max(1, (int) Math.round(speed * this.stats.mobility));
        if (gp.keyHandler.moveleft == true && gp.keyHandler.moveright == false) {
            targetX -= effectiveSpeed;
        }
        if (gp.keyHandler.moveleft == false && gp.keyHandler.moveright == true) {
            targetX += effectiveSpeed;
        }
        this.x = checkHorizontalPrediction(targetX);
    }

    @Override
    public void takeDamage(int dmg, Entity attacker, boolean spark, boolean needvfx) {
        if (dmg <= 0 || !canReceiveDamage()) return;
        super.takeDamage(dmg, attacker, spark, needvfx);
        if (isAlive()) psmng.handleIncomingDamage(attacker, dmg);

        items.Equipment[] equippedItems = {
                inventory.currentWeapon,
                inventory.currentArmor,
                inventory.currentHelmet,
                inventory.currentShield,
                inventory.currentGloves,
                inventory.currentBoots,
                inventory.currentRing,
                inventory.currentArtifact
        };

        boolean needPlayerStatUpdate = false;

        for (items.Equipment eq : equippedItems) {
            if (eq != null && eq.Durability > 0) {
                eq.Durability--;

                if (eq.Durability == 0) {
                    eq.calculateStats();
                    needPlayerStatUpdate = true;
                }
            }
        }

        if (needPlayerStatUpdate) {
            this.stats.updateStats(this);
        }
    }

    @Override
    public boolean wantToRun() {

        if ((gp.keyHandler.moveleft != gp.keyHandler.moveright) && gp.keyHandler.run == true) {
            return true;
        }
        return false;
    }

    @Override
    public boolean wantToAirSlam() {
        return gp.keyHandler.airslam;
    }

    @Override
    public boolean wantToAtk() {
        return gp.keyHandler.atk;
    }

    @Override
    public boolean wantToDash() {
        return gp.keyHandler.dash;
    }

    public boolean wantToRealeaseSoul() {
        return gp.keyHandler.wannaturnsoulon;
    }

    @Override
    public void isFacingLeft() {
        if (gp.keyHandler.moveleft == true && gp.keyHandler.moveright == false)
            facingleft = true;
        else if (gp.keyHandler.moveleft == false && gp.keyHandler.moveright == true)
            facingleft = false;
        return;
    }

    @Override
    public boolean wantToBackDodge() {
        return gp.keyHandler.backdodge;
    }

    public void updateActiveKeystones() {
        activeKeystones.clear();
        if (psmng == null || psmng.nodes == null)
            return;
        for (int i = 0; i < psmng.MAX_NODES; i++) {
            if (psmng.nodes[i] instanceof Skill.KeyStone ks && ks.unlocked && ks.active && ks.activetime > 0) {
                activeKeystones.add(ks);
            }
        }
    }

    @Override
    public void update() {
        super.update();
        if (combatMessageTicks > 0) combatMessageTicks--;
        if (!isAlive()) return;
        updateActiveKeystones();
        hudCurrencyTick++;
        if (hudCurrencyTick >= 6) {
            hudCurrencyTick = 0;
            hudCurrencyFrame = (hudCurrencyFrame + 1) % 6;
        }
        if (gp.smg.currentstate instanceof PlayState ps && ps.timestop) {
            expandage++;
            if (expandage <= expandphase) {
                double t = (double) expandage / expandphase;
                double easeOut = 1.0 - (1.0 - t) * (1.0 - t);
                expandradius = (int) (easeOut * maxexpandradius);
            } else if (expandage <= squeezephase) {
                expandradius = maxexpandradius;
            } else if (expandage <= 75) {
                double t = (double) (expandage - squeezephase) / (75 - squeezephase);
                expandradius = (int) ((1.0 - t * t) * maxexpandradius);
            } else {
                expandradius = 1;
            }
        } else {
            expandage = 0;
            if (expandradius > 1) {
                expandradius -= 80;
            }
        }
        expandradius = Math.max(1, expandradius);

        regencount++;
        if (soul != null) {
            soul.update();
        }
        if (LastAtkTime > 240) {
            if (regencount >= 5) {
                this.stats.energyshield = Math.min(this.stats.maxenergyshield,
                        this.stats.energyshield + Math.max(1, this.stats.maxenergyshield / 100));
                regencount = 0;
            }
        }
        smng.update();
        psmng.update();
    }

    @Override
    public boolean wantToJump() {
        if (gp.keyHandler.jump == true) {
            return true;
        }
        return false;
    }

    @Override
    public boolean wantToMove() {
        if (gp.keyHandler.moveleft != gp.keyHandler.moveright)
            return true;
        return false;
    }

    @Override
    public void draw(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        drawActiveKeystones(g2d);
        drawCurrencyHUD(g2d);
        int screenX = centerX - gp.cameraX;
        int screenY = centerY - gp.cameraY;

        if (gp.smg.currentstate instanceof PlayState ps && ps.timestop && expandage > expandphase) {
            g2d.setColor(FROZEN_SPACE_TINT);
            g2d.fillRect(0, 0, gp.width, gp.height);
        }

        if (expandradius > 1 && zaWarudoSphereCache != null) {
            int diameter = expandradius * 2;
            g2d.drawImage(zaWarudoSphereCache, screenX - expandradius, screenY - expandradius, diameter, diameter,
                    null);

            java.awt.Stroke oldStroke = g2d.getStroke();
            g2d.setStroke(RING_OUTER_STROKE);
            g2d.setColor(RING_GOLD);
            int rippleRadius = (int) (expandradius * 0.85);
            g2d.drawOval(screenX - rippleRadius, screenY - rippleRadius, rippleRadius * 2, rippleRadius * 2);

            g2d.setStroke(RING_INNER_STROKE);
            g2d.setColor(RING_CYAN);
            int innerRipple = (int) (expandradius * 0.65);
            g2d.drawOval(screenX - innerRipple, screenY - innerRipple, innerRipple * 2, innerRipple * 2);
            g2d.setStroke(oldStroke);
        }

        super.draw(g);
        if (soul != null) {
            soul.draw(g);
        }
        if (showcollisionbox)
            drawCollisionBox(g);
        if (showhitbox)
            drawHitBox(g);
    }

    public boolean wantToUseNo1Skill() {
        return gp.keyHandler.Skillno1;
    }

    public boolean wantToUseNo2Skill() {
        return gp.keyHandler.Skillno2;
    }

    public boolean wantToUseNo3Skill() {
        return gp.keyHandler.Skillno3;
    }

    public void drawCombatHUD(Graphics2D g) {
        int x = gp.width - 340, y = 60;
        g.setColor(new Color(8, 12, 24, 220));
        g.fillRoundRect(x, y, 315, 114, 12, 12);
        g.setFont(Fonts.bold(14));
        g.setColor(new Color(145, 225, 245));
        g.drawString("SOUL  " + (int) stats.soulEnergy + " / " + (int) stats.maxsoulEnergy
                + (SoulReleased ? "   ACTIVE" : "   STOWED"), x + 16, y + 25);
        g.setColor(new Color(40, 52, 70));
        g.fillRect(x + 16, y + 35, 280, 5);
        g.setColor(new Color(115, 215, 240));
        g.fillRect(x + 16, y + 35, (int) (280 * soul.getEnergyRatio()), 5);
        g.setFont(Fonts.body(14));
        Skill.ActiveSkill skill = smng.equippedSlots[0];
        g.setColor(Color.WHITE);
        String status = skill == null ? "No skill equipped" : skill.cooldownTimer > 0
                ? String.format(java.util.Locale.ROOT, "%.1fs", skill.cooldownTimer / 60.0) : "Ready";
        g.drawString("[U] " + (skill == null ? "Empty slot" : skill.name) + "   " + status, x + 16, y + 63);
        g.setColor(new Color(185, 198, 215));
        g.drawString("Sword hits restore Soul.  [R] Stow / release", x + 16, y + 89);
        if (combatMessageTicks > 0) {
            g.setFont(Fonts.bold(16));
            int width = g.getFontMetrics().stringWidth(combatMessage) + 32;
            int left = (gp.width - width) / 2;
            g.setColor(new Color(8, 12, 24, 230));
            g.fillRoundRect(left, gp.height - 128, width, 34, 8, 8);
            g.setColor(new Color(245, 207, 137));
            g.drawString(combatMessage, left + 16, gp.height - 105);
        }
    }

    public void drawCurrencyHUD(Graphics2D g2d) {
        if (inventory == null || gp == null)
            return;

        Composite oldComp = g2d.getComposite();
        Font oldFont = g2d.getFont();
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        g2d.setFont(HUD_CURRENCY_FONT);

        String coinStr = String.valueOf(inventory.coin);
        String gemStr  = String.valueOf(inventory.gem);

        FontMetrics fm = g2d.getFontMetrics();
        int iconSz = 24;
        int textGap = 8;
        int itemGap = 24;

        int gemW  = iconSz + textGap + fm.stringWidth(gemStr);
        int coinW = iconSz + textGap + fm.stringWidth(coinStr);

        int gemX  = gp.width - 22 - gemW;
        int coinX = gemX - itemGap - coinW;
        int iconY = 16;
        int textY = iconY + (iconSz + fm.getAscent() - fm.getDescent()) / 2;

        BufferedImage coinImg = (hudCoinIdleFrames != null) ? hudCoinIdleFrames[hudCurrencyFrame] : null;
        BufferedImage gemImg  = (hudGemIdleFrames != null)  ? hudGemIdleFrames[hudCurrencyFrame]  : null;

        if (coinImg != null) {
            g2d.drawImage(coinImg, coinX, iconY, iconSz, iconSz, null);
        }
        drawHudOutlinedText(g2d, coinStr, coinX + iconSz + textGap, textY, HUD_COIN_COLOR);

        if (gemImg != null) {
            g2d.drawImage(gemImg, gemX, iconY, iconSz, iconSz, null);
        }
        drawHudOutlinedText(g2d, gemStr, gemX + iconSz + textGap, textY, HUD_GEM_COLOR);

        g2d.setComposite(oldComp);
        g2d.setFont(oldFont);
    }

    private void drawHudOutlinedText(Graphics2D g2d, String text, int x, int y, Color color) {
        g2d.setColor(Color.BLACK);
        g2d.drawString(text, x - 1, y);
        g2d.drawString(text, x + 1, y);
        g2d.drawString(text, x, y - 1);
        g2d.drawString(text, x, y + 1);
        g2d.drawString(text, x + 2, y + 2);
        g2d.setColor(color);
        g2d.drawString(text, x, y);
    }

    public void drawActiveKeystones(Graphics2D g2d) {
        if (activeKeystones.isEmpty())
            return;

        int startX = 78;
        int startY = 114;
        int frameSize = 48;
        int iconSize = 24;
        int gap = 8;

        Composite oldComp = g2d.getComposite();
        java.awt.Font oldFont = g2d.getFont();

        for (int i = 0; i < activeKeystones.size(); i++) {
            Skill.KeyStone ks = activeKeystones.get(i);
            int x = startX + i * (frameSize + gap);
            int y = startY;

            boolean expiring = ks.activetime <= 60;
            float blinkAlpha = expiring
                    ? (0.45f + 0.55f * (float) Math.abs(Math.sin(System.currentTimeMillis() * 0.012)))
                    : 1.0f;
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, blinkAlpha));

            if (keystoneFrameImg != null) {
                g2d.drawImage(keystoneFrameImg, x, y, frameSize, frameSize, null);
            }

            int iconX = x + (frameSize - iconSize) / 2;
            int iconY = y + (frameSize - iconSize) / 2;
            if (ks.icon != null) {
                g2d.drawImage(ks.icon, iconX, iconY, iconSize, iconSize, null);
            } else {
                g2d.setColor(ks.themeColor);
                g2d.fillOval(iconX + 4, iconY + 4, iconSize - 8, iconSize - 8);
            }

            String secText = String.format("%.1fs", ks.activetime / 60.0);
            g2d.setFont(KEYSTONE_TIMER_FONT);
            int tw = g2d.getFontMetrics().stringWidth(secText);
            int tx = x + (frameSize - tw) / 2;
            int ty = y + frameSize + 12;

            g2d.setColor(Color.BLACK);
            g2d.drawString(secText, tx + 1, ty + 1);
            g2d.setColor(expiring ? new Color(255, 110, 95) : Color.WHITE);
            g2d.drawString(secText, tx, ty);
        }

        g2d.setComposite(oldComp);
        g2d.setFont(oldFont);
    }

}