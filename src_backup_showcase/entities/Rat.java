package entities;

import main.gamepanel;
import states.DeadState;
import states.EnemyAtkNo1State;
import states.FallState;
import states.HitState;
import states.IdleState;
import states.State;
import states.WalkState;

public class Rat extends Enemy {
    public enum RatAtkState {
        BITE
    }

    private RatAtkState currentAtk = RatAtkState.BITE;

    public Rat(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        idlestate = new IdleState(this, imageLoader.loadRatIdle());
        fallstate = new FallState(this, imageLoader.loadRatIdle());
        walkstate = new WalkState(this, imageLoader.loadRatRun());
        hitstate = new HitState(this, imageLoader.loadRatHurt());
        deadstate = new DeadState(this, imageLoader.loadRatDeath());
        enemyatkno1state = new EnemyAtkNo1State(
        this,
        imageLoader.loadRatAttackBite(),
        new int[] { 7, 8, 9, 10 },
        null,
        98, 8,
        4.0, 1.0f
        );

        this.scale = 3;
        this.width = 110;
        this.height = 60;
        this.speed = 4;
        this.flip = true;
        this.fleshnotsolid = true;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.aggroRadius = 480;
        this.leashRadius = 820;
        this.attackRange = 22;
        this.windupDuration = 2;
        this.attackCooldownMax = 26;
        this.recoverDuration = 5;

        this.tier = EnemyTier.NORMAL;
        this.stats.level = level;
        this.stats.hitrange = 15;
        this.stats.initMonsterStats(level, 65, 14, 8, 1.0);

        changeState(idlestate);
    }

    @Override
    protected State selectAttackState(Playertest player) {
        currentAtk = RatAtkState.BITE;
        return enemyatkno1state;
    }

    @Override
    protected void updateAttack(Playertest player) {
        switch (currentAtk) {
            case BITE -> {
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
            if (currentstate.currentframe == 6 && !atkSfxPlayed && gp != null) {
                gp.playSound(SoundURL.RAT_ATTACK);
                atkSfxPlayed = true;
            }
        } else {
            atkSfxPlayed = false;
        }
    }
}
