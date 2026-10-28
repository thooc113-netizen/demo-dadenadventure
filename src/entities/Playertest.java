package entities;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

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
    public State pastatk;
    public Inventory inventory;
    int regencount;
    public Soul soul;
    public boolean SoulReleased;
    public double Soulaccumulate;

    public Playertest(gamepanel gp, int x, int y, int w, int h) {
        super(gp, x, y, w, h);
        GetImageClass imageLoader = new GetImageClass();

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
        soulrelease = new SoulRelease(this , imageLoader.loadPlayerHealing() );
        hitstate.slowness = 2;

        inventory = new Inventory();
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
        this.stats.hp = this.stats.basemaxhp / 3;
        this.width = 100;
        this.height = 120;
        this.stats.basestamina = 100;
        this.stats.stamina = stats.basestamina;
        this.lightspeed = 0.2;
        this.stats.maxenergyshield = 100;
        this.stats.energyshield = 50;
        this.stats.critRate = 0.05;
        inventory.addItem(ItemRegistry.createItem(1, 100));
        inventory.addItem(ItemRegistry.createItem(2, 15));
        stats.updatePlayerStats(this);
        this.stats.haste = 2;
    }

    public void ableToMove() {
        int targetX = this.x;
        if (gp.keyHandler.moveleft == true && gp.keyHandler.moveright == false) {
            targetX -= speed;
        }
        if (gp.keyHandler.moveleft == false && gp.keyHandler.moveright == true) {
            targetX += speed;
        }
        this.x = checkHorizontalPrediction(targetX);
    }

    @Override
    public void takeDamage(int dmg, Entity attacker) {
        super.takeDamage(dmg, attacker);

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
    public boolean wantToRealeaseSoul(){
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

    @Override
    public void update() {
        super.update();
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

}
