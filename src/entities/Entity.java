package entities;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import main.*;
import states.*;

public abstract class Entity {
    public int x;
    public int y;
    public int width;
    public int height;
    public int gravitational_force = 1;
    public int speed;
    public final int walkspeed = 3;
    public final int runspeed = 10;
    public gamepanel gp;
    public int verticalvelocity = 0;
    public int jumpforce = 25;
    public int scale = 2;

    public State currentstate;
    public IdleState idlestate;
    public WalkState walkstate;
    public JumpState jumpstate;
    public IdleToWalkState idletowalkstate;
    public WalkToIdleState walktoidlestate;
    public FallState fallstate;
    public RollLandingState rolllandingstate;
    public RunStartState runstartstate;
    public RunState runstate;
    public RunStopState runstopstate;
    public DoubleJumpState doublejumpstate;
    public RunTurnState runturnstate;
    public AtkState atkstate;
    public AirDashState airdashstate;
    public BackDodgeState backdodgestate;
    public SlideState slidestate;
    public AtkNo1State atkno1state;
    public AtkNo2State atkno2state;
    public AtkNo12State atkno12state;
    public AtkNo22State atkno22state;
    public AtkNo3State atkno3state;
    public AirAtkNo1State airatkno1state;
    public AirAtkNo2State airatkno2state;
    public DodgeAtkNo2State dodgeatkno2state;
    public DodgeAtkNo1State dodgeatkno1state;
    

    public boolean facingleft;
    public boolean abletojump = true;
    public boolean abletodash = true;
    public boolean abletotransition = true;
    public boolean abletorun = true;
    public boolean abletodoublejump = true;
    public boolean abletoairdash = true;
// vfx add 
    public BufferedImage[] aerialdash_fxFrames;
    public BufferedImage[] aerialdash_fxsmokeFrames;
    public BufferedImage[] backdodgeatk_fxsmokeFrames;
    public BufferedImage[] jumpsmoke_fxFrames;


    public Entity(gamepanel gp, int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.gp = gp;
    }

    public void update() {
        isFacingLeft();
        if (currentstate != null) {
            currentstate.update();
        }
    }

    public void changeState(State newState) {
        if (currentstate == newState)
            return;
        if (currentstate != null)
            currentstate.exit();
        currentstate = newState;
        if (currentstate != null)
            currentstate.enter();
    }

    public boolean wantToMove() {
        return false;
    };

    public boolean wantToRun() {
        return false;
    }

    public boolean wantToJump() {
        return false;
    }

    public boolean wantToAtk() {
        return false;
    }
    public boolean wantToAirSlam(){
        return false;
    }
    public boolean wantToBackDodge(){
        return false;
    }
    public void draw(Graphics g) {
        if (currentstate == null)
            return;

        BufferedImage frameToDraw = currentstate.getCurrentFrame();
        if (frameToDraw == null)
            return;

        int drawWidth = frameToDraw.getWidth() * scale;
        int drawHeight = frameToDraw.getHeight() * scale;

        int drawY = (this.y + this.height) - drawHeight + (currentstate.yOffset * scale);

        int drawX = this.x + (currentstate.xOffset * scale);

        if (facingleft) {
            g.drawImage(frameToDraw, drawX, drawY, drawWidth, drawHeight, null);
        } else {

            g.drawImage(frameToDraw, drawX + drawWidth, drawY, -drawWidth, drawHeight, null);
        }
    }

    public boolean isGrounded() {
        if (y > 720 - height)
            return true;
        return false;
    }

    public int closestGrounded() {
        return 720 - height;
    }

    public void isFacingLeft() {
        return;
    }

    public abstract void ableToMove();

    public boolean wantToDash() {
        return false;
    }
}