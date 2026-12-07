package entities;

import main.gamepanel;
import states.DeadState;
import states.EnemyAtkNo1State;
import states.FallState;
import states.HitState;
import states.IdleState;
import states.State;
import states.WalkState;

public class PoisonSkull extends Enemy {
    private int meleeRange = 155;

    public PoisonSkull(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        idlestate = new IdleState(this, imageLoader.loadPoisonSkullIdle());
        idlestate.slowness = 2;

        fallstate = new FallState(this, imageLoader.loadPoisonSkullIdle());

        walkstate = new WalkState(this, imageLoader.loadPoisonSkullWalk());
        walkstate.slowness = 2;

        hitstate = new HitState(this, imageLoader.loadPoisonSkullHurt());
        hitstate.slowness = 1;

        deadstate = new DeadState(this, imageLoader.loadPoisonSkullDeath());
        deadstate.slowness = 1;

        enemyatkno1state = new EnemyAtkNo1State(
        this,
        imageLoader.loadPoisonSkullAttack(),
        14, 22,
        195, 16,
        1.8, 1.25f
        );
        enemyatkno1state.knockbackintensity = 6;
        enemyatkno1state.shakeintensity = 4;
        enemyatkno1state.shaketime = 6;

        this.tier = EnemyTier.NORMAL;
        this.flip = false;
        this.scale = 1;
        this.width = 76;
        this.height = 86;
        this.speed = 4;
        this.fleshnotsolid = false;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.patrolRadius = 220;
        this.aggroRadius = 550;
        this.leashRadius = 900;
        this.attackRange = meleeRange;
        this.facingDeadzone = 14;
        this.windupDuration = 1;
        this.attackCooldownMax = 32;
        this.recoverDuration = 6;

        this.stats.level = level;
        this.stats.initMonsterStats(level, 130, 25, 22, 1.0);

        changeState(idlestate);
    }

    @Override
    protected boolean isPlayerInAttackRange(Playertest player) {
        if (player == null || player.collisionbox == null || this.collisionbox == null) return false;

        int dx = Math.abs(player.centerX - this.centerX);
        int dy = Math.abs(player.centerY - this.centerY);

        return dx <= meleeRange && dy <= 95;
    }

    @Override
    protected State selectAttackState(Playertest player) {
        return enemyatkno1state;
    }

    @Override
    protected void updateAttack(Playertest player) {
        if (!isAtkState(currentstate)) {
            attackCooldownTimer = attackCooldownMax;
            recoverTimer = recoverDuration;
            aiState = AIState.RECOVER;
            changeState(idlestate);
        }
    }

    private boolean atkSfxPlayed = false;

    @Override
    public void update() {
        super.update();
        if (!active || currentstate == null) return;
        if (currentstate == enemyatkno1state) {
            if (currentstate.currentframe == 13 && !atkSfxPlayed && gp != null) {
                gp.playSound(SoundURL.POISONSKULL_ATTACK);
                atkSfxPlayed = true;
            }
        } else {
            atkSfxPlayed = false;
        }
    }
}
