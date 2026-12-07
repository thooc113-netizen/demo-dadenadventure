package entities;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

import GameStates.PlayState;
import main.gamepanel;
import states.State;
import tiles.TileManager;

public class Enemy extends Entity {

    public enum EnemyTier {
        NORMAL,
        DEFECTIVE,
        ELITE,
        BOSS
    }

    public enum AIState {
        PATROL,
        CHASE,
        WINDUP,
        ATTACK,
        RECOVER
    }

    public EnemyTier tier = EnemyTier.NORMAL;
    public AIState aiState = AIState.PATROL;
    public boolean ishitted = false;

    public static Playertest p;
    public int tracingXdistant;
    public int tracingYdistant;

    // Patrol & Detection parameters
    public int patrolRadius = 200;
    public int aggroRadius = 480;
    public int leashRadius = 840;
    public int attackRange = 58;
    public int facingDeadzone = 12;

    // Timers (in ticks, 60 FPS)
    public int idleCounter = 0;
    public int attackCooldownMax = 30;
    protected int attackCooldownTimer = 0;
    public int windupDuration = 2;
    protected int windupTimer = 0;
    public int recoverDuration = 6;
    protected int recoverTimer = 0;
    public int loseTargetMaxTicks = 240;
    protected int loseTargetTimer = 0;

    protected int patrolMinX;
    protected int patrolMaxX;
    protected State pendingAttackState;

    public Enemy(gamepanel gp, int x, int y, int width, int height) {
        super(gp, x, y, width, height);
        this.abletotransition = false;
        this.patrolMinX = x - patrolRadius;
        this.patrolMaxX = x + patrolRadius;
        GetImageClass imageLoader = new GetImageClass();
        this.darkblist = new states.DarkBlist(this, imageLoader.loadNecroSwing(), imageLoader.loadDarkBlisterProjectile());
    }


    public static void fillBlankFrames(BufferedImage[] frames, String path) {
        if (frames == null || frames.length <= 1) return;
        String lower = (path == null) ? "" : path.toLowerCase();
        if (lower.contains("death") || lower.contains("dead") || lower.contains("breaking")) return;
        BufferedImage lastValid = null;
        for (int i = 0; i < frames.length; i++) {
            if (frames[i] != null && !isFrameBlank(frames[i])) {
                lastValid = frames[i];
                break;
            }
        }
        if (lastValid == null) return;
        for (int i = 0; i < frames.length; i++) {
            if (frames[i] == null || isFrameBlank(frames[i])) {
                frames[i] = lastValid;
            } else {
                lastValid = frames[i];
            }
        }
    }

