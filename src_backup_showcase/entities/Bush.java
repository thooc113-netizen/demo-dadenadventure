package entities;

import main.gamepanel;
import states.DeadState;
import states.EnemyAtkNo1State;
import states.FallState;
import states.HitState;
import states.IdleState;
import states.State;
import states.WalkState;

public class Bush extends Enemy {
    public enum BushAtkState {
        BRANCH_WHIP
    }

    private BushAtkState currentAtk = BushAtkState.BRANCH_WHIP;

    public Bush(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        idlestate = new IdleState(this, imageLoader.loadBushIdle());
        fallstate = new FallState(this, imageLoader.loadBushIdle());
        walkstate = new WalkState(this, imageLoader.loadBushRun());
        hitstate = new HitState(this, imageLoader.loadBushHurt());
        deadstate = new DeadState(this, imageLoader.loadBushDeath());
        enemyatkno1state = new EnemyAtkNo1State(
        this,
        imageLoader.loadBushAttack(),
        new int[] { 5, 6, 7, 8, 9, 10, 11 },
        null,
        132, 16,
        2.6, 1.25f
        );
        enemyatkno1state.knockbackintensity = 7;

        this.scale = 3;
        this.width = 90;
        this.height = 66;
        this.speed = 4;
        this.fleshnotsolid = true;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.aggroRadius = 460;
        this.leashRadius = 800;
        this.attackRange = 60;
        this.windupDuration = 2;
        this.attackCooldownMax = 28;
        this.recoverDuration = 6;

        this.tier = EnemyTier.NORMAL;
        this.stats.level = level;
        this.stats.initMonsterStats(level, 105, 19, 16, 1.0);

        changeState(idlestate);
    }

    @Override
    protected State selectAttackState(Playertest player) {
        currentAtk = BushAtkState.BRANCH_WHIP;
        return enemyatkno1state;
    }

    @Override
    protected void updateAttack(Playertest player) {
        switch (currentAtk) {
            case BRANCH_WHIP -> {
                if (currentstate != enemyatkno1state) {
                    attackCooldownTimer = attackCooldownMax;
                    recoverTimer = recoverDuration;
                    aiState = AIState.RECOVER;
                    changeState(idlestate);
                }
            }
        }
    }

    private boolean atkSfxPlayed = false;

    @Override
    public void update() {
        super.update();
        if (!active || currentstate == null) return;
        if (currentstate == enemyatkno1state) {
            if (currentstate.currentframe == 4 && !atkSfxPlayed && gp != null) {
                gp.playSound(SoundURL.BUSH_ATTACK);
                atkSfxPlayed = true;
            }
        } else {
            atkSfxPlayed = false;
        }
    }
}
