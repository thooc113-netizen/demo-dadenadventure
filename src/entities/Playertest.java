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
import Skill.ActiveSkill;
import Skill.ActiveSkillManager;
import Skill.PassiveSkillManager;
import font.Fonts;
import items.Inventory;
import items.ItemRegistry;
import pet.PetManager;
import main.gamepanel;
import main.*;
import states.*;
import tiles.TileManager;

public class Playertest extends Entity {
    int collisionboxX;
    int collisionboxY;
    int collisionboxWidth;
    int collisionboxHeight;
    public State pastatk;
    public EtherealWhipState etherealwhip;
    public EnumaElishState enumaElish;
    public State thundercast;
    public State icecast;
    public State firecast;
    public State vinecast;
    public HealingState healingstate;
    private boolean prevQuickSlot1 = false;
    private boolean prevQuickSlot2 = false;
    private boolean prevQuickSlot3 = false;
    private static final String[] QUICK_CONSUMABLE_KEYS = { "Z", "X", "C" };
    private static final Font QUICK_KEY_FONT = Fonts.get(Fonts.font1, Font.BOLD, 12f);
    private static final Font QUICK_COUNT_FONT = Fonts.get(Fonts.font4, Font.BOLD, 14f);
    private static final Font STATUS_HUD_FONT = Fonts.get(Fonts.font1, Font.BOLD, 11f);
    private static BufferedImage quickPotionDockImg;
    private static boolean quickPotionDockTried = false;

    private static BufferedImage getQuickPotionDockImg() {
        if (!quickPotionDockTried) {
            quickPotionDockTried = true;
            try (java.io.InputStream is = Playertest.class.getResourceAsStream("/ui/quick_potion_dock.png")) {
                if (is != null)
                    quickPotionDockImg = javax.imageio.ImageIO.read(is);
            } catch (Exception ignored) {
            }
        }
        return quickPotionDockImg;
    }

    public Inventory inventory;
    int regencount;
    public Soul soul;
    public boolean SoulReleased;
    public boolean teleported = false;
    public NPC.Portal portal;
    public double Soulaccumulate;
    public ActiveSkillManager smng;
    public PassiveSkillManager psmng;
    public PetManager petmng;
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
    public java.util.ArrayList<Skill.KeyStone> hudKeystones = new java.util.ArrayList<>();
    private static BufferedImage keystoneFrameImg;
    private static final java.awt.Font KEYSTONE_TIMER_FONT = Fonts.get(Fonts.font4, Font.BOLD, 15f);
    private static final java.awt.Font SKILL_KEY_FONT = Fonts.get(Fonts.font1, Font.BOLD, 11f);
    private static final String[] SKILL_SLOT_KEYS = { "1", "2", "3", "4", "5", "6", "R", "E" };

    private static BufferedImage[] hudCoinIdleFrames;
    private static BufferedImage[] hudGemIdleFrames;
    private static final Font HUD_CURRENCY_FONT = Fonts.get(Fonts.font2, Font.BOLD, 19f);
    private static final Color HUD_COIN_COLOR = new Color(255, 225, 95);
    private static final Color HUD_GEM_COLOR = new Color(115, 215, 255);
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
        hit_vfxFrames1 = imageLoader.loadHitVFX1();
        hit_vfxFrames2 = imageLoader.loadHitVFX2();
        hit_vfxFrames3 = imageLoader.loadHitVFX3();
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
        hitstate = new HitState(this, imageLoader.loadPlayerIdle());
        deadstate = new DeadState(this, imageLoader.loadPlayerDead());
        necroblaster = new NecroBlaster(this, imageLoader.loadNecroSwing(), imageLoader.loadNecroBlaster());
        lightblaster = new LightBlast(this, imageLoader.loadNecroSwing(), imageLoader.loadLightBlasterProjectile());
        darkblist = new DarkBlist(this, imageLoader.loadNecroSwing(), imageLoader.loadDarkBlisterProjectile());
        thundercast = new ThunderCastState(this, imageLoader.loadNecroSwing());
        icecast = new IceCastState(this, imageLoader.loadNecroSwing());
        firecast = new FireCastState(this, imageLoader.loadNecroSwing());
        vinecast = new VineCastState(this, imageLoader.loadNecroSwing());
        etherealwhip = new EtherealWhipState(this, imageLoader.loadNecroSwing());
        enumaElish = new EnumaElishState(this, imageLoader.loadNecroSwing());
        soulrelease = new SoulRelease(this, imageLoader.loadPlayerHealing());
        healingstate = new HealingState(this, imageLoader.loadPlayerHealing());
        teleportinstate = new TeleportInState(this, imageLoader.loadPlayerTeleportIn());
        teleportoutstate = new TeleportOutState(this, imageLoader.loadPlayerTeleportOut());
        hitstate.slowness = 1;
        this.scale = 1.0;

