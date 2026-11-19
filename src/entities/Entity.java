package entities;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.HashSet;
import java.util.WeakHashMap;

import GameStates.PlayState;
import entities.Particle.particletype;
import main.*;
import states.*;
import tiles.TileManager;

public abstract class Entity {

    public int x;
    public int y;
    public int centerX;
    public int centerY;
    public int width;
    public int height;
    public Rectangle collisionbox = new Rectangle();

    public int gravitational_force = 1;
    public int speed;
    public final int walkspeed = 3;
    public final int runspeed = 10;
    public int verticalvelocity = 0;
    public int jumpforce = 25;
    public int knockbackVelocity = 0;
    public boolean knockedup = false;
    /** Player damage grace period, separate from stagger resistance. */
    public int invinciblecounter;
    public int staggerCounter;
    public int dodgeInvulnerabilityTicks;
    public static final int PLAYER_HURT_GRACE_TICKS = 30;
    public int hitFlashTimer = 0;
    private static final WeakHashMap<BufferedImage, BufferedImage> whiteSilhouetteCache = new WeakHashMap<>();
    public double lightTick = Math.random()*20;
    public double lightspeed;

    public int scale = 2;
    public int spriteOffsetX = 0;
    public int spriteOffsetY = 0;
    public final int spawnX;
    public final int spawnY;
    public boolean facingleft;
    public boolean flip;
    boolean finalfacing;

    public gamepanel gp;
    public EntityStats stats;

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
    public NecroBlaster necroblaster;
    public LightBlast lightblaster;
    public DarkBlist darkblist;
    public SoulRelease soulrelease;
    public int LastAtkTime;

    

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
    public boolean fleshnotsolid;

    public BufferedImage[] aerialdash_fxFrames;
    public BufferedImage[] aerialdash_fxsmokeFrames;
    public BufferedImage[] backdodgeatk_fxsmokeFrames;
    public BufferedImage[] jumpsmoke_fxFrames;
    public BufferedImage[] hit_vfxFrames1;
    public BufferedImage[] hit_vfxFrames2;
    public BufferedImage[] NecroBlaster_vfx;

    public HealthBar healthbar;
    public HashSet<Entity> hitlist = new HashSet<>();

    public Entity(gamepanel gp, int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.spawnX = x;
        this.spawnY = y;
        this.width = width;
        this.height = height;
        this.gp = gp;
        this.stats = new EntityStats();
        this.stats.hp = this.stats.basemaxhp;
        changeState(fallstate);
        if (!(this instanceof DropItem))
            healthbar = new HealthBar(this, gp);
    }

    public boolean staminaFunction(State nextState) {
        if (this instanceof Playertest && nextState != null ) {
            if (this.stats.stamina < nextState.staminaConsume) {
                return false; 
            }
            this.stats.stamina -= nextState.staminaConsume;
            return true;
        }
        return true; 
    }

    public boolean isAlive() {
        return active && stats.hp > 0 && (deadstate == null || currentstate != deadstate);
    }
    public boolean canReceiveDamage() {
        return isAlive() && !isinvincible && dodgeInvulnerabilityTicks <= 0
                && (!(this instanceof Playertest) || invinciblecounter <= 0);
    }
    public void takeDamage(int dmg, Entity attacker , boolean spark , boolean needhitvfx) {
        if (dmg <= 0 || !canReceiveDamage()) return;
        this.LastAtkTime = 0;
        this.stats.flashcounter = 4;
        if (attacker != null && attacker.currentstate != null) this.gp.shaketimer = attacker.currentstate.shaketime;

        if (attacker != null && attacker.currentstate != null) {

            if (this instanceof Playertest) {
                gp.playSound(SoundURL.PLAYER_HURT);
            } else if (fleshnotsolid) {
                gp.playSound(SoundURL.ENEMY_HURT);
            } else {
                gp.playSound(SoundURL.SOLID_HIT);
            }

            if (attacker.x > this.x)
                this.knockbackVelocity = -attacker.currentstate.knockbackintensity;
            else
                this.knockbackVelocity = attacker.currentstate.knockbackintensity;

            if (attacker.currentstate.knockbackintensitybutvertical > 0) {
                this.verticalvelocity = -Math.abs(attacker.currentstate.knockbackintensitybutvertical);
                this.knockedup = true;
            }

            if (attacker instanceof Playertest) {
                this.gp.cameraShakeIntensity = attacker.currentstate.shakeintensity;
                if (attacker.hit_vfxFrames1 != null) {
                    int drawx = (2 * collisionbox.x + collisionbox.width) / 2
                            - (attacker.hit_vfxFrames1[0].getWidth() * scale) / 4;
                    int drawy = (2 * collisionbox.y + collisionbox.height) / 2
                            - (attacker.hit_vfxFrames1[0].getHeight() * scale) / 4;
                    int centerX = (2 * collisionbox.x + collisionbox.width) / 2;
                    int centerY = (2 * collisionbox.y + collisionbox.height) / 2;
                    if(needhitvfx){
                    VFXDraw hit = new VFXDraw(-10, 0, drawx, drawy, attacker.hit_vfxFrames1, this, gp);
                    hit.enterfacingleft = attacker.facingleft;
                    hit.vfxscale = 2;
                    hit.speed = 2;
                    ((PlayState) gp.smg.currentstate).vfxlist.add(hit);
                    }
                    if(spark)
                    generateSparkPartical(30, centerX, centerY, attacker.facingleft, 45, this.fleshnotsolid);
                }
            }
        }
        if (dmg > 0) this.hitFlashTimer = 6;
        int shieldBefore = Math.max(0, stats.energyshield);
        int shieldDamage = Math.min(shieldBefore, dmg);
        stats.energyshield = shieldBefore - shieldDamage;
        stats.hp = Math.max(0, stats.hp - (dmg - shieldDamage));
        if (shieldBefore > 0 && stats.energyshield == 0 && gp != null) gp.playSound(SoundURL.SHIELD_BREAK);
        if (this instanceof Playertest) invinciblecounter = PLAYER_HURT_GRACE_TICKS;
        if (stats.hp <= 0) {
            onDeath();
            return;
        }
        if (staggerCounter <= 0 && !isAtkState(currentstate)) {
            if (hitstate != null) changeState(hitstate);
            staggerCounter = 18;
        }
    }

