package entities;

import GameStates.PlayState;
import java.awt.image.BufferedImage;
import main.gamepanel;
import states.DeadState;
import states.EnemyAtkNo1State;
import states.FallState;
import states.HitState;
import states.IdleState;
import states.State;
import states.WalkState;

public class Golem extends Enemy {
    public enum GolemAtkState {
        EARTH_SLAM
    }

    private GolemAtkState currentAtk = GolemAtkState.EARTH_SLAM;
    private final BufferedImage[] groundSmokeFrames;
    private int lastWalkSmokeFrame = -1;
    private boolean atkSmokeSpawned = false;
    private boolean atkSfxPlayed = false;
    private boolean deathSmokeSpawned = false;

    public Golem(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        idlestate = new IdleState(this, imageLoader.loadGolemIdle());
        idlestate.slowness = 6;
        fallstate = new FallState(this, imageLoader.loadGolemIdle());
        walkstate = new WalkState(this, imageLoader.loadGolemWalk());
        walkstate.slowness = 6;
        hitstate = new HitState(this, imageLoader.loadGolemHurt());
        deadstate = new DeadState(this, imageLoader.loadGolemDeath());
        deadstate.slowness = 6;
        float[] golemPhaseDmg = new float[15];
        golemPhaseDmg[6] = golemPhaseDmg[7] = golemPhaseDmg[8] = 0.95f;
        golemPhaseDmg[10] = golemPhaseDmg[11] = golemPhaseDmg[12] = 1.45f;
        enemyatkno1state = new EnemyAtkNo1State(
        this,
        imageLoader.loadGolemAttack(),
        new int[] { 6, 7, 8, 10, 11, 12 },
        golemPhaseDmg,
        185, 24,
        3.0, 1.15f
        );
        enemyatkno1state.knockbackintensity = 10;
        enemyatkno1state.shakeintensity = 7;
        enemyatkno1state.shaketime = 8;

        this.groundSmokeFrames = imageLoader.loadSmoke2Platformer();

        this.tier = EnemyTier.DEFECTIVE;
        this.scale = 2;
        this.width = 110;
        this.height = 170;
        this.speed = 3;
        this.fleshnotsolid = false;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.aggroRadius = 540;
        this.leashRadius = 900;
        this.attackRange = 105;
        this.windupDuration = 3;
        this.attackCooldownMax = 38;
        this.recoverDuration = 8;

        this.stats.level = level;
        this.stats.initMonsterStats(level, 220, 28, 45, 0.85);

        changeState(idlestate);
    }

    @Override
    public void update() {
        super.update();
        if (!active || currentstate == null) return;

        if (currentstate == walkstate && isGrounded()) {
            int f = currentstate.currentframe;
            if ((f == 4 || f == 12) && f != lastWalkSmokeFrame) {
                lastWalkSmokeFrame = f;
                spawnGroundSmoke(this.centerX + (facingleft? -70 : 70) , this.y - 12, 1.6, 5);
                if (gp != null) gp.playSound(SoundURL.GOLEM_STEP);
            } else if (f != 4 && f != 12) {
                lastWalkSmokeFrame = -1;
            }
        } else {
            lastWalkSmokeFrame = -1;
        }

        if (currentstate == enemyatkno1state) {
            if (currentstate.currentframe == 5 && !atkSfxPlayed && gp != null) {
                gp.playSound(SoundURL.GOLEM_ATK);
                atkSfxPlayed = true;
            }
        } else {
            atkSfxPlayed = false;
        }

        if (currentstate == deadstate) {
            if (currentstate.currentframe == 9 && !deathSmokeSpawned) {
                deathSmokeSpawned = true;
                spawnGroundSmoke(this.centerX, this.y - 24, 0.8, 5);
            }
        } else {
            deathSmokeSpawned = false;
        }
    }

    private void spawnGroundSmoke(int wx, int wy, double vfxScale, int speed) {
        if (groundSmokeFrames == null || groundSmokeFrames.length == 0 || groundSmokeFrames[0] == null) return;
        if (gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps) {
            VFXDraw smoke = new VFXDraw(0, 0, wx, wy, groundSmokeFrames, this, gp);
            smoke.vfxscale = vfxScale;
            smoke.speed = speed;
            smoke.enterfacingleft = this.facingleft;
            ps.vfxlist.add(smoke);
        }
    }

    @Override
    protected State selectAttackState(Playertest player) {
        currentAtk = GolemAtkState.EARTH_SLAM;
        return enemyatkno1state;
    }

    @Override
    protected void updateAttack(Playertest player) {
        switch (currentAtk) {
            case EARTH_SLAM -> {
                if (currentstate != enemyatkno1state) {
                    attackCooldownTimer = attackCooldownMax;
                    recoverTimer = recoverDuration;
                    aiState = AIState.RECOVER;
                    changeState(idlestate);
                }
            }
        }
    }
}
