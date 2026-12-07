package entities;

import main.gamepanel;
import states.DeadState;
import states.EnemyAtkNo1State;
import states.FallState;
import states.HitState;
import states.IdleState;
import states.State;
import states.WalkState;

public class Slime extends Enemy {
    public enum SlimeAtkState {
        LUNGE_BITE
    }

    private SlimeAtkState currentAtk = SlimeAtkState.LUNGE_BITE;

    public Slime(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        idlestate = new IdleState(this, imageLoader.loadSlimeIdle());
        fallstate = new FallState(this, imageLoader.loadSlimeIdle());
        walkstate = new WalkState(this, imageLoader.loadSlimeRun());
        hitstate = new HitState(this, imageLoader.loadSlimeHurt());
        deadstate = new DeadState(this, imageLoader.loadSlimeDeath());
        enemyatkno1state = new EnemyAtkNo1State(
        this,
        imageLoader.loadSlimeAttack(),
        new int[] { 5, 6, 7, 8 },
        null,
        115, 12,
        2.8, 1.15f
        );
        enemyatkno1state.knockbackintensity = 6;

        this.scale = 3.5;
        this.width = 80;
        this.height = 64;
        this.speed = 4;
        this.fleshnotsolid = true;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.aggroRadius = 460;
        this.leashRadius = 800;
        this.attackRange = 50;
        this.windupDuration = 2;
        this.attackCooldownMax = 30;
        this.recoverDuration = 6;

        this.tier = EnemyTier.NORMAL;
        this.stats.level = level;
        this.stats.initMonsterStats(level, 85, 16, 12, 1.0);

        changeState(idlestate);
    }

    @Override
    protected State selectAttackState(Playertest player) {
        currentAtk = SlimeAtkState.LUNGE_BITE;
        return enemyatkno1state;
    }

    @Override
    protected void updateAttack(Playertest player) {
        switch (currentAtk) {
            case LUNGE_BITE -> {
                if (currentstate != enemyatkno1state) {
                    attackCooldownTimer = attackCooldownMax;
                    recoverTimer = recoverDuration;
                    aiState = AIState.RECOVER;
                    changeState(idlestate);
                }
            }
        }
    }

    @Override
    public void ableToMove() {
        if (isCrowdControlled()) return;
        if (currentstate == walkstate) {
            int frame = currentstate.currentframe;
            if (frame >= 1 && frame <= 4) {
                int hopSpeed = (frame == 2 || frame == 3) ? (speed + 1) : speed;
                int step = facingleft ? -hopSpeed : hopSpeed;
                int targetX = this.x + step;
                this.x = checkHorizontalPrediction(targetX);
            }
        }
    }

    private boolean atkSfxPlayed = false;
    private int lastWalkSfxFrame = -1;

    @Override
    public void update() {
        super.update();
        if (!active || currentstate == null) return;
        if (currentstate == enemyatkno1state) {
            if (currentstate.currentframe == 4 && !atkSfxPlayed && gp != null) {
                gp.playSound(SoundURL.SLIME_ATTACK);
                atkSfxPlayed = true;
            }
        } else {
            atkSfxPlayed = false;
        }
        if (currentstate == walkstate && isGrounded()) {
            int f = currentstate.currentframe;
            if (f == 2 && f != lastWalkSfxFrame && gp != null) {
                gp.playSound(SoundURL.SLIME_MOVE);
                lastWalkSfxFrame = f;
            } else if (f != 2) {
                lastWalkSfxFrame = -1;
            }
        } else {
            lastWalkSfxFrame = -1;
        }
    }
}
