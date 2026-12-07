package entities;

import main.gamepanel;
import states.ActionState;
import states.DeadState;
import states.FallState;
import states.HitState;
import states.IdleState;
import states.State;
import states.WalkState;

public class UndeadWarrior extends Enemy {

    private final ActionState mainAtkState;

    public UndeadWarrior(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        idlestate = new IdleState(this, imageLoader.loadUndeadWarriorIdle());
        idlestate.slowness = 4;
        fallstate = new FallState(this, imageLoader.loadUndeadWarriorIdle());
        walkstate = new WalkState(this, imageLoader.loadUndeadWarriorWalk());
        walkstate.slowness = 2;
        hitstate = new HitState(this, imageLoader.loadUndeadWarriorIdle());
        hitstate.slowness = 2;
        deadstate = new DeadState(this, imageLoader.loadUndeadWarriorDeath());
        deadstate.slowness = 3;

        mainAtkState = new ActionState(
            this, imageLoader.loadUndeadWarriorAttack(),
            new int[] { 18, 19, 20, 21, 34, 35, 36 }, null, 160, 24, 1.8, 1.25f
        )
        .onFrame(18, () -> { if (this.gp != null) this.gp.playSound(SoundURL.UNDEAD_WARRIOR_ATK); })
        .onFrame(34, () -> { if (this.gp != null) this.gp.playSound(SoundURL.UNDEAD_WARRIOR_ATK); });

        this.scale = 1.75;
        this.width = 88;
        this.height = 148;
        this.speed = 3;
        this.flip = true;
        this.fleshnotsolid = false;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.aggroRadius = 500;
        this.leashRadius = 860;
        this.attackRange = 84;
        this.windupDuration = 2;
        this.attackCooldownMax = 28;
        this.recoverDuration = 6;

        this.tier = EnemyTier.ELITE;
        this.stats.level = level;
        this.stats.hitrange = 20;
        this.stats.initMonsterStats(level, 190, 25, 30, 1.0);

        changeState(idlestate);
    }

    @Override
    protected State selectAttackState(Playertest player) {
        return mainAtkState;
    }
}
