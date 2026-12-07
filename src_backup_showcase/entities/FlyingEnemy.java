package entities;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import GameStates.PlayState;
import main.gamepanel;
import states.IdleState;
import states.State;
import tiles.TileManager;

public abstract class FlyingEnemy extends Enemy {
    public enum FlyingState {
        FLYING, CHASE, ATTACKING, HURT, FLY_TO_FALL, FALLING, DEAD
    }

    public FlyingState currentStateEnum = FlyingState.FLYING;

    public State flyState;
    public State attackState;
    public State flyToFallState;
    public State fallingState;

    public int aggroRange = 300;
    public int leashRange = 520;
    public int patrolSwitchTicks = 110;
    public double patrolSinAmp = 20.0;
    public double patrolSinFreq = 0.04;
    public float gravityAcc = 0.55f;
    public float maxFallSpeed = 18f;

    public int cbOffsetX = 82;
    public int cbOffsetY = 95;
    public int attackHitStart = 4;
    public int attackHitEnd = 7;
    public int attackFrameDelay = 4;

    protected int patrolTicks = 0;
    protected int patrolDir = 1;
    protected double sinAngle = 0.0;
    protected int originY;
    protected boolean altitudeInitialized = false;
    protected float fallVelocity = 0f;
    protected double hoverAngle = 0.0;

