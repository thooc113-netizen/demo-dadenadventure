package entities;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import main.gamepanel;
import states.*;

public class Mimic extends Enemy {

    public boolean awakened = false;
    public int awakeningRange = 200;
    public int attackCooldownTimer = 0;

    // Active (transformed) collision box and draw offsets.
    private final int activeWidth = 80;
    private final int activeHeight = 70;
    private final int activeSpriteOffsetX = -106;
    private final int activeSpriteOffsetY = 126;

    private HealthBar cachedHealthBar;

    private final MimicAwakeState awakeState;
    private final IdleState activeIdleState;
    private final WalkState activeWalkState;
    private final FallState activeFallState;
    private final AtkNo1State activeAttackState;
    private final HitState activeHitState;
    private final DeadState activeDeadState;

    public Mimic(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);

        // All Mimic sheets are single-row strips of 146x146 frames.
        BufferedImage[] closedFrames = FlyingEnemy.safeFallback(
                FlyingEnemy.loadSheet("/Enemies/Mimic/Idle_closed.png", 1), null);
        BufferedImage[] openFrames = FlyingEnemy.safeFallback(
                FlyingEnemy.loadSheet("/Enemies/Mimic/idle_open.png", 1), closedFrames);
        BufferedImage[] transformedIdleFrames = FlyingEnemy.safeFallback(
                FlyingEnemy.loadSheet("/Enemies/Mimic/idle_transformed.png", 9), closedFrames);
        BufferedImage[] openingFrames = FlyingEnemy.safeFallback(
                FlyingEnemy.loadSheet("/Enemies/Mimic/opening.png", 6), openFrames);
        BufferedImage[] transformFrames = FlyingEnemy.safeFallback(
                FlyingEnemy.loadSheet("/Enemies/Mimic/transform.png", 7), transformedIdleFrames);
        BufferedImage[] walkFrames = FlyingEnemy.safeFallback(
                FlyingEnemy.loadSheet("/Enemies/Mimic/walk.png", 6), transformedIdleFrames);
        BufferedImage[] attack2Frames = FlyingEnemy.safeFallback(
                FlyingEnemy.loadSheet("/Enemies/Mimic/attack_2.png", 13), transformedIdleFrames);
        BufferedImage[] attack1Frames = FlyingEnemy.safeFallback(
                FlyingEnemy.loadSheet("/Enemies/Mimic/attack_1.png", 14), attack2Frames);
        BufferedImage[] hurtFrames = FlyingEnemy.safeFallback(
                FlyingEnemy.loadSheet("/Enemies/Mimic/hurt.png", 3), transformedIdleFrames);
        BufferedImage[] deathFrames = FlyingEnemy.safeFallback(
                FlyingEnemy.loadSheet("/Enemies/Mimic/death.png", 6), transformedIdleFrames);

        this.scale = 2;

        // Dormant collision box matches the small closed chest.
        // Frame is 146x146. Closed chest spans x[58..88], y[..82].
        // offsetX = (60 - 146*2) / 2 = -116
        // offsetY = (146 - 82 - 1) * 2 = 126  (visible bottom lands on the feet line)
        this.width = 60;
        this.height = 40;
        this.spriteOffsetX = -116;
        this.spriteOffsetY = 126;

        this.showcollisionbox = false;
        this.showhitbox = false;
        this.flip = true;
        fleshnotsolid = true;
        this.stats.hitrange = 15;
        this.stats.initMonsterStats(level, 200, 12, 3, 1.0);

        IdleState dormantIdleState = new IdleState(this, closedFrames);
        WalkState dormantWalkState = new WalkState(this, closedFrames);
        FallState dormantFallState = new FallState(this, closedFrames);
        HitState dormantHitState = new HitState(this, closedFrames);
        DeadState dormantDeadState = new DeadState(this, closedFrames);

        this.activeIdleState = new IdleState(this, transformedIdleFrames);
        this.activeWalkState = new WalkState(this, walkFrames);
        this.activeFallState = new FallState(this, transformedIdleFrames);
        this.activeAttackState = new MimicBiteState(this, attack1Frames);
        this.activeAttackState.slowness = 3;
        this.activeHitState = new HitState(this, hurtFrames);
        this.activeDeadState = new DeadState(this, deathFrames);

        this.awakeState = new MimicAwakeState(this, openingFrames, transformFrames, 5,
                () -> completeAwakening());

        this.idlestate = dormantIdleState;
        this.walkstate = dormantWalkState;
        this.fallstate = dormantFallState;
        this.hitstate = dormantHitState;
        this.deadstate = dormantDeadState;
        this.atkno1state = this.activeAttackState;

        changeState(this.idlestate);