    private static boolean isFrameBlank(BufferedImage img) {
        int w = img.getWidth();
        int h = img.getHeight();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                if (((img.getRGB(x, y) >>> 24) & 0xFF) > 0) return false;
            }
        }
        return true;
    }

    public static BufferedImage[] loadSheet(String path, int frameCount) {
        try (InputStream in = Enemy.class.getResourceAsStream(path)) {
            if (in == null) throw new IOException("Resource not found: " + path);
            BufferedImage sheet = ImageIO.read(in);
            int fw = sheet.getWidth() / frameCount;
            int fh = sheet.getHeight();
            BufferedImage[] frames = new BufferedImage[frameCount];
            for (int i = 0; i < frameCount; i++) {
                frames[i] = sheet.getSubimage(i * fw, 0, fw, fh);
            }
            fillBlankFrames(frames, path);
            return frames;
        } catch (Exception e) {
            e.printStackTrace();
            return new BufferedImage[0];
        }
    }

    public static BufferedImage[] safeFallback(BufferedImage[] frames, BufferedImage[] fallback) {
        if (frames != null && frames.length > 0) return frames;
        if (fallback != null && fallback.length > 0) return fallback;
        return new BufferedImage[] { new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB) };
    }

    protected Playertest getPlayer() {
        if (gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps) {
            p = ps.player;
            return ps.player;
        }
        return p;
    }

    protected boolean isCrowdControlled() {
        if (!ableToMove) return true;
        if (statusmng != null) {
            if (statusmng.stun != null && statusmng.stun.active) return true;
            if (statusmng.frozen != null && statusmng.frozen.active) return true;
            if (statusmng.sleep != null && statusmng.sleep.active) return true;
            if (statusmng.charm != null && statusmng.charm.active) return true;
            if (statusmng.sleep != null && statusmng.sleep.active) return true;
            if (statusmng.charm != null && statusmng.charm.active) return true;
        }
        return false;
    }

    @Override
    public void takeDamage(int damage, Entity attacker, boolean spark, boolean needvfx) {
        if (!active || stats.hp <= 0 || currentstate == deadstate) return;
        this.ishitted = true;
        super.takeDamage(damage, attacker, spark, needvfx);
        this.invinciblecounter = 6;
        if (stats.hp > 0 && currentstate == hitstate) {
            loseTargetTimer = loseTargetMaxTicks;
        }
    }

    @Override
    public void ableToMove() {
        if (isCrowdControlled()) return;
        if (currentstate == walkstate) {
            int step = facingleft ? -speed : speed;
            int targetX = this.x + step;
        
                this.x = checkHorizontalPrediction(targetX);
        
        }
    }


    @Override
    public void update() {
        super.update();
        if (!active || currentstate == deadstate) return;

        Playertest player = getPlayer();
        if (player != null) {
            tracingXdistant = this.centerX - player.centerX;
            tracingYdistant = this.centerY - player.centerY;
        }

        if (isCrowdControlled()) {
            if (currentstate != idlestate && currentstate != hitstate && currentstate != fallstate) {
                changeState(idlestate);
            }
            return;
        }

        if (attackCooldownTimer > 0) attackCooldownTimer--;

        if (currentstate == hitstate) {
            aiState = AIState.CHASE;
            return;
        }

        updateAI(player);
    }

    protected void updateAI(Playertest player) {
        if (!isGrounded()) return;

        boolean hasValidPlayer = (player != null && player.active && player.currentstate != player.deadstate);
        double dist = hasValidPlayer ? Math.hypot(tracingXdistant, tracingYdistant) : Double.MAX_VALUE;
        boolean canSeePlayer = hasValidPlayer && dist <= leashRadius && hasLineOfSight(player);

        switch (aiState) {
            case PATROL -> updatePatrol(player, hasValidPlayer, dist, canSeePlayer);
            case CHASE -> updateChase(player, hasValidPlayer, dist, canSeePlayer);
            case WINDUP -> updateWindup(player);
            case ATTACK -> updateAttack(player);
            case RECOVER -> updateRecover(player);
        }
    }

    protected void updatePatrol(Playertest player, boolean hasValidPlayer, double dist, boolean canSeePlayer) {
        if (hasValidPlayer && dist <= aggroRadius && canSeePlayer) {
            aiState = AIState.CHASE;
            loseTargetTimer = loseTargetMaxTicks;
            return;
        }
        patrol();
    }

    protected void updateChase(Playertest player, boolean hasValidPlayer, double dist, boolean canSeePlayer) {
        if (!hasValidPlayer || dist > leashRadius) {
            aiState = AIState.PATROL;
            changeState(idlestate);
            return;
        }
        if (canSeePlayer) {
            loseTargetTimer = loseTargetMaxTicks;
        } else if (--loseTargetTimer <= 0) {
            aiState = AIState.PATROL;
            changeState(idlestate);
            return;
        }
        chasePlayer(player);
    }

    protected void updateWindup(Playertest player) {
        if (currentstate != idlestate) changeState(idlestate);
        faceTargetWithDeadzone(player);
        if (--windupTimer <= 0) {
            aiState = AIState.ATTACK;
            State atk = (pendingAttackState != null) ? pendingAttackState
                : (enemyatkno1state != null ? enemyatkno1state : atkno1state);
            changeState(atk);
        }
    }

    protected void updateAttack(Playertest player) {
        if (!isAtkState(currentstate) && !(currentstate instanceof states.ActionState)) {
            attackCooldownTimer = attackCooldownMax;
            recoverTimer = recoverDuration;
            aiState = AIState.RECOVER;
            changeState(idlestate);
        }
    }

    protected void updateRecover(Playertest player) {
        if (currentstate != idlestate) changeState(idlestate);
        if (--recoverTimer <= 0) {
            aiState = AIState.CHASE;
        }
    }

    protected void chasePlayer(Playertest player) {
        if (player == null) return;
        faceTargetWithDeadzone(player);

        if (isPlayerInAttackRange(player) && attackCooldownTimer <= 0) {
            pendingAttackState = selectAttackState(player);
            windupTimer = windupDuration;
            aiState = AIState.WINDUP;
            changeState(idlestate);
            return;
        }

        int dx = player.centerX - this.centerX;
        if (Math.abs(dx) <= facingDeadzone) {
            changeState(idlestate);
            return;
        }

        int nextX = this.x + (facingleft ? -speed : speed);
        if (!isWallAhead(nextX)) {
            changeState(walkstate);
        } else {
            changeState(idlestate);
        }
    }

    protected State selectAttackState(Playertest player) {
        return (enemyatkno1state != null) ? enemyatkno1state : atkno1state;
    }

    protected boolean isPlayerInAttackRange(Playertest player) {
        if (player == null || player.collisionbox == null || this.collisionbox == null) return false;
        Rectangle expanded = new Rectangle(
            this.collisionbox.x - attackRange,
            this.collisionbox.y - 10,
            this.collisionbox.width + attackRange * 2,
            this.collisionbox.height + 20
        );
        return expanded.intersects(player.collisionbox);
    }

    protected void faceTargetWithDeadzone(Playertest player) {
        if (player == null) return;
        int dx = player.centerX - this.centerX;
        if (dx > facingDeadzone) facingleft = false;
        else if (dx < -facingDeadzone) facingleft = true;
    }

    @Override
    public void patrol() {
        if (isCrowdControlled() || !isGrounded()) return;

        if (idleCounter > 0) {
            idleCounter--;
            if (currentstate != idlestate) changeState(idlestate);
            if (idleCounter == 0) {
                facingleft = !facingleft;
                changeState(walkstate);
            }
            return;
        }

        boolean hitLeftBound = facingleft && this.x <= patrolMinX;
        boolean hitRightBound = !facingleft && this.x >= patrolMaxX;
        int nextX = this.x + (facingleft ? -speed : speed);

        if (hitLeftBound || hitRightBound || isWallAhead(nextX)) {
            idleCounter = 40 + (int) (Math.random() * 50);
            changeState(idlestate);
        } else if (currentstate != walkstate) {
            changeState(walkstate);
        }
    }


    protected boolean isWallAhead(int targetX) {
        try {
            if (gp == null || gp.smg == null || !(gp.smg.currentstate instanceof PlayState ps)) return false;
            TileManager tm = ps.tmg;
            if (tm == null || tm.tile == null || tm.mapLayers == null) return false;
            int ts = tm.tilesize;
            int topRow = Math.max(0, (this.y - this.height + 4) / ts);
            int bottomRow = Math.min(tm.maxWorldRow - 1, (this.y - 4) / ts);
            int col = (targetX < this.x) ? (targetX / ts) : ((targetX + this.width) / ts);
            if (col < 0 || col >= tm.maxWorldCol) return true;
            return tm.tile[tm.mapLayers[2][topRow][col]].collision
                || tm.tile[tm.mapLayers[2][bottomRow][col]].collision;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean hasLineOfSight(Entity target) {
        if (target == null) return false;
        try {
            if (gp == null || gp.smg == null || !(gp.smg.currentstate instanceof PlayState ps)) return true;
            TileManager tm = ps.tmg;
            if (tm == null || tm.tile == null || tm.mapLayers == null) return true;
            int ts = tm.tilesize;
            int x0 = this.centerX;
            int y0 = this.centerY;
            int x1 = target.centerX;
            int y1 = target.centerY;
            double dist = Math.hypot(x1 - x0, y1 - y0);
            int steps = Math.max(1, (int) (dist / (ts * 0.5)));
            for (int i = 1; i < steps; i++) {
                double t = (double) i / steps;
                int px = (int) (x0 + (x1 - x0) * t);
                int py = (int) (y0 + (y1 - y0) * t);
                int col = px / ts;
                int row = py / ts;
                if (col < 0 || col >= tm.maxWorldCol || row < 0 || row >= tm.maxWorldRow) return false;
                int tileId = tm.mapLayers[2][row][col];
                if (tileId >= 0 && tileId < tm.tile.length && tm.tile[tileId] != null && tm.tile[tileId].collision) {
                    return false;
                }
            }
        } catch (Exception ignored) {}
        return true;
    }

    @Override
    public boolean wantToMove() {
        return true;
    }

    public boolean isHeavyFinalHit() {
        if (currentstate == null) return false;
        if (currentstate instanceof states.EnemyAtkNo1State atk && atk.hitframes != null && atk.hitframes.length > 0) {
            int lastHit = -1;
            for (int i = atk.hitframes.length - 1; i >= 0; i--) {
                if (atk.hitframes[i]) {
                    lastHit = i;
                    break;
                }
            }
            if (lastHit >= 0 && atk.currentframe >= Math.max(0, lastHit - 1)) {
                return true;
            }
        }
        return currentstate.dmgmulti >= 1.30f;
    }

    public void applyOnHitStatusToPlayer(Playertest player) {
        if (player == null || player.statusmng == null || player.stats == null || player.stats.hp <= 0) return;
        if (this.tier == null || this.tier == EnemyTier.NORMAL) return;

        boolean heavyFinal = isHeavyFinalHit();
        StatusEffect.StatusManager sm = player.statusmng;

        if (this instanceof Golem) {
            if (sm.debuff != null) sm.trigger(sm.debuff, this, 180);
            if (heavyFinal && sm.stun != null) sm.trigger(sm.stun, this, 45);
        } else if (this instanceof TheEye) {
            if (sm.charm != null) sm.trigger(sm.charm, this, 150);
        } else if (this instanceof SkeletonShield) {
            if (sm.debuff != null) sm.trigger(sm.debuff, this, 180);
            if (heavyFinal && sm.stun != null) sm.trigger(sm.stun, this, 40);
        } else if (this instanceof ToxicMushroom) {
            if (sm.poison != null) sm.trigger(sm.poison, this, 240);
        } else if (this instanceof SpearKnight) {
            if (sm.curse != null) sm.trigger(sm.curse, this, 240);
            if (heavyFinal && sm.stun != null) sm.trigger(sm.stun, this, 45);
        } else if (this instanceof OrcBrute) {
            if (sm.debuff != null) sm.trigger(sm.debuff, this, 240);
            if (heavyFinal && sm.stun != null) sm.trigger(sm.stun, this, 55);
        } else if (this instanceof UndeadWarrior) {
            if (sm.curse != null) sm.trigger(sm.curse, this, 240);
            if (heavyFinal && sm.stun != null) sm.trigger(sm.stun, this, 45);
        } else if (this instanceof Wraith) {
            if (sm.curse != null) sm.trigger(sm.curse, this, 240);
            if (heavyFinal && sm.sleep != null) sm.trigger(sm.sleep, this, 90);
        } else if (this instanceof AshKnight) {
            if (sm.burn != null) sm.trigger(sm.burn, this, 240);
            if (heavyFinal && sm.stun != null) sm.trigger(sm.stun, this, 50);
        } else if (this instanceof BringerOfDeath) {
            if (sm.curse != null) sm.trigger(sm.curse, this, 300);
            if (sm.debuff != null) sm.trigger(sm.debuff, this, 240);
            if (heavyFinal && sm.stun != null) sm.trigger(sm.stun, this, 55);
        } else if (this instanceof Broco) {
            if (sm.poison != null) sm.trigger(sm.poison, this, 300);
            if (heavyFinal && sm.stun != null) sm.trigger(sm.stun, this, 60);
        } else if (this instanceof SilverWolf) {
            if (sm.frozen != null) sm.trigger(sm.frozen, this, 110);
            if (heavyFinal && sm.stun != null) sm.trigger(sm.stun, this, 55);
        } else if (this instanceof ShadowDemon) {
            if (sm.burn != null) sm.trigger(sm.burn, this, 300);
            if (sm.curse != null) sm.trigger(sm.curse, this, 240);
            if (heavyFinal && sm.stun != null) sm.trigger(sm.stun, this, 60);
        } else if (this instanceof Djuac2) {
            if (sm.curse != null) sm.trigger(sm.curse, this, 300);
            if (sm.burn != null) sm.trigger(sm.burn, this, 240);
            if (heavyFinal && sm.stun != null) sm.trigger(sm.stun, this, 60);
        } else {
            if (sm.debuff != null) sm.trigger(sm.debuff, this, 180);
            if (heavyFinal && sm.stun != null) sm.trigger(sm.stun, this, 45);
        }
    }

}
