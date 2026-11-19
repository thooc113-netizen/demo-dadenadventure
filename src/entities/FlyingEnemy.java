package entities;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

import GameStates.PlayState;
import main.gamepanel;
import states.IdleState;
import states.State;
import tiles.TileManager;

public abstract class FlyingEnemy extends Entity {

    public enum FlyingState {
        FLYING, CHASE, ATTACKING, HURT, FLY_TO_FALL, FALLING, DEAD
    }

    public FlyingState currentStateEnum = FlyingState.FLYING;

    public State flyState;
    public State attackState;
    public State flyToFallState;
    public State fallingState;

    public int aggroRange = 280;
    public int attackCooldownMax = 70;
    public int patrolSwitchTicks = 100;
    public double patrolSinAmp = 20.0;
    public double patrolSinFreq = 0.04;
    public float gravityAcc = 0.55f;
    public float maxFallSpeed = 18f;

    public int cbOffsetX = 82;
    public int cbOffsetY = 95;
    public int attackHitStart = 4;
    public int attackHitEnd = 7;
    public int attackFrameDelay = 4;
    public int attackSound = SoundURL.BAT_ATTACK;

    protected int attackCooldownTimer = 0;
    protected int patrolTicks = 0;
    protected int patrolDir = 1;
    protected double sinAngle = 0.0;
    protected int originY;
    protected boolean altitudeInitialized = false;
    protected float fallVelocity = 0f;

    public FlyingEnemy(gamepanel gp, int x, int y, int width, int height) {
        super(gp, x, y, width, height);
        this.originY = y;
    }

    public static BufferedImage[] loadSheet(String path, int frameCount) {
        try (InputStream in = FlyingEnemy.class.getResourceAsStream(path)) {
            if (in == null) throw new IOException("Resource not found: " + path);
            BufferedImage sheet = ImageIO.read(in);
            int fw = sheet.getWidth() / frameCount;
            int fh = sheet.getHeight();
            BufferedImage[] frames = new BufferedImage[frameCount];
            for (int i = 0; i < frameCount; i++) {
                frames[i] = sheet.getSubimage(i * fw, 0, fw, fh);
            }
            return frames;
        } catch (Exception e) {
            e.printStackTrace();
            return new BufferedImage[0];
        }
    }

