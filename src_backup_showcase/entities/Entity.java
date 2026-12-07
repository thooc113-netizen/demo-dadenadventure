package entities;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.lang.foreign.PaddingLayout;
import java.util.HashSet;
import java.util.WeakHashMap;

import GameStates.PlayState;
import entities.Particle.particletype;
import main.*;
import states.*;
import StatusEffect.StatusManager;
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
    public int walkspeed = 3;
    public final int runspeed = 10;
    public int verticalvelocity = 0;
    public int jumpforce = 20;
    public int knockbackVelocity = 0;
    public boolean knockedup = false;
    public int invinciblecounter;
    public int hitFlashTimer = 0;
    private static final WeakHashMap<BufferedImage, BufferedImage> whiteSilhouetteCache = new WeakHashMap<>();
    public double lightTick = Math.random()*20;
    public double lightspeed;

    public double scale = 2.0;
    public int spriteOffsetX = 0;
    public int spriteOffsetY = 0;
    public final int spawnX;
    public final int spawnY;
    public boolean facingleft;
    public boolean flip;
    public boolean finalfacing;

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
    public EnemyAtkNo1State enemyatkno1state;
    public EnemyAtkNo2State enemyatkno2state;
    public EnemyAtkNo3State enemyatkno3state;
    public EnemyAtkNo4State enemyatkno4state;
    public EnemyAtkNo5State enemyatkno5state;
    public EnemySpellAtkNo1State enemyspellatkno1state;
    public EnemySpellAtkNo2State enemyspellatkno2state;
    public EnemySpellAtkNo3State enemyspellatkno3state;
    public NecroBlaster necroblaster;
    public LightBlast lightblaster;
    public DarkBlist darkblist;
    public SoulRelease soulrelease;
    public TeleportInState teleportinstate;
    public TeleportOutState teleportoutstate;
    public int LastAtkTime;

    public boolean abletojump = true;
    public boolean abletodash = true;
    public boolean abletotransition = true;
    public boolean abletorun = true;
    public boolean abletodoublejump = true;
    public int coyoteTimer = 0;
    public final int coyoteTimeMax = 8;
    public boolean abletoairdash = true;
    public boolean isinvincible = false;
    public boolean ableToMove = true;
    public boolean active = true;
    public StatusManager statusmng;
    public boolean showhitbox;
    public boolean showcollisionbox;
    public boolean fleshnotsolid;

    public BufferedImage[] aerialdash_fxFrames;
    public BufferedImage[] aerialdash_fxsmokeFrames;
    public BufferedImage[] backdodgeatk_fxsmokeFrames;
    public BufferedImage[] jumpsmoke_fxFrames;
    public BufferedImage[] hit_vfxFrames1;
    public BufferedImage[] hit_vfxFrames2;
    public BufferedImage[] hit_vfxFrames3;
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
        this.statusmng = new StatusManager(this);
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

    public void takeDamage(int dmg, Entity attacker , boolean spark , boolean needhitvfx) {
        this.LastAtkTime = 0;
        this.stats.flashcounter = 6;

        if (attacker != null) {
            if (fleshnotsolid)
            gp.playSound(SoundURL.FLESH_HIT);
            else
            gp.playSound(SoundURL.SOLID_HIT);

            if (needhitvfx) {
                if (attacker.x > this.x)
                this.knockbackVelocity = -attacker.currentstate.knockbackintensity;
                else
                this.knockbackVelocity = attacker.currentstate.knockbackintensity;

                if (attacker.currentstate.knockbackintensitybutvertical > 0) {
                    this.verticalvelocity = -Math.abs(attacker.currentstate.knockbackintensitybutvertical);
                    this.knockedup = true;
                }
            }

            if (needhitvfx && (attacker instanceof Playertest || attacker instanceof Enemy)) {
                if (attacker instanceof Playertest) {
                    int critBonus = DamageCal.lastHitCrit ? 5 : 0;
                    this.gp.triggerCameraShake(
                    attacker.currentstate.shaketime,
                    attacker.currentstate.shakeintensity + critBonus,
                    attacker.currentstate.abletoshakehorizontally,
                    attacker.currentstate.abletoshakevertically
                    );
                } else if (this instanceof Playertest && this.gp != null && dmg > 0) {
                    this.gp.triggerCameraShake(6, 6, true, false);
                }

                GetImageClass vfxLoader = new GetImageClass();
                BufferedImage[] chosenVfx;
                if (attacker instanceof Playertest && DamageCal.lastHitCrit) {
                    chosenVfx = (attacker.hit_vfxFrames3 != null) ? attacker.hit_vfxFrames3 : vfxLoader.loadHitVFX3();
                } else {
                    BufferedImage[] v1 = (attacker.hit_vfxFrames1 != null) ? attacker.hit_vfxFrames1 : vfxLoader.loadHitVFX1();
                    BufferedImage[] v2 = (attacker.hit_vfxFrames2 != null) ? attacker.hit_vfxFrames2 : vfxLoader.loadHitVFX2();
                    chosenVfx = (Math.random() < 0.5) ? v1 : v2;
                }

                if (chosenVfx != null && chosenVfx[0] != null) {
                    double hitScale = 1.15;
                    int cx = (2 * collisionbox.x + collisionbox.width) / 2;
                    int cy = (2 * collisionbox.y + collisionbox.height) / 2;
                    VFXDraw hit = new VFXDraw(0, 0, cx, cy, chosenVfx, this, gp);
                    hit.enterfacingleft = attacker.facingleft;
                    hit.vfxscale = (this instanceof Playertest) ? 1.35 : hitScale;
                    hit.speed = 2.5;
                    hit.ignoreEntityScale = true;
                    ((PlayState) gp.smg.currentstate).vfxlist.add(hit);

                    if (spark && attacker instanceof Playertest) {
                        generateSparkPartical(30, cx, cy, attacker.facingleft, 45, this.fleshnotsolid);
                    }
                }
            }
        }
        if (DamageCal.lastReaction != null && attacker != null) {
            String rx = DamageCal.lastReaction;
            DamageCal.lastReaction = null;
            StatusEffect.StatusReaction.onHitReaction(attacker, this, rx);
        }
        if (dmg > 0) this.hitFlashTimer = 8;
        boolean shieldWasActive = this.stats.energyshield > 0;
        int afterdmg = dmg - this.stats.energyshield;
        if(afterdmg > 0){
            if (shieldWasActive && gp != null) {
                gp.playSound(SoundURL.SHIELD_BREAK);
            }
            this.stats.energyshield = 0;
            this.stats.hp -= afterdmg;
        }
        else this.stats.energyshield -= dmg;
        if (this.stats.hp <= 0) {
            if (attacker instanceof Playertest && collisionbox != null) {
                int kcx = collisionbox.x + collisionbox.width / 2;
                int kcy = collisionbox.y + collisionbox.height / 2;
                generateSparkPartical(24, kcx, kcy, attacker.facingleft, 35, this.fleshnotsolid);
            }
            if (deadstate != null)
            changeState(deadstate);
            return;
        }
        if (invinciblecounter == 0 && !isAtkState(currentstate))
        changeState(hitstate);
        if (invinciblecounter == 0)
        invinciblecounter = (this instanceof Playertest) ? 120 : 4;
    }

    public void generateSparkPartical(int ammount, double x, double y, boolean isfacingleft, int life,
    boolean fleshnotsolid) {
        Color color = null;
        for (int i = 0; i < ammount; i++) {
            double vx = (Math.random() - 0.5) * 8;
            if (isfacingleft) {
                vx -= 3.5 + Math.random() * 6.5;
            } else {
                vx += 3.5 + Math.random() * 6.5;
            }

            double vy = -(2.0 + Math.random() * 6.0);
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
            p.gravity = true;
            p.particlesize = 4;
            p.trailLength = 5;
            p.collision = true;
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
        stats.updateRegen();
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
            if (verticalvelocity < 50) {
                verticalvelocity += gravitational_force;
            }
        }
        if (currentstate != null) {
            currentstate.update();
        }
        int nowX = this.x, nowY = this.y;
        this.x = preX;
        this.y = preY;
        this.y = checkVerticalPrediction(nowY);
        this.x = checkHorizontalPrediction(nowX);
        if (knockedup && isGrounded() && verticalvelocity >= 0) {
            verticalvelocity = 0;
            knockedup = false;
        }
        syncCollisionBox();
        centerX = (this.collisionbox.x * 2 + collisionbox.width) / 2;
        centerY = (this.collisionbox.y * 2 + collisionbox.height) / 2;
        if (statusmng != null)
        statusmng.update();
        if (healthbar != null)
        healthbar.update();
    }

    public boolean isAtkState(State input) {
        if (input == atkstate ||input == atkno1state || input == atkno2state || input == atkno3state || input == atkno12state
        || input == atkno22state || input == atkno12state || input == dodgeatkno1state
        || input == dodgeatkno2state || input == airatkno1state || input == airatkno2state
        || input == enemyatkno1state || input == enemyatkno2state || input == enemyatkno3state
        || input == enemyatkno4state || input == enemyatkno5state
        || input == enemyspellatkno1state || input == enemyspellatkno2state || input == enemyspellatkno3state)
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
        || input == doublejumpstate || input == backdodgestate || input == airatkno1state || input == airatkno2state
        || input == airdashstate) && this.stats.stamina <= 0) {
            return true;
        }
        return false;
    }

    public int checkHorizontalPrediction(int targetX) {
        if(gp.smg.currentstate instanceof PlayState){
            TileManager tm = ((PlayState) gp.smg.currentstate).tmg;
            int realTileSize = tm.tilesize;

            int topRow = Math.max(0, Math.min(tm.maxWorldRow - 1, (this.y - this.height + 4) / realTileSize));
            int midRow = Math.max(0, Math.min(tm.maxWorldRow - 1, (this.y - this.height / 2) / realTileSize));
            int bottomRow = Math.max(0, Math.min(tm.maxWorldRow - 1, (this.y - 4) / realTileSize));

            if (targetX < this.x) {
                int leftCol = targetX / realTileSize;
                if (leftCol >= 0 && (tm.tile[tm.mapLayers[2][topRow][leftCol]].collision
                || tm.tile[tm.mapLayers[2][midRow][leftCol]].collision
                || tm.tile[tm.mapLayers[2][bottomRow][leftCol]].collision)) {
                    return (leftCol + 1) * realTileSize;
                }
            } else if (targetX > this.x) {
                int rightCol = (targetX + this.width - 1) / realTileSize;
                if (rightCol < tm.maxWorldCol && (tm.tile[tm.mapLayers[2][topRow][rightCol]].collision
                || tm.tile[tm.mapLayers[2][midRow][rightCol]].collision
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
            if (bottomRow < tm.maxWorldRow && (tm.tile[tm.mapLayers[2][bottomRow][leftCol]].collision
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

    public void changeState(State newState) {
        if (!staminaFunction(newState)) {
            if (currentstate == null) {
                newState = (newState instanceof GroundedState) ? idlestate : fallstate;
            } else {
                return;
            }
        }
        hitlist.clear();
        if (currentstate == newState && currentstate != hitstate)
        return;

        if (currentstate != null)
        currentstate.exit();

        currentstate = newState;

        if (currentstate != null)
        currentstate.enter();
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

        int drawWidth = (int) Math.round(frameToDraw.getWidth() * scale);
        int drawHeight = (int) Math.round(frameToDraw.getHeight() * scale);

        int jitterX = (hitFlashTimer > 0)
        ? ((hitFlashTimer % 2 == 0) ? 3 : -3)
        : 0;
        int footX = this.centerX - gp.cameraX + jitterX;
        int footY = this.y - gp.cameraY;
        int dir = finalfacing ? 1 : -1;
        int drawX = footX - drawWidth / 2 + dir * ((int) Math.round(currentstate.xOffset * scale) + spriteOffsetX);
        int drawY = footY - drawHeight + (int) Math.round(currentstate.yOffset * scale) + spriteOffsetY;

        BufferedImage renderImg = (hitFlashTimer > 0) ? getWhiteSilhouette(frameToDraw) : frameToDraw;
        if (finalfacing) {
            g.drawImage(renderImg, drawX, drawY, drawWidth, drawHeight, null);
        } else {
            g.drawImage(renderImg, drawX + drawWidth, drawY, -drawWidth, drawHeight, null);
        }

        if (statusmng != null)
        statusmng.draw(g);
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

        for (int i = currentYgrid; i < tm.maxWorldRow; i++) {
            if (tm.tile[tm.mapLayers[2][i][currentCol]].collision == true) {
                return i * realTileSize;
            }
        }

        return (tm.maxWorldRow - 1) * realTileSize;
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
        TileManager tm = ((PlayState) gp.smg.currentstate).tmg;
        int ts = tm.tilesize;
        int bottomRow = (this.y + 1) / ts;
        int leftCol = (this.x + 2) / ts;
        int rightCol = (this.x + this.width - 2) / ts;
        if (bottomRow >= tm.maxWorldRow || leftCol < 0 || rightCol >= tm.maxWorldCol)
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
