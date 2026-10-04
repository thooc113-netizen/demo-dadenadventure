package entities;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import main.gamepanel;
import main.*;
import states.*;

public class Playertest extends Entity {
    int collisionboxX;
    int collisionboxY;
    int collisionboxWidth;
    int collisionboxHeight;
    public State pastatk;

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
        this.basemaxhp = 100;
        this.basedamage = 25;
        this.hitrange = 50;
        atkstate.yOffset = 62;
        atkstate.xOffset = -62;
        changeState(fallstate);
        showcollisionbox = true;
        collisionboxX = this.x;
        collisionboxY = this.y - 120;
        collisionboxWidth = 100;
        collisionboxHeight = 120;
        collisionbox = new Rectangle(collisionboxX, collisionboxY, collisionboxWidth, collisionboxHeight); // adjust
                                                                                                           // later
    }

    public void ableToMove() {
        if (gp.keyHandler.moveleft == true && gp.keyHandler.moveright == false && this.ableToMoveLeft())
            this.x -= speed;
        if (gp.keyHandler.moveleft == false && gp.keyHandler.moveright == true && this.ableToMoveRight())
            this.x += speed;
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
        if (currentstate == walkstate && facingleft == true) {
            collisionbox.x = this.x - 10;
            collisionbox.width = 100;
            collisionbox.height = 120;
        } else if (currentstate == walkstate && facingleft == false) {
            collisionbox.x = this.x;
            collisionbox.width = 100;
            collisionbox.height = 120;
        } else {
            collisionbox.x = this.x;
            collisionbox.y = this.y - 120;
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
        if(showcollisionbox)drawCollisionBox(g);
        if(showhitbox)drawHitBox(g);
    }
}