        inventory = new Inventory();
        smng = new ActiveSkillManager(this);
        psmng = new PassiveSkillManager(this);
        petmng = new PetManager(this, gp);
        this.soul = new Soul(this, gp);

        this.stats.hitrange = 50;
        atkstate.yOffset = 0;
        atkstate.xOffset = 0;
        changeState(fallstate);
        showcollisionbox = false;
        showhitbox = false;

        this.width = 48;
        this.height = 104;
        this.lightspeed = 0.2;
        this.stats.critRate = 0.05;
        for (int i = 0; i < 5; i++) {
            inventory.addItem(ItemRegistry.createItem(232, 1)); // 5x Solar Shard
        }
        for (int i = 0; i < 3; i++) {
            inventory.addItem(ItemRegistry.createItem(55, 1)); // 3x Magic Dust
        }

        // Newbie starter: 3x Minor Health Vial in quick slot Z (0 coin, 0 gem, no
        // unlocked skills)
        items.Item starterPot = ItemRegistry.createItem(201, 1);
        if (starterPot instanceof items.Consumable starterCons) {
            starterCons.count = 3;
            inventory.quickConsumables[0] = starterCons;
        }

        stats.updatePlayerStats(this);

        this.stats.hp = this.stats.basemaxhp;
        this.stats.energyshield = this.stats.maxenergyshield;
        this.stats.stamina = this.stats.basestamina;
        this.stats.soulEnergy = this.stats.maxsoulEnergy;
    }

    public double vx = 0;
    private double moveRemainder = 0;

    public void applyHorizontalVelocity(double targetVx, double accel) {
        if (gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps
                && ps.dialogueManager != null && ps.dialogueManager.isActive()) {
            vx = 0;
            moveRemainder = 0;
            return;
        }
        if (vx < targetVx)
            vx = Math.min(targetVx, vx + accel);
        else if (vx > targetVx)
            vx = Math.max(targetVx, vx - accel);
        double total = vx + moveRemainder;
        int step = (int) Math.round(total);
        moveRemainder = total - step;
        if (step != 0) {
            this.x = checkHorizontalPrediction(this.x + step);
        }
    }

    public void updateCollision() {
        int targetW = (currentstate != null) ? currentstate.collisionWidth : 48;
        int targetH = (currentstate != null) ? currentstate.collisionHeight : 104;

        if (gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps && ps.tmg != null) {
            TileManager tm = ps.tmg;
            if (targetH > this.height && !hasCeilingClearance(tm, targetH)) {
                targetH = this.height;
            }
            if (targetW != this.width) {
                int[] resolved = resolveHorizontalResize(tm, targetW, targetH);
                this.x = resolved[0];
                targetW = resolved[1];
            }
        }

        this.width = targetW;
        this.height = targetH;
        syncCollisionBox();
        centerX = (this.collisionbox.x * 2 + collisionbox.width) / 2;
        centerY = (this.collisionbox.y * 2 + collisionbox.height) / 2;
    }

    private boolean hasCeilingClearance(TileManager tm, int targetH) {
        int ts = tm.tilesize;
        int newTopRow = Math.max(0, (this.y - targetH + 4) / ts);
        int lCol = Math.max(0, Math.min(tm.maxWorldCol - 1, (this.x + 2) / ts));
        int rCol = Math.max(0, Math.min(tm.maxWorldCol - 1, (this.x + this.width - 2) / ts));
        return !tm.tile[tm.mapLayers[2][newTopRow][lCol]].collision
                && !tm.tile[tm.mapLayers[2][newTopRow][rCol]].collision;
    }

    private int[] resolveHorizontalResize(TileManager tm, int targetW, int targetH) {
        int ts = tm.tilesize;
        int newX = this.x - (targetW - this.width) / 2;
        int topRow = Math.max(0, Math.min(tm.maxWorldRow - 1, (this.y - targetH + 4) / ts));
        int midRow = Math.max(0, Math.min(tm.maxWorldRow - 1, (this.y - targetH / 2) / ts));
        int botRow = Math.max(0, Math.min(tm.maxWorldRow - 1, (this.y - 4) / ts));

        int leftCol = newX / ts;
        int rightCol = (newX + targetW - 1) / ts;
        boolean hitLeft = leftCol >= 0 && leftCol < tm.maxWorldCol
                && (tm.tile[tm.mapLayers[2][topRow][leftCol]].collision
                        || tm.tile[tm.mapLayers[2][midRow][leftCol]].collision
                        || tm.tile[tm.mapLayers[2][botRow][leftCol]].collision);
        boolean hitRight = rightCol >= 0 && rightCol < tm.maxWorldCol
                && (tm.tile[tm.mapLayers[2][topRow][rightCol]].collision
                        || tm.tile[tm.mapLayers[2][midRow][rightCol]].collision
                        || tm.tile[tm.mapLayers[2][botRow][rightCol]].collision);

        if (hitLeft && !hitRight) {
            newX = (leftCol + 1) * ts;
        } else if (hitRight && !hitLeft) {
            newX = rightCol * ts - targetW;
        } else if (hitLeft && hitRight) {
            return new int[] { this.x, this.width };
        }
        return new int[] { newX, targetW };
    }

    public void ableToMove() {
        if (gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps
                && ps.dialogueManager != null && ps.dialogueManager.isActive()) {
            vx = 0;
            moveRemainder = 0;
            return;
        }
        if (!ableToMove) {
            applyHorizontalVelocity(0, 1.2);
            return;
        }
        double dir = 0;
        if (gp.keyHandler.moveleft && !gp.keyHandler.moveright)
            dir = -1;
        else if (!gp.keyHandler.moveleft && gp.keyHandler.moveright)
            dir = 1;

        double maxSpd = speed * this.stats.mobility;
        double targetVx = dir * maxSpd;

        boolean grounded = isGrounded();
        double accel = grounded ? (dir == 0 ? 1.35 : 1.15) : (dir == 0 ? 0.25 : 0.65);
        applyHorizontalVelocity(targetVx, accel);
    }

    @Override
    public void takeDamage(int dmg, Entity attacker, boolean spark, boolean needvfx) {
        super.takeDamage(dmg, attacker, spark, needvfx);
        psmng.handleIncomingDamage(attacker, dmg);
        if (dmg > 0 && this.stats != null && this.stats.hp > 0 && attacker instanceof Enemy en) {
            en.applyOnHitStatusToPlayer(this);
        }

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
        return gp.mouseHandler != null && gp.mouseHandler.mouseClicked;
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
        if (!ableToMove)
            return;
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
        hudKeystones.clear();
        if (psmng == null || psmng.nodes == null)
            return;
        for (int i = 0; i < psmng.MAX_NODES; i++) {
            if (psmng.nodes[i] instanceof Skill.KeyStone ks && ks.unlocked) {
                if ((ks.active && ks.activetime > 0) || ks.cooldowntime > 0) {
                    hudKeystones.add(ks);
                }
            }
        }
    }

    @Override
    public void update() {

        updateCollision();
        super.update();
        updateActiveKeystones();
        handleQuickConsumableHotkeys();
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
        if (petmng != null && gp.smg.currentstate instanceof PlayState ps && !ps.timestop) {
            petmng.update();
            smng.update();
            psmng.update();
        }
        updateCollision();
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
        drawRightStatusHUD(g2d);
        drawCurrencyHUD(g2d);
        drawBottomQuickConsumablesHUD(g2d);
        drawBottomStatusEffectsHUD(g2d);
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
        if (petmng != null) {
            petmng.draw(g);
        }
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

    public void drawCurrencyHUD(Graphics2D g2d) {
        if (inventory == null || gp == null)
            return;

        Composite oldComp = g2d.getComposite();
        Font oldFont = g2d.getFont();
        g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
        g2d.setFont(HUD_CURRENCY_FONT);

        String coinStr = String.valueOf(inventory.coin);
        String gemStr = String.valueOf(inventory.gem);

        FontMetrics fm = g2d.getFontMetrics();
        int iconSz = 24;
        int textGap = 8;
        int itemGap = 24;

        int gemW = iconSz + textGap + fm.stringWidth(gemStr);
        int coinW = iconSz + textGap + fm.stringWidth(coinStr);

        int gemX = gp.width - 22 - gemW;
        int coinX = gemX - itemGap - coinW;
        int iconY = 16;
        int textY = iconY + (iconSz + fm.getAscent() - fm.getDescent()) / 2;

        BufferedImage coinImg = (hudCoinIdleFrames != null) ? hudCoinIdleFrames[hudCurrencyFrame] : null;
        BufferedImage gemImg = (hudGemIdleFrames != null) ? hudGemIdleFrames[hudCurrencyFrame] : null;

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

    public void drawRightStatusHUD(Graphics2D g2d) {
        int startX = 274;
        int frameSize = 48;
        int iconSize = 24;
        int gap = 8;

        Composite oldComp = g2d.getComposite();
        Font oldFont = g2d.getFont();

        if (smng != null && smng.equippedSlots != null) {
            int skillY = 30;
            for (int i = 0; i < smng.equippedSlots.length; i++) {
                ActiveSkill sk = smng.equippedSlots[i];
                int x = startX + i * (frameSize + gap);
                int y = skillY;

                boolean onCd = (sk != null && sk.cooldownTimer > 0);
                float alpha = (sk == null) ? 0.35f : (onCd ? 0.45f : 1.0f);
                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

                if (keystoneFrameImg != null) {
                    g2d.drawImage(keystoneFrameImg, x, y, frameSize, frameSize, null);
                }

                int iconX = x + (frameSize - iconSize) / 2;
                int iconY = y + (frameSize - iconSize) / 2;
                if (sk != null) {
                    if (sk.icon != null) {
                        g2d.drawImage(sk.icon, iconX, iconY, iconSize, iconSize, null);
                    } else {
                        g2d.setColor(sk.themeColor);
                        g2d.fillOval(iconX + 4, iconY + 4, iconSize - 8, iconSize - 8);
                    }
                }

                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                if (i < SKILL_SLOT_KEYS.length) {
                    g2d.setFont(SKILL_KEY_FONT);
                    drawHudOutlinedText(g2d, SKILL_SLOT_KEYS[i], x + 4, y + 12,
                            sk != null ? Color.WHITE : new Color(145, 150, 165));
                }

                if (onCd) {
                    String cdText = String.format("%.1fs", sk.cooldownTimer / 60.0);
                    g2d.setFont(KEYSTONE_TIMER_FONT);
                    int tw = g2d.getFontMetrics().stringWidth(cdText);
                    int tx = x + (frameSize - tw) / 2;
                    int ty = y + frameSize + 10;

                    g2d.setColor(Color.BLACK);
                    g2d.drawString(cdText, tx + 1, ty + 1);
                    g2d.setColor(new Color(185, 210, 245));
                    g2d.drawString(cdText, tx, ty);
                }
            }
        }

        if (!hudKeystones.isEmpty()) {
            int ksY = 94;
            for (int i = 0; i < hudKeystones.size(); i++) {
                Skill.KeyStone ks = hudKeystones.get(i);
                int x = startX + i * (frameSize + gap);
                int y = ksY;

                boolean isActive = (ks.active && ks.activetime > 0);
                float alpha;
                if (isActive) {
                    boolean expiring = ks.activetime <= 60;
                    alpha = expiring
                            ? (0.45f + 0.55f * (float) Math.abs(Math.sin(System.currentTimeMillis() * 0.012)))
                            : 1.0f;
                } else {
                    alpha = 0.45f;
                }

                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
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

                g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1.0f));
                int ticksLeft = isActive ? ks.activetime : ks.cooldowntime;
                String secText = String.format("%.1fs", ticksLeft / 60.0);
                g2d.setFont(KEYSTONE_TIMER_FONT);
                int tw = g2d.getFontMetrics().stringWidth(secText);
                int tx = x + (frameSize - tw) / 2;
                int ty = y + frameSize + 10;

                Color textColor = isActive
                        ? (ks.activetime <= 60 ? new Color(255, 110, 95) : Color.WHITE)
                        : new Color(185, 210, 245);
                g2d.setColor(Color.BLACK);
                g2d.drawString(secText, tx + 1, ty + 1);
                g2d.setColor(textColor);
                g2d.drawString(secText, tx, ty);
            }
        }

        g2d.setComposite(oldComp);
        g2d.setFont(oldFont);
    }

    private void handleQuickConsumableHotkeys() {
        if (gp == null || gp.keyHandler == null)
            return;
        boolean q1 = gp.keyHandler.quickSlot1;
        boolean q2 = gp.keyHandler.quickSlot2;
        boolean q3 = gp.keyHandler.quickSlot3;

        if (q1 && !prevQuickSlot1)
            tryTriggerQuickConsumable(0);
        else if (q2 && !prevQuickSlot2)
            tryTriggerQuickConsumable(1);
        else if (q3 && !prevQuickSlot3)
            tryTriggerQuickConsumable(2);

        prevQuickSlot1 = q1;
        prevQuickSlot2 = q2;
        prevQuickSlot3 = q3;
    }

    private void tryTriggerQuickConsumable(int slotIdx) {
        if (inventory == null || inventory.quickConsumables == null || healingstate == null)
            return;
        if (slotIdx < 0 || slotIdx >= inventory.quickConsumables.length)
            return;
        if (currentstate == healingstate || currentstate == deadstate || currentstate == soulrelease
                || currentstate == teleportinstate || currentstate == teleportoutstate) {
            return;
        }
        items.Consumable item = inventory.quickConsumables[slotIdx];
        if (item == null || item.count <= 0) {
            return;
        }
        healingstate.startWithSlot(slotIdx);
        changeState(healingstate);
    }

    private Color getHudRarityBorder(items.Item item) {
        if (item == null || item.rarestatus == null || item.rarestatus.rare == null) {
            return new Color(115, 195, 235);
        }
        return switch (item.rarestatus.rare) {
            case COMMON -> new Color(195, 200, 210);
            case UNCOMMON -> new Color(85, 225, 115);
            case RARE -> new Color(80, 170, 255);
            case EPIC -> new Color(195, 105, 255);
            case LEGENDARY -> new Color(255, 185, 55);
            case MYTHIC -> new Color(255, 75, 105);
        };
    }

    public void drawBottomQuickConsumablesHUD(Graphics2D g2d) {
        if (inventory == null || inventory.quickConsumables == null || gp == null)
            return;

        Composite oldComp = g2d.getComposite();
        Font oldFont = g2d.getFont();
        java.awt.Stroke oldStroke = g2d.getStroke();

        int dockX = 20;
        int dockY = gp.height - 84;
        int dockW = 204;
        int dockH = 72;

        BufferedImage dockImg = getQuickPotionDockImg();
        if (dockImg != null) {
            g2d.drawImage(dockImg, dockX, dockY, dockW, dockH, null);
        } else {
            g2d.setColor(new Color(14, 18, 28, 225));
            g2d.fillRoundRect(dockX, dockY, dockW, dockH, 10, 10);
            g2d.setStroke(new java.awt.BasicStroke(2f));
            g2d.setColor(new Color(176, 138, 78));
            g2d.drawRoundRect(dockX, dockY, dockW, dockH, 10, 10);
        }

        int slotSize = 56;
        int startX = dockX + 10;
        int startY = dockY + 8;

        for (int i = 0; i < inventory.quickConsumables.length; i++) {
            int x = startX + i * 64;
            int y = startY;
            items.Consumable c = inventory.quickConsumables[i];

            if (c != null) {
                g2d.setStroke(new java.awt.BasicStroke(1.5f));
                g2d.setColor(getHudRarityBorder(c));
                g2d.drawRoundRect(x + 2, y + 2, slotSize - 4, slotSize - 4, 6, 6);

                if (c.image != null) {
                    int pad = 7;
                    g2d.drawImage(c.image, x + pad, y + pad, slotSize - pad * 2, slotSize - pad * 2, null);
                }
            }

            g2d.setColor(new Color(10, 13, 22, 220));
            g2d.fillRoundRect(x + 3, y + 3, 17, 15, 4, 4);
            g2d.setStroke(new java.awt.BasicStroke(1f));
            g2d.setColor(c != null ? new Color(232, 198, 122) : new Color(95, 110, 135));
            g2d.drawRoundRect(x + 3, y + 3, 17, 15, 4, 4);

            g2d.setFont(QUICK_KEY_FONT);
            drawHudOutlinedText(g2d, QUICK_CONSUMABLE_KEYS[i], x + 7, y + 14,
                    c != null ? new Color(255, 232, 155) : new Color(145, 155, 175));

            if (c != null) {
                String qty = "x" + c.count;
                g2d.setFont(QUICK_COUNT_FONT);
                int qw = g2d.getFontMetrics().stringWidth(qty);
                drawHudOutlinedText(g2d, qty, x + slotSize - qw - 4, y + slotSize - 4, new Color(255, 242, 175));
            }
        }

        g2d.setStroke(oldStroke);
        g2d.setComposite(oldComp);
        g2d.setFont(oldFont);
    }

    public void drawBottomStatusEffectsHUD(Graphics2D g2d) {
        if (statusmng == null || statusmng.allStatuses == null || gp == null)
            return;

        java.util.ArrayList<StatusEffect.StatusEffect> activeBuffs = new java.util.ArrayList<>();
        java.util.ArrayList<StatusEffect.StatusEffect> activeDebuffs = new java.util.ArrayList<>();
        for (StatusEffect.StatusEffect se : statusmng.allStatuses) {
            if (se != null && se.active && se.accumulateactivetime > 0) {
                if (se.isDebuff)
                    activeDebuffs.add(se);
                else
                    activeBuffs.add(se);
            }
        }
        if (activeBuffs.isEmpty() && activeDebuffs.isEmpty())
            return;

        Composite oldComp = g2d.getComposite();
        Font oldFont = g2d.getFont();

        int areaStartX = 240;
        int maxX = gp.width - 24;
        int buffRowY = gp.height - 86;
        int debuffRowY = gp.height - 44;

        drawStatusEffectRow(g2d, activeBuffs, areaStartX, buffRowY, maxX, false);
        drawStatusEffectRow(g2d, activeDebuffs, areaStartX, debuffRowY, maxX, true);

        g2d.setComposite(oldComp);
        g2d.setFont(oldFont);
    }

    private void drawStatusEffectRow(Graphics2D g2d, java.util.List<StatusEffect.StatusEffect> list,
            int startX, int y, int maxX, boolean isDebuffRow) {
        if (list == null || list.isEmpty())
            return;

        int iconSz = 26;
        int gap = 12;
        int curX = startX;

        g2d.setFont(STATUS_HUD_FONT);
        FontMetrics fm = g2d.getFontMetrics();
        Color timerColor = isDebuffRow ? new Color(255, 130, 135) : new Color(135, 255, 175);

        for (StatusEffect.StatusEffect se : list) {
            if (curX + iconSz > maxX)
                break;

            boolean expiring = se.accumulateactivetime <= 120;
            float alpha = expiring
                    ? (0.45f + 0.55f * (float) Math.abs(Math.sin(System.currentTimeMillis() * 0.012)))
                    : 1.0f;

            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            BufferedImage frameIcon = null;
            if (se.frames != null && se.frames.length > 0) {
                int fi = Math.abs(se.framecount) % se.frames.length;
                frameIcon = se.frames[fi];
            }
            if (frameIcon != null) {
                g2d.drawImage(frameIcon, curX, y, iconSz, iconSz, null);
            } else {
                g2d.setColor(timerColor);
                g2d.fillOval(curX + 4, y + 4, iconSz - 8, iconSz - 8);
            }

            String secText = String.format("%.0fs", Math.ceil(se.accumulateactivetime / 60.0));
            int tw = fm.stringWidth(secText);
            int tx = curX + (iconSz - tw) / 2;
            int ty = y + iconSz + 10;
            drawHudOutlinedText(g2d, secText, tx, ty, timerColor);

            curX += iconSz + gap;
        }
    }
}