    public FlyingEnemy(gamepanel gp, int x, int y, int width, int height) {
        super(gp, x, y, width, height);
        this.originY = y;
        this.attackCooldownMax = 32;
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

    public boolean isDying() {
        return currentStateEnum == FlyingState.FLY_TO_FALL
        || currentStateEnum == FlyingState.FALLING
        || currentStateEnum == FlyingState.DEAD;
    }

    @Override
    public void takeDamage(int damage, Entity attacker, boolean spark, boolean needvfx) {
        if (!active || stats.hp <= 0 || attacker == null || isDying()) return;
        super.takeDamage(damage, attacker, spark, needvfx);

        if (stats.hp <= 0) {
            transitionState(FlyingState.FLY_TO_FALL);
        } else {
            currentStateEnum = FlyingState.HURT;
            loseTargetTimer = loseTargetMaxTicks;
        }
    }

    @Override
    public void update() {
        if (!active || currentstate == null) return;

        if (stats.hp <= 0 && !isDying()) {
            transitionState(FlyingState.FLY_TO_FALL);
        }
        if (currentstate == deadstate && currentStateEnum != FlyingState.DEAD) {
            currentStateEnum = FlyingState.DEAD;
        }

        stats.updateRegen();
        if (invinciblecounter > 0) invinciblecounter--;
        if (hitFlashTimer > 0) hitFlashTimer--;
        if (stats.flashcounter > 0) stats.flashcounter--;

        checkInitialAltitude();
        applyFlyingKnockback();

        switch (currentStateEnum) {
            case FLY_TO_FALL, DEAD -> currentstate.update();
            case FALLING -> updateFalling();
            case HURT -> {
                currentstate.update();
                if (currentstate != hitstate) currentStateEnum = FlyingState.FLYING;
            }
            default -> {
                if (!isCrowdControlled()) {
                    updateFlyingAI();
                } else {
                    currentstate.update();
                }
            }
        }

        syncCollisionBox();
        refreshCenter();
        if (statusmng != null) statusmng.update();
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

    protected void updateFlyingAI() {
        if (attackCooldownTimer > 0) attackCooldownTimer--;
        if (currentStateEnum == FlyingState.ATTACKING) {
            currentstate.update();
            return;
        }

        Playertest player = getPlayer();
        if (player != null && player.active && player.currentstate != player.deadstate && player.collisionbox != null) {
            int plrCenterX = player.collisionbox.x + player.collisionbox.width / 2;
            int plrCenterY = player.collisionbox.y + player.collisionbox.height / 2;
            int myCenterX = this.collisionbox.x + this.collisionbox.width / 2;
            int myCenterY = this.collisionbox.y + this.collisionbox.height / 2;

            double distToPlayer = Math.hypot(plrCenterX - myCenterX, plrCenterY - myCenterY);
            boolean canSee = (distToPlayer <= leashRange) && hasLineOfSight(player);

            boolean engaged = (currentStateEnum == FlyingState.CHASE && distToPlayer <= leashRange && (canSee || loseTargetTimer > 0))
            || (distToPlayer <= aggroRange && canSee);

            if (engaged) {
                if (canSee) loseTargetTimer = loseTargetMaxTicks;
                else loseTargetTimer--;

                boolean isLeftOfPlayer = (myCenterX < plrCenterX);
                if (Math.abs(plrCenterX - myCenterX) > facingDeadzone) {
                    facingleft = !isLeftOfPlayer;
                }

                double horizontalGap = isLeftOfPlayer
                ? (player.collisionbox.x - (this.collisionbox.x + this.collisionbox.width))
                : (this.collisionbox.x - (player.collisionbox.x + player.collisionbox.width));
                double deltaY = Math.abs(plrCenterY - myCenterY);

                if (horizontalGap <= 38 && horizontalGap >= -28 && deltaY <= 60 && attackCooldownTimer <= 0) {
                    transitionState(FlyingState.ATTACKING);
                    currentstate.update();
                    return;
                }

                if (currentStateEnum != FlyingState.CHASE) transitionState(FlyingState.CHASE);

                if (attackCooldownTimer > 0) {
                    hoverAngle += 0.07;
                    double hoverOffsetX = (isLeftOfPlayer ? -105 : 105) + Math.cos(hoverAngle) * 24;
                    double hoverOffsetY = -55 + Math.sin(hoverAngle * 1.5) * 18;
                    moveTowardsWorldPoint(plrCenterX + hoverOffsetX, plrCenterY + hoverOffsetY, Math.max(1, speed));
                } else {
                    double targetCenterX = isLeftOfPlayer
                    ? (player.collisionbox.x - this.collisionbox.width * 0.45)
                    : (player.collisionbox.x + player.collisionbox.width + this.collisionbox.width * 0.45);
                    moveTowardsWorldPoint(targetCenterX, plrCenterY, speed);
                }
            } else {
                patrol();
            }
        } else {
            patrol();
        }

        currentstate.update();
    }

    protected void moveTowardsWorldPoint(double targetCenterX, double targetCenterY, int moveSpeed) {
        int myCenterX = this.collisionbox.x + this.collisionbox.width / 2;
        int myCenterY = this.collisionbox.y + this.collisionbox.height / 2;
        double dx = targetCenterX - myCenterX;
        double dy = targetCenterY - myCenterY;
        double dist = Math.hypot(dx, dy);
        if (dist <= 2) return;

        int stepX = (int) Math.round((dx / dist) * moveSpeed);
        int stepY = (int) Math.round((dy / dist) * moveSpeed);
        moveWithTileCollision(stepX, stepY);
    }

    protected void moveWithTileCollision(int stepX, int stepY) {
        syncCollisionBox();
        if (stepX != 0) {
            if (!isBoxCollidingWithMap(collisionbox.x + stepX, collisionbox.y, collisionbox.width, collisionbox.height)) {
                this.x += stepX;
            } else {
                int dirX = Integer.signum(stepX);
                for (int i = 0; i < Math.abs(stepX); i++) {
                    if (!isBoxCollidingWithMap(collisionbox.x + dirX, collisionbox.y, collisionbox.width, collisionbox.height)) {
                        this.x += dirX;
                        collisionbox.x += dirX;
                    } else {
                        break;
                    }
                }
            }
            syncCollisionBox();
        }
        if (stepY != 0) {
            if (!isBoxCollidingWithMap(collisionbox.x, collisionbox.y + stepY, collisionbox.width, collisionbox.height)) {
                this.y += stepY;
            } else {
                int dirY = Integer.signum(stepY);
                for (int i = 0; i < Math.abs(stepY); i++) {
                    if (!isBoxCollidingWithMap(collisionbox.x, collisionbox.y + dirY, collisionbox.width, collisionbox.height)) {
                        this.y += dirY;
                        collisionbox.y += dirY;
                    } else {
                        break;
                    }
                }
            }
            syncCollisionBox();
        }
    }

    protected boolean isBoxCollidingWithMap(int bx, int by, int bw, int bh) {
        try {
            if (bw <= 0 || bh <= 0) return false;
            if (gp == null || gp.smg == null || !(gp.smg.currentstate instanceof PlayState ps)) return false;
            TileManager tm = ps.tmg;
            if (tm == null || tm.tile == null || tm.mapLayers == null) return false;
            int ts = tm.tilesize;
            if (ts <= 0) return false;

            if (bx < 0 || by < 0 || bx + bw > tm.maxWorldCol * ts || by + bh > tm.maxWorldRow * ts) {
                return true;
            }

            int leftCol = Math.max(0, bx / ts);
            int rightCol = Math.min(tm.maxWorldCol - 1, (bx + bw - 1) / ts);
            int topRow = Math.max(0, by / ts);
            int bottomRow = Math.min(tm.maxWorldRow - 1, (by + bh - 1) / ts);
            for (int r = topRow; r <= bottomRow; r++) {
                for (int c = leftCol; c <= rightCol; c++) {
                    int tileId = tm.mapLayers[2][r][c];
                    if (tileId >= 0 && tileId < tm.tile.length && tm.tile[tileId] != null && tm.tile[tileId].collision) {
                        return true;
                    }
                }
            }
        } catch (Exception ignored) {}
        return false;
    }

    @Override
    public void patrol() {
        if (currentStateEnum != FlyingState.FLYING) {
            originY = this.y;
            transitionState(FlyingState.FLYING);
        }

        int stepX = speed * patrolDir;
        if (isBoxCollidingWithMap(collisionbox.x + stepX, collisionbox.y, collisionbox.width, collisionbox.height)) {
            patrolDir *= -1;
            patrolTicks = 0;
        } else {
            this.x += stepX;
        }
        facingleft = patrolDir < 0;

        sinAngle += patrolSinFreq;
        int desiredY = (int) (originY + Math.sin(sinAngle) * patrolSinAmp);
        int stepY = desiredY - this.y;
        if (!isBoxCollidingWithMap(collisionbox.x, collisionbox.y + stepY, collisionbox.width, collisionbox.height)) {
            this.y = desiredY;
        }

        patrolTicks++;
        if (patrolTicks >= patrolSwitchTicks) {
            patrolDir *= -1;
            patrolTicks = 0;
        }
    }

    public void onAttackComplete() {
        attackCooldownTimer = attackCooldownMax;
        int recoilX = facingleft ? 14 : -14;
        moveWithTileCollision(recoilX, -6);
        transitionState(FlyingState.CHASE);
    }

    protected void applyFlyingKnockback() {
        if (knockbackVelocity != 0) {
            moveWithTileCollision(knockbackVelocity, 0);
            if (knockbackVelocity > 0) knockbackVelocity--;
            else knockbackVelocity++;
        }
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
                    int col = Math.max(0, Math.min(tm.maxWorldCol - 1, (this.x + cbOffsetX) / realTileSize));
                    int startRow = Math.max(0, Math.min(tm.maxWorldRow - 1, this.y / realTileSize));
                    for (int r = startRow; r < tm.maxWorldRow; r++) {
                        int tileId = tm.mapLayers[2][r][col];
                        if (tileId >= 0 && tileId < tm.tile.length && tm.tile[tileId] != null && tm.tile[tileId].collision) {
                            return r * realTileSize;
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

        int drawWidth = (int) Math.round(frameToDraw.getWidth() * scale);
        int drawHeight = (int) Math.round(frameToDraw.getHeight() * scale);
        int footX = this.centerX - gp.cameraX;
        boolean drawUnflipped = flip ? !facingleft : facingleft;
        int dir = drawUnflipped ? 1 : -1;
        int drawX = footX - drawWidth / 2 + dir * ((int) Math.round(currentstate.xOffset * scale) + spriteOffsetX);
        int drawY = (this.y - gp.cameraY) - drawHeight + (int) Math.round(currentstate.yOffset * scale) + spriteOffsetY;

        if (drawUnflipped) g.drawImage(frameToDraw, drawX, drawY, drawWidth, drawHeight, null);
        else g.drawImage(frameToDraw, drawX + drawWidth, drawY, -drawWidth, drawHeight, null);

        if (statusmng != null) statusmng.draw(g);
        if (showcollisionbox) drawCollisionBox(g);
        if (showhitbox) drawHitBox(g);
    }

    public static class FlyIdleState extends IdleState {
        private final BufferedImage[] frames;
        private int frame, ticks;

        public FlyIdleState(FlyingEnemy enemy, BufferedImage[] frames) {
            super(enemy, frames.length > 0 ? frames : new BufferedImage[] { new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB) });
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
            frame = 0;
            ticks = 0;
            hitbox = null;
            enemy.hitlist.clear();
            Playertest player = enemy.getPlayer();
            if (player != null && player.active && player.collisionbox != null) {
                int plrCenterX = player.collisionbox.x + player.collisionbox.width / 2;
                int plrCenterY = player.collisionbox.y + player.collisionbox.height / 2;
                int myCenterX = enemy.collisionbox.x + enemy.collisionbox.width / 2;
                int myCenterY = enemy.collisionbox.y + enemy.collisionbox.height / 2;
                enemy.facingleft = (myCenterX >= plrCenterX);
                lungeDirX = enemy.facingleft ? -1.5 : 1.5;
                double dy = plrCenterY - myCenterY;
                lungeDirY = (Math.abs(dy) > 5) ? Math.signum(dy) * 0.6 : 0;
            } else {
                lungeDirX = enemy.facingleft ? -1.5 : 1.5;
                lungeDirY = 0;
            }
        }

        @Override public void exit() { hitbox = null; }

        @Override
        public void update() {
            if (frames.length == 0) { enemy.onAttackComplete(); return; }

            if (frame >= enemy.attackHitStart && frame <= enemy.attackHitEnd) {
                enemy.moveWithTileCollision((int) Math.round(lungeDirX), (int) Math.round(lungeDirY));
                int hx = enemy.facingleft
                ? (enemy.collisionbox.x - 32)
                : (enemy.collisionbox.x + enemy.collisionbox.width - 24);
                hitbox = new Rectangle(hx, enemy.collisionbox.y + 4, 56, Math.max(36, enemy.collisionbox.height - 8));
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