        // Dormant chest must not reveal a floating HP bar.
        this.cachedHealthBar = this.healthbar;
        this.healthbar = null;
    }

    @Override
    public void takeDamage(int dmg, Entity attacker, boolean spark, boolean needhitvfx) {
        super.takeDamage(dmg, attacker, spark, needhitvfx);

        // Player attacked the disguised chest: wake up immediately.
        // Dead mimics must not awaken; if a hit interrupted the opening
        // animation, the awakening restarts from the first frame.
        if (!awakened && stats.hp > 0 && active && currentstate != deadstate && currentstate != awakeState) {
            changeState(awakeState);
        }
    }

    @Override
    public void update() {
        if (attackCooldownTimer > 0)
            attackCooldownTimer--;
        super.update();
        // AtkNo1State shifts left-facing attacks by -100; reset it like Rat does.
        if (atkno1state != null)
            atkno1state.xOffset = 0;
    }

    @Override
    public void tracing() {
        if (currentstate == atkno1state) return;
        if (p == null) return;

        if (this.x <= p.x) {
            if (this.x <= p.x - p.collisionbox.width)
                this.facingleft = false;
            if (this.collisionbox.intersects(p.collisionbox)) {
                if (attackCooldownTimer <= 0) {
                    changeState(atkno1state);
                } else {
                    changeState(idlestate);
                }
            } else if (this.x < p.x) {
                changeState(walkstate);
            } else {
                changeState(idlestate);
            }
        } else {
            if (this.x >= p.x + p.collisionbox.width)
                this.facingleft = true;
            if (this.collisionbox.intersects(p.collisionbox)) {
                if (attackCooldownTimer <= 0) {
                    changeState(atkno1state);
                } else {
                    changeState(idlestate);
                }
            } else if (this.x >= p.x) {
                changeState(walkstate);
            } else {
                changeState(idlestate);
            }
        }
    }

    @Override
    public void patrol() {
        if (!awakened) {
            if (currentstate == awakeState)
                return;
            if (p == null || !p.active)
                return;

            int dx = p.x - this.x;
            int dy = p.y - this.y;
            if (dx * dx + dy * dy <= awakeningRange * awakeningRange) {
                changeState(awakeState);
            }
            return;
        }
        super.patrol();
    }

    public void completeAwakening() {
        if (awakened)
            return;
        awakened = true;

        this.idlestate = activeIdleState;
        this.walkstate = activeWalkState;
        this.fallstate = activeFallState;
        this.atkno1state = activeAttackState;
        this.hitstate = activeHitState;
        this.deadstate = activeDeadState;

        // Transformed collision box matches the larger body.
        // Frame is 146x146. Transformed idle spans x[56..98], y[..82].
        // offsetX = (80 - 146*2) / 2 = -106
        // offsetY stays (146 - 82 - 1) * 2 = 126
        this.width = activeWidth;
        this.height = activeHeight;
        this.spriteOffsetX = activeSpriteOffsetX;
        this.spriteOffsetY = activeSpriteOffsetY;

        // Awakening complete: show the floating HP bar from now on.
        this.healthbar = (this.cachedHealthBar != null) ? this.cachedHealthBar : new HealthBar(this, gp);

        syncCollisionBox();
        changeState(this.idlestate);
    }

    @Override
    public boolean wantToMove() {
        return awakened;
    }

    @Override
    public void draw(Graphics g) {
        super.draw(g);
        if (showcollisionbox)
            drawCollisionBox(g);
    }

    private static class MimicBiteState extends AtkNo1State {

        private final BufferedImage[] frames;
        private int currentFrame = 0;
        private double frameCount = 0;
        private int chompTimer = 0;
        private static final int CHOMP_FRAME = 13; // Frame 13 is where the jaws snap shut
        private static final int CHOMP_HOLD_TICKS = 12; // Keep jaws clamped for visual impact

        public MimicBiteState(Entity e, BufferedImage[] frames) {
            super(e, frames);
            this.frames = frames;
            this.shakeintensity = 10;
            this.dmgmulti = 1.2f;
            this.knockbackintensity = 6;
            this.shaketime = 18;
        }

        @Override
        public void enter() {
            currentFrame = 0;
            frameCount = 0;
            chompTimer = 0;
            hitbox = null;
            this.xOffset = 0;
        }

        @Override
        public void exit() {
            hitbox = null;
            currentFrame = 0;
            frameCount = 0;
            chompTimer = 0;
        }

        @Override
        public void update() {
            frameCount += e.stats.haste;

            // Frames 0 to 12: Wind-up / jaws opening - NO damage is dealt yet
            if (currentFrame < CHOMP_FRAME) {
                hitbox = null;

                if (frameCount >= slowness) {
                    currentFrame++;
                    frameCount -= slowness;

                    // The exact moment frame reaches 13 (jaws slam shut!)
                    if (currentFrame == CHOMP_FRAME) {
                        e.gp.shakehorizontally = true;
                        if (e.gp != null) e.gp.playSound(SoundURL.MIMIC_ATTACK);
                    }
                }
            } else {
                // Frame 13: JAWS CLAMP SHUT! Active bite impact
                int hitrange = e.stats.hitrange * 5;
                createSymmetricHitbox(hitrange, 0);

                chompTimer++;
                if (chompTimer >= CHOMP_HOLD_TICKS) {
                    hitbox = null;
                    if (e instanceof Mimic m) {
                        m.attackCooldownTimer = 90; 
                    }
                    e.changeState(e.idlestate);
                }
            }
        }

        @Override
        public BufferedImage getCurrentFrame() {
            if (currentFrame >= frames.length) {
                return frames[frames.length - 1];
            }
            return frames[currentFrame];
        }
    }

}