    public static BufferedImage[] safeFallback(BufferedImage[] frames, BufferedImage[] fallback) {
        if (frames != null && frames.length > 0) return frames;
        if (fallback != null && fallback.length > 0) return fallback;
        return new BufferedImage[]{ new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB) };
    }

    public void transitionState(FlyingState newState) {
        if (newState == null) return;
        if (isDying() && newState != FlyingState.FALLING && newState != FlyingState.DEAD) return;

        currentStateEnum = newState;

        State targetState = switch (newState) {
            case FLYING, CHASE -> flyState;
            case ATTACKING -> attackState;
            case HURT -> hitstate;
            case FLY_TO_FALL -> { fallVelocity = 0f; yield flyToFallState; }
            case FALLING -> { fallVelocity = 0f; yield fallingState; }
            case DEAD -> deadstate;
        };
        changeState(targetState);
    }

    protected boolean isDying() {
        return currentStateEnum == FlyingState.FLY_TO_FALL
            || currentStateEnum == FlyingState.FALLING
            || currentStateEnum == FlyingState.DEAD;
    }

    @Override protected boolean isDeathTransition(State next) {
        return next == deadstate || next == flyToFallState || next == fallingState;
    }
    @Override protected void onDeath() { transitionState(FlyingState.FLY_TO_FALL); }

    @Override public boolean canReceiveDamage() { return super.canReceiveDamage() && !isDying(); }

    @Override
    public void takeDamage(int damage, Entity attacker , boolean spark , boolean needvfx) {
        if (!canReceiveDamage() || damage <= 0) return;
        super.takeDamage(damage, attacker, spark, needvfx);

        if (stats.hp > 0) {
            currentStateEnum = FlyingState.HURT;
        }
    }

    @Override
    public void update() {
        if (!active || currentstate == null) return;

        checkInitialAltitude();
        if (stats.flashcounter > 0) stats.flashcounter--;
        applyKnockback();

        switch (currentStateEnum) {
            case FLY_TO_FALL, DEAD -> currentstate.update();
            case FALLING -> updateFalling();
            case HURT -> {
                currentstate.update();
                if (currentstate != hitstate) currentStateEnum = FlyingState.FLYING;
            }
            default -> updateAI();
        }

        syncCollisionBox();
        refreshCenter();
        if (healthbar != null) healthbar.update();
    }

    protected void updateFalling() {
        fallVelocity = Math.min(fallVelocity + gravityAcc, maxFallSpeed);
        y += (int) fallVelocity;

        int groundY = getGroundY();
        if (this.y >= groundY) {
            y = groundY;
            fallVelocity = 0f;
            transitionState(FlyingState.DEAD);
            return;
        }
        currentstate.update();
    }

    protected void updateAI() {
        if (attackCooldownTimer > 0) attackCooldownTimer--;
        if (currentStateEnum == FlyingState.ATTACKING) {
            currentstate.update();
            return;
        }

        Playertest player = getPlayer();
        if (player != null && player.active) {
            int plrLeft = player.x, plrRight = player.x + 85, plrCenterX = player.x + 42, plrChestY = player.y - 65;
            int myCenterX = this.x + cbOffsetX, myCenterY = this.y - this.height / 2;
            double distToPlayer = Math.hypot(plrCenterX - myCenterX, plrChestY - myCenterY);

            if (distToPlayer <= aggroRange) {
                boolean isLeftOfPlayer = (myCenterX < plrCenterX);
                facingleft = !isLeftOfPlayer;

                int mouthX = facingleft ? (this.x + 50) : (this.x + 115);
                double surfaceDist = isLeftOfPlayer ? (plrLeft - mouthX) : (mouthX - plrRight);
                double deltaY = plrChestY - myCenterY;

                if (surfaceDist <= 22 && surfaceDist >= -15 && Math.abs(deltaY) <= 50 && attackCooldownTimer <= 0) {
                    transitionState(FlyingState.ATTACKING);
                    currentstate.update();
                    return;
                } else {
                    if (currentStateEnum != FlyingState.CHASE) transitionState(FlyingState.CHASE);
                    double targetX = isLeftOfPlayer ? (plrLeft - 130) : (plrRight - 35);
                    double targetY = plrChestY + this.height / 2;
                    double moveDX = targetX - this.x, moveDY = targetY - this.y;
                    double moveDist = Math.hypot(moveDX, moveDY);

                    if (attackCooldownTimer > 0) {
                        if (surfaceDist < 15) this.x += isLeftOfPlayer ? -1 : 1;
                    } else if (moveDist > 2) {
                        this.x += (int) Math.round((moveDX / moveDist) * speed);
                        this.y += (int) Math.round((moveDY / moveDist) * speed);
                    }
                }
            } else patrol();
        } else patrol();

        currentstate.update();
    }

    @Override
    public void patrol() {
        if (currentStateEnum != FlyingState.FLYING) {
            originY = this.y;
            transitionState(FlyingState.FLYING);
        }

        x += speed * patrolDir;
        facingleft = patrolDir < 0;

        sinAngle += patrolSinFreq;
        y = (int) (originY + Math.sin(sinAngle) * patrolSinAmp);

        patrolTicks++;
        if (patrolTicks >= patrolSwitchTicks) {
            patrolDir *= -1;
            patrolTicks = 0;
        }
    }

    public void onAttackComplete() {
        attackCooldownTimer = attackCooldownMax;
        x += facingleft ? 16 : -16;
        y -= 8;
        transitionState(FlyingState.CHASE);
    }

    public boolean damagePlayer(Rectangle attackHitbox) {
        Playertest player = getPlayer();
        if (player == null || !player.active || player.collisionbox == null) return false;
        if (!attackHitbox.intersects(player.collisionbox)) return false;
        return Combat.strike(this, player, DamageCal.Attack.capture(this, currentstate.dmgmulti)).accepted();
    }

    protected void applyKnockback() {
        if (knockbackVelocity != 0) {
            x += knockbackVelocity;
            if (knockbackVelocity > 0) knockbackVelocity--;
            else knockbackVelocity++;
        }
    }

    protected Playertest getPlayer() {
        if (gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps) {
            return ps.player;
        }
        return null;
    }

    @Override
    public void syncCollisionBox() {
        collisionbox.width = this.width;
        collisionbox.height = this.height;
        collisionbox.x = this.x + cbOffsetX - this.width / 2;
        collisionbox.y = this.y - cbOffsetY;
    }

    protected void refreshCenter() {
        centerX = collisionbox.x + collisionbox.width / 2;
        centerY = collisionbox.y + collisionbox.height / 2;
    }

    protected void checkInitialAltitude() {
        if (altitudeInitialized) return;
        altitudeInitialized = true;

        int groundY = getGroundY();
        if (groundY - this.y > 350) {
            this.y = groundY - 180;
            this.originY = this.y;
            syncCollisionBox();
            refreshCenter();
        }
    }

    protected int getGroundY() {
        try {
            if (gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps) {
                TileManager tm = ps.tmg;
                if (tm != null && tm.tile != null && tm.mapLayers != null) {
                    int realTileSize = tm.tilesize;
                    int col = (this.x + (this.width / 2)) / realTileSize;
                    if (col >= 0 && col < 50) {
                        int startRow = Math.max(0, Math.min(49, this.y / realTileSize));
                        for (int r = startRow; r < 50; r++) {
                            int tileId = tm.mapLayers[2][r][col];
                            if (tileId >= 0 && tileId < tm.tile.length && tm.tile[tileId] != null && tm.tile[tileId].collision) {
                                return r * realTileSize;
                            }
                        }
                    }
                }
            }
        } catch (Exception ignored) {}
        return closestGrounded();
    }

    @Override
    public void draw(Graphics g) {
        if (healthbar != null) healthbar.draw(g);
        if (currentstate == null) return;

        if (this.stats.flashcounter > 0 && this.stats.flashcounter % 2 != 0) {
            if (showcollisionbox) drawCollisionBox(g);
            if (showhitbox) drawHitBox(g);
            return;
        }

        BufferedImage frameToDraw = currentstate.getCurrentFrame();
        if (frameToDraw == null) return;

        int drawWidth = frameToDraw.getWidth() * scale;
        int drawHeight = frameToDraw.getHeight() * scale;
        int drawX = (this.x - gp.cameraX) + (currentstate.xOffset * scale) + spriteOffsetX;
        int drawY = (this.y - gp.cameraY) - drawHeight + (currentstate.yOffset * scale) + spriteOffsetY;

        if (facingleft) g.drawImage(frameToDraw, drawX + drawWidth, drawY, -drawWidth, drawHeight, null);
        else g.drawImage(frameToDraw, drawX, drawY, drawWidth, drawHeight, null);

        if (showcollisionbox) drawCollisionBox(g);
        if (showhitbox) drawHitBox(g);
    }

    public static class FlyIdleState extends IdleState {
        private final BufferedImage[] frames;
        private int frame, ticks;

        public FlyIdleState(FlyingEnemy enemy, BufferedImage[] frames) {
            super(enemy, frames.length > 0 ? frames : new BufferedImage[]{ new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB) });
            this.frames = frames;
        }

        @Override public void enter() { frame = 0; ticks = 0; }

        @Override
        public void update() {
            if (frames.length == 0) return;
            if (++ticks >= 5) {
                frame = (frame + 1) % frames.length;
                ticks = 0;
            }
        }

        @Override public BufferedImage getCurrentFrame() { return frames.length == 0 ? null : frames[frame]; }
    }

    public static class FlyAttackState extends State {
        private final FlyingEnemy enemy;
        private final BufferedImage[] frames;
        private int frame, ticks;
        private boolean hitThisCycle;
        private double lungeDirX = 0, lungeDirY = 0;

        public FlyAttackState(FlyingEnemy enemy, BufferedImage[] frames) {
            super(enemy);
            this.enemy = enemy;
            this.frames = frames;
            dmgmulti = 1.4f;
            knockbackintensity = 4;
            shakeintensity = 3;
            shaketime = 8;
        }

        @Override
        public void enter() {
            frame = 0; ticks = 0; hitThisCycle = false; hitbox = null;
            if (enemy.gp != null && enemy.attackSound >= 0) {
                enemy.gp.playSound(enemy.attackSound);
            }
            Playertest player = enemy.getPlayer();
            if (player != null && player.active) {
                enemy.facingleft = ((enemy.x + enemy.cbOffsetX) >= (player.x + 42));
                lungeDirX = enemy.facingleft ? -1.0 : 1.0;
                double dy = (player.y - 65) - (enemy.y - enemy.height / 2);
                lungeDirY = (Math.abs(dy) > 5) ? Math.signum(dy) * 0.5 : 0;
            } else {
                lungeDirX = enemy.facingleft ? -1.0 : 1.0;
                lungeDirY = 0;
            }
        }

        @Override public void exit() { hitbox = null; }

        @Override
        public void update() {
            if (frames.length == 0) { enemy.onAttackComplete(); return; }

            if (frame >= enemy.attackHitStart && frame <= enemy.attackHitEnd) {
                enemy.x += (int) Math.round(lungeDirX);
                enemy.y += (int) Math.round(lungeDirY);
                int hx = enemy.facingleft ? (enemy.x + 30) : (enemy.x + 95);
                hitbox = new Rectangle(hx, enemy.y - enemy.height + 10, 36, enemy.height - 20);
                if (!hitThisCycle) hitThisCycle = enemy.damagePlayer(hitbox);
            } else {
                hitbox = null;
            }

            if (++ticks >= enemy.attackFrameDelay) {
                ticks = 0;
                if (frame >= frames.length - 1) {
                    hitbox = null;
                    enemy.onAttackComplete();
                } else {
                    frame++;
                }
            }
        }

        @Override public BufferedImage getCurrentFrame() { return frames.length == 0 ? null : frames[frame]; }
    }

    public static class FrameState extends State {
        private final BufferedImage[] frames;
        private final int frameDelay;
        private final boolean loop;
        private final Runnable onComplete;
        private int frame, ticks;

        public FrameState(FlyingEnemy enemy, BufferedImage[] frames, int frameDelay, boolean loop, Runnable onComplete) {
            super(enemy);
            this.frames = frames;
            this.frameDelay = frameDelay;
            this.loop = loop;
            this.onComplete = onComplete;
        }

        @Override public void enter() { frame = 0; ticks = 0; }

        @Override
        public void update() {
            if (frames.length == 0) return;
            if (++ticks < frameDelay) return;
            ticks = 0;

            if (frame < frames.length - 1) {
                frame++;
            } else if (loop) {
                frame = 0;
            } else if (onComplete != null) {
                onComplete.run();
            }
        }

        @Override public BufferedImage getCurrentFrame() { return frames.length == 0 ? null : frames[frame]; }
    }
}