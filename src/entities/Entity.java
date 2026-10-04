package entities;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashSet;

import GameStates.PlayState;
import main.*;
import states.*;
import tiles.TileManager;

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
    public int hitrange;
    public int basedamage;
    public int basemaxhp;
    public int hp;
    public int invinciblecounter;
    public int flashcounter;
    public int knockbackVelocity ;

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
    public HitState hitstate;
    public DeadState deadstate;

    public boolean facingleft;
    public boolean abletojump = true;
    public boolean abletodash = true;
    public boolean abletotransition = true;
    public boolean abletorun = true;
    public boolean abletodoublejump = true;
    public boolean abletoairdash = true;
    public boolean isinvincible = false;
    public boolean active = true;
    public boolean showhitbox;
    public boolean showcollisionbox;
    // vfx add
    public BufferedImage[] aerialdash_fxFrames;
    public BufferedImage[] aerialdash_fxsmokeFrames;
    public BufferedImage[] backdodgeatk_fxsmokeFrames;
    public BufferedImage[] jumpsmoke_fxFrames;
    public Rectangle collisionbox;

    public HealthBar healthbar;

    public HashSet<Entity> hitlist = new HashSet<>();

    
    public Entity(gamepanel gp, int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.gp = gp;
        changeState(fallstate);
        healthbar = new HealthBar(this , gp);
    }
    
    public void takeDamage(int dmg , Entity attacker) {
        this.flashcounter = 4;
        if(attacker.x > this.x)this.knockbackVelocity = -attacker.currentstate.knockbackintensity;
        else if(attacker.x <= this.x) this.knockbackVelocity = +attacker.currentstate.knockbackintensity;
        this.verticalvelocity = attacker.currentstate.knockbackintensitybutvertical;
        this.gp.shaketimer = 4;
        if(attacker instanceof Playertest){
        this.gp.cameraShakeIntensity = attacker.currentstate.shakeintensity;
        }
        this.hp -= dmg;
        if (this.hp <= 0) {
            if(deadstate != null)changeState(deadstate);
            return;
        }
        changeState(hitstate);

    }

    public void ableToMove(){};

    public void update() {
        int currenty = this.y;
        int currentx = this.x;
        if (flashcounter > 0) flashcounter--;
        if (knockbackVelocity != 0) {
            this.x += knockbackVelocity;
            if (knockbackVelocity > 0) knockbackVelocity -= 1;
            else if (knockbackVelocity < 0) knockbackVelocity += 1;
        }
        isFacingLeft();
        isGrounded();
        this.leftWallCollision();
        this.rightWallCollision();
        if (currentstate != null) {
            currentstate.update();
        }
        int nexty = this.y;
        int nextx = this.x;
        landingPrediction(nextx , currentx, nexty , currenty);
        leftWallPrediction(nextx , currentx, nexty , currenty);
        rightWallPrediction(nextx , currentx, nexty , currenty);
        healthbar.update();
    }

    public void changeState(State newState) {
        hitlist.clear();
        if (currentstate == newState && currentstate != hitstate)
            return;
        if (currentstate != null){
            currentstate.exit();
        }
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

    public boolean wantToAirSlam() {
        return false;
    }

    public boolean wantToBackDodge() {
        return false;
    }

    public void drawCollisionBox(Graphics g) {
        g.setColor(java.awt.Color.RED);
        int screenx = collisionbox.x - gp.cameraX;
        int screeny = collisionbox.y - gp.cameraY;
        g.drawRect(screenx, screeny, collisionbox.width, collisionbox.height);
    }

    public void drawHitBox(Graphics g){
        g.setColor(java.awt.Color.GREEN);
        Rectangle hit = currentstate.hitbox;
        if(hit == null) return;
        g.drawRect(hit.x-gp.cameraX, hit.y- gp.cameraY, hit.width, hit.height);
    }

    public void draw(Graphics g){
        healthbar.draw(g);
        if (currentstate == null)
            return;
        BufferedImage frameToDraw = currentstate.getCurrentFrame();
        if (frameToDraw == null)
            return;

        int drawWidth = frameToDraw.getWidth() * scale;
        int drawHeight = frameToDraw.getHeight() * scale;
        int drawY = (this.y - gp.cameraY) - drawHeight + (currentstate.yOffset * scale);
        int drawX = (this.x - gp.cameraX) + (currentstate.xOffset * scale);
        if (facingleft) {
            g.drawImage(frameToDraw, drawX, drawY, drawWidth, drawHeight, null);
        } else {
            g.drawImage(frameToDraw, drawX + drawWidth, drawY, -drawWidth, drawHeight, null);
        }
    }

    public boolean isGrounded() {
        TileManager tm = ((PlayState)gp.smg.currentstate).tmg;
        int bottomY = collisionbox.y + collisionbox.height + 2;
        int leftcornerX = collisionbox.x + 2;
        int rightnornerX = collisionbox.x + collisionbox.width - 2;
        int realtilesize = tm.tilesize * tm.scale;
        int leftgridcoordinate = leftcornerX / realtilesize;
        int rightgridcoordinate = rightnornerX / realtilesize;
        int bottomgridcoordinate = bottomY / realtilesize;
        if (bottomgridcoordinate >= 50 || leftgridcoordinate < 0 || rightgridcoordinate >= 50) {
            return false;
        }
        if (tm.tile[tm.mapTilenum[bottomgridcoordinate][leftgridcoordinate]].collision
                || tm.tile[tm.mapTilenum[bottomgridcoordinate][rightgridcoordinate]].collision) {
            return true;
        }
        return false;
    }
    
    public boolean leftWallCollision() {
        TileManager tm = ((PlayState) gp.smg.currentstate).tmg;
        int topY = collisionbox.y + 4;
        int bottomY = collisionbox.y + collisionbox.height - 4;
        int leftcornerX = collisionbox.x - 2;
        int rightnornerX = collisionbox.x + collisionbox.width + 2;
        int realtilesize = tm.tilesize * tm.scale;
        int leftgridcoordinate = leftcornerX / realtilesize;
        int rightgridcoordinate = rightnornerX / realtilesize;
        int bottomgridcoordinate = bottomY / realtilesize;
        int topgridcoordinate = topY / realtilesize;
        if (tm.tile[tm.mapTilenum[bottomgridcoordinate][leftgridcoordinate]].collision
                || tm.tile[tm.mapTilenum[topgridcoordinate][leftgridcoordinate]].collision) {
            return true;
        }

        return false;
    }

    public boolean rightWallCollision() {
        TileManager tm = ((PlayState) gp.smg.currentstate).tmg;
        int topY = collisionbox.y + 4;
        int bottomY = collisionbox.y + collisionbox.height - 4;
        int leftcornerX = collisionbox.x - 2;
        int rightnornerX = collisionbox.x + collisionbox.width + 2;
        int realtilesize = tm.tilesize * tm.scale;
        int leftgridcoordinate = leftcornerX / realtilesize;
        int rightgridcoordinate = rightnornerX / realtilesize;
        int bottomgridcoordinate = bottomY / realtilesize;
        int topgridcoordinate = topY / realtilesize;
        if (tm.tile[tm.mapTilenum[bottomgridcoordinate][rightgridcoordinate]].collision
                || tm.tile[tm.mapTilenum[topgridcoordinate][rightgridcoordinate]].collision) {
            return true;
        }
        return false;
    }

    public int closestGrounded() {
        TileManager tm = ((PlayState) gp.smg.currentstate).tmg;
        int currentXgrid = this.x/(tm.tilesize*tm.scale);
        int currentYgrid = this.y/(tm.tilesize*tm.scale);
        int i;
        for(i = currentYgrid ; i < 50  ; i++){
            if(tm.tile[tm.mapTilenum[i][currentXgrid]].collision == true){
                return i*tm.tilesize*tm.scale; 
            }
        }
        return (i-1)*tm.tilesize*tm.scale;
         
    }

    public void isFacingLeft() {
        return;
    }

    public boolean ableToMoveLeft(){
        return(!this.leftWallCollision());
    }

    public boolean ableToMoveRight(){
        return(!this.rightWallCollision());
    }


public void landingPrediction(int nowX, int preX, int nowY, int preY) {
        TileManager tm = ((PlayState) gp.smg.currentstate).tmg;
        int realTileSize = tm.tilesize * tm.scale;

        int currentYGrid = nowY / realTileSize;
        int previousYGrid = preY / realTileSize;

        if (currentYGrid > previousYGrid) {
            int leftCol = nowX / realTileSize;
            int rightCol = (nowX + collisionbox.width - 1) / realTileSize;

            if (currentYGrid >= 50 || leftCol < 0 || rightCol >= 50) return;

            if (tm.tile[tm.mapTilenum[currentYGrid][leftCol]].collision ||
                tm.tile[tm.mapTilenum[currentYGrid][rightCol]].collision) {
                
                this.y = currentYGrid * realTileSize; 
                this.verticalvelocity = 0; 
            }
        }
    }

    public void leftWallPrediction(int nowX, int preX, int nowY, int preY) {
        TileManager tm = ((PlayState) gp.smg.currentstate).tmg;
        int realTileSize = tm.tilesize * tm.scale;

        int currentXGrid = nowX / realTileSize;
        int previousXGrid = preX / realTileSize;

        if (currentXGrid < previousXGrid) {
            int topRow = (nowY - collisionbox.height) / realTileSize;
            int bottomRow = (nowY - 1) / realTileSize;

            if (currentXGrid < 0 || topRow < 0 || bottomRow >= 50) return;

            if (tm.tile[tm.mapTilenum[topRow][currentXGrid]].collision ||
                tm.tile[tm.mapTilenum[bottomRow][currentXGrid]].collision) {
                
                this.x = (currentXGrid + 1) * realTileSize;
            }
        }
    }

    public void rightWallPrediction(int nowX, int preX, int nowY, int preY) {
        TileManager tm = ((PlayState) gp.smg.currentstate).tmg;
        int realTileSize = tm.tilesize * tm.scale;

        int currentRightX = nowX + collisionbox.width - 1;
        int previousRightX = preX + collisionbox.width - 1;

        int currentXGrid = currentRightX / realTileSize;
        int previousXGrid = previousRightX / realTileSize;

        if (currentXGrid > previousXGrid) {
            int topRow = (nowY - collisionbox.height) / realTileSize;
            int bottomRow = (nowY - 1) / realTileSize;

            if (currentXGrid >= 50 || topRow < 0 || bottomRow >= 50) return;

            if (tm.tile[tm.mapTilenum[topRow][currentXGrid]].collision ||
                tm.tile[tm.mapTilenum[bottomRow][currentXGrid]].collision) {
                
                this.x = (currentXGrid * realTileSize) - collisionbox.width;
            }
        }
    }
    public boolean wantToDash() {
        return false;
    }
}