    public void generateSparkPartical(int ammount, double x, double y, boolean isfacingleft, int life,
            boolean fleshnotsolid) {
        Color color = null;
        for (int i = 0; i < ammount; i++) {
            double vx = (Math.random() - 0.5) * 6;
            if (isfacingleft) {
                vx -= 1 + Math.random()*3;
            } else {
                vx += 1 + Math.random()*3;
            }

            double vy = ((Math.random() * 8) - 4);
            int reallife = life + (int) (Math.random() * life);
            if (!fleshnotsolid) {
                if (i % 4 == 0)
                    color = java.awt.Color.ORANGE;
                else if (i % 4 == 1)
                    color = java.awt.Color.YELLOW;
                else if (i % 4 == 2)
                    color = java.awt.Color.ORANGE;
                else if (i % 4 == 3)
                    color = java.awt.Color.white;
            } else {
                color = java.awt.Color.RED;
            }
            Particle p = new Particle(x, y, vx, vy, reallife, color, gp);
            p.collision = true;
            p.gravity = false;
            p.type = particletype.SPARK;
            ((PlayState) gp.smg.currentstate).particlelist.add(p);
        }
    }
    public void generateSparkPartical(int ammount, double x, double y, boolean isfacingleft, int life,
            boolean fleshnotsolid , Color color) {
        for (int i = 0; i < ammount; i++) {
            double vx = (Math.random() - 0.5) * 6;
            if (isfacingleft) {
                vx -= 1 + Math.random()*3;
            } else {
                vx += 1 + Math.random()*3;
            }

            double vy = ((Math.random() * 8) - 4);
            int reallife = life + (int) (Math.random() * life);
            Particle p = new Particle(x, y, vx, vy, reallife, color, gp);
            p.collision = true;
            p.gravity = false;
            p.type = particletype.SPARK;
            ((PlayState) gp.smg.currentstate).particlelist.add(p);
        }
    }

    public void ableToMove() {
    }

    public void update() {
        if (stats.hp > 0) stats.updateRegen();
        if (staggerCounter > 0) staggerCounter--;
        if (dodgeInvulnerabilityTicks > 0) dodgeInvulnerabilityTicks--;
        lightTick += 0.1;
        LastAtkTime++;
        if(lightTick*lightspeed > Math.PI*2) lightTick = 0;
        int preX = this.x, preY = this.y;
        if (invinciblecounter > 0)
            invinciblecounter--;
        if (hitFlashTimer > 0)
            hitFlashTimer--;
        if (flip)
            finalfacing = !facingleft;
        else
            finalfacing = facingleft;
        if (this instanceof Playertest && this.stats.stamina < this.stats.basestamina && this.stats.staminaRegen > 0) {
            this.stats.staminaRegenAccum += this.stats.staminaRegen / 60.0;
            if (this.stats.staminaRegenAccum >= 1.0) {
                int gain = (int) this.stats.staminaRegenAccum;
                this.stats.stamina = Math.min(this.stats.basestamina, this.stats.stamina + gain);
                this.stats.staminaRegenAccum -= gain;
            }
        }
        isFacingLeft();
        if (this.stats.flashcounter > 0)
            this.stats.flashcounter--;
        if (knockbackVelocity != 0) {
            this.x += knockbackVelocity;
            if (knockbackVelocity > 0)
                knockbackVelocity -= 1;
            else if (knockbackVelocity < 0)
                knockbackVelocity += 1;
        }
        if (knockedup) {
            this.y += verticalvelocity;
        }
        if (currentstate != null) {
            currentstate.update();
        }
        int nowX = this.x, nowY = this.y;
        this.x = preX;
        this.y = preY;
        this.y = checkVerticalPrediction(nowY);
        this.x = checkHorizontalPrediction(nowX);
        syncCollisionBox();
        centerX = (this.collisionbox.x * 2 + collisionbox.width) / 2;
        centerY = (this.collisionbox.y * 2 + collisionbox.height) / 2;
        if (healthbar != null)
            healthbar.update();
    }

    public boolean isAtkState(State input) {
        if (input == atkstate ||input == atkno1state || input == atkno2state || input == atkno3state || input == atkno12state
                || input == atkno22state || input == atkno12state || input == dodgeatkno1state
                || input == dodgeatkno2state || input == airatkno1state || input == airatkno2state)
            return true;
        return false;
    }

    public void syncCollisionBox() {
        collisionbox.x = this.x;
        collisionbox.y = this.y - this.height;
        collisionbox.width = this.width;
        collisionbox.height = this.height;
    }

    public boolean NeedStaminaCharge(State input) {
        if ((input == atkno1state || input == atkno2state || input == atkno3state || input == atkno12state
                || input == atkno22state || input == atkno12state || input == dodgeatkno1state
                || input == dodgeatkno2state || input == doublejumpstate || input == slidestate
                || input == doublejumpstate || input == airatkno1state || input == airatkno2state
                || input == airdashstate) && this.stats.stamina <= 0) {
            return true;
        }
        return false;
    }

    public int checkHorizontalPrediction(int targetX) {
        if(gp.smg.currentstate instanceof PlayState){
        TileManager tm = ((PlayState) gp.smg.currentstate).tmg;
        int realTileSize = tm.tilesize;

        int topRow = (this.y - this.height + 4) / realTileSize;
        int bottomRow = (this.y - 4) / realTileSize;

        if (targetX < this.x) {
            int leftCol = targetX / realTileSize;
            if (leftCol >= 0 && (tm.tile[tm.mapLayers[2][topRow][leftCol]].collision
                    || tm.tile[tm.mapLayers[2][bottomRow][leftCol]].collision)) {

                return (leftCol + 1) * realTileSize;
            }
        } else if (targetX > this.x) {
            int rightCol = (targetX + this.width) / realTileSize;
            if (rightCol < 50 && (tm.tile[tm.mapLayers[2][topRow][rightCol]].collision
                    || tm.tile[tm.mapLayers[2][bottomRow][rightCol]].collision)) {

                return rightCol * realTileSize - this.width;
            }
        }
    }
        return targetX;
    }

    public int checkVerticalPrediction(int targetY) {
        TileManager tm = ((PlayState) gp.smg.currentstate).tmg;
        int realTileSize = tm.tilesize;

        int leftCol = (this.x + 2) / realTileSize;
        int rightCol = (this.x + this.width - 2) / realTileSize;

        if (targetY > this.y) {
            int bottomRow = targetY / realTileSize;
            if (bottomRow < 50 && (tm.tile[tm.mapLayers[2][bottomRow][leftCol]].collision
                    || tm.tile[tm.mapLayers[2][bottomRow][rightCol]].collision)) {

                this.verticalvelocity = 0;
                this.knockedup = false;
                return bottomRow * realTileSize;
            }
        } else if (targetY < this.y) {
            int topRow = (targetY - this.height) / realTileSize;
            if (topRow >= 0 && (tm.tile[tm.mapLayers[2][topRow][leftCol]].collision
                    || tm.tile[tm.mapLayers[2][topRow][rightCol]].collision)) {

                this.verticalvelocity = 0;
                return (topRow + 1) * realTileSize + this.height;
            }
        }
        return targetY;
    }

    /** A rejected transition never charges resources or clears the current hit list. */
    protected boolean isDeathTransition(State next) { return next == deadstate; }
    protected void onDeath() { if (deadstate != null) changeState(deadstate); }

    public boolean tryChangeState(State next) {
        if (next == null || !active || (currentstate == deadstate && deadstate != null)) return false;
        if (stats.hp <= 0 && !isDeathTransition(next)) return false;
        if (currentstate == next) return false;
        if (!staminaFunction(next)) return false;
        if (currentstate != null) {
            currentstate.exit();
            currentstate.hitbox = null;
        }
        hitlist.clear();
        currentstate = next;
        next.hitbox = null;
        next.enter();
        return true;
    }
    public void changeState(State next) {
        if (tryChangeState(next)) return;
        // Exhausted combos recover instead of sticking on their final frame.
        if (isAlive() && next != null && stats.stamina < next.staminaConsume)
            tryChangeState(next instanceof AirBorneState ? fallstate : idlestate);
    }

    public void draw(Graphics g) {
        if (healthbar != null)
            healthbar.draw(g);
        if (currentstate == null)
            return;

        if (this.stats.flashcounter > 0 && this.stats.flashcounter % 2 != 0) {
            if (showcollisionbox)
                drawCollisionBox(g);
            if (showhitbox)
                drawHitBox(g);
            return;
        }

        BufferedImage frameToDraw = currentstate.getCurrentFrame();
        if (frameToDraw == null)
            return;

        int drawWidth = frameToDraw.getWidth() * scale;
        int drawHeight = frameToDraw.getHeight() * scale;

        int drawX = (this.x - gp.cameraX) + (currentstate.xOffset * scale) + spriteOffsetX;
        int drawY = (this.y - gp.cameraY) - drawHeight + (currentstate.yOffset * scale) + spriteOffsetY;

        BufferedImage renderImg = (hitFlashTimer > 0) ? getWhiteSilhouette(frameToDraw) : frameToDraw;
        if (finalfacing) {
            g.drawImage(renderImg, drawX, drawY, drawWidth, drawHeight, null);
        } else {
            g.drawImage(renderImg, drawX + drawWidth, drawY, -drawWidth, drawHeight, null);
        }

        if (showcollisionbox)
            drawCollisionBox(g);
        if (showhitbox)
            drawHitBox(g);
    }


    private static BufferedImage getWhiteSilhouette(BufferedImage src) {
        if (src == null) return null;
        BufferedImage cached = whiteSilhouetteCache.get(src);
        if (cached != null) return cached;

        BufferedImage white = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = white.createGraphics();
        g2.drawImage(src, 0, 0, null);
        g2.setComposite(AlphaComposite.SrcIn);
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, src.getWidth(), src.getHeight());
        g2.dispose();

        whiteSilhouetteCache.put(src, white);
        return white;
    }

    public void drawCollisionBox(Graphics g) {
        g.setColor(java.awt.Color.RED);
        int screenx = collisionbox.x - gp.cameraX;
        int screeny = collisionbox.y - gp.cameraY;
        g.drawRect(screenx, screeny, collisionbox.width, collisionbox.height);
    }

    public void drawHitBox(Graphics g) {
        g.setColor(java.awt.Color.GREEN);
        Rectangle hit = currentstate.hitbox;
        if (hit == null)
            return;
        g.drawRect(hit.x - gp.cameraX, hit.y - gp.cameraY, hit.width, hit.height);
    }

    public int closestGrounded() {
        TileManager tm = ((PlayState) gp.smg.currentstate).tmg;
        int realTileSize = tm.tilesize;

        int currentCol = (this.x + (this.width / 2)) / realTileSize;

        int currentYgrid = this.y / realTileSize;

        for (int i = currentYgrid; i < 50; i++) {

            if (tm.tile[tm.mapLayers[2][i][currentCol]].collision == true) {
                return i * realTileSize;
            }
        }

        return 49 * realTileSize;
    }

    public boolean wantToMove() {
        return false;
    }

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

    public boolean wantToDash() {
        return false;
    }

    public void isFacingLeft() {
    }
    public boolean wantToRealeaseSoul(){
        return false;
    }

    public boolean isGrounded() {
        if (gp == null || gp.smg == null || !(gp.smg.currentstate instanceof PlayState ps))
            return true;
        TileManager tm = ps.tmg;
        if (tm == null || tm.tile == null || tm.mapLayers == null)
            return true;
        int ts = tm.tilesize;
        int bottomRow = (this.y + 1) / ts;
        int leftCol = (this.x + 2) / ts;
        int rightCol = (this.x + this.width - 2) / ts;
        if (bottomRow >= 50 || leftCol < 0 || rightCol >= 50)
            return false;
        return (tm.tile[tm.mapLayers[2][bottomRow][leftCol]].collision
                || tm.tile[tm.mapLayers[2][bottomRow][rightCol]].collision);
    }

    public void patrolO() {
    }

    public void patrol() {
    }
    public boolean wantToUseNo1Skill(){
        return false;
    }
    public boolean wantToUseNo2Skill(){
        return false;
    }
    public boolean wantToUseNo3Skill(){
        return false;
    }
}