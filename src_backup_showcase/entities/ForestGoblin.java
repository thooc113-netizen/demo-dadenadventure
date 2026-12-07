package entities;

import main.gamepanel;
import states.ActionState;
import states.DeadState;
import states.FallState;
import states.HitState;
import states.IdleState;
import states.State;
import states.WalkState;

public class ForestGoblin extends Enemy {

    private final ActionState mainAtkState;

    public ForestGoblin(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        idlestate = new IdleState(this, imageLoader.loadForestGoblinIdle());
        idlestate.slowness = 4;
        fallstate = new FallState(this, imageLoader.loadForestGoblinIdle());
        walkstate = new WalkState(this, imageLoader.loadForestGoblinRun());
        walkstate.slowness = 2;
        hitstate = new HitState(this, imageLoader.loadForestGoblinTakeHit());
        hitstate.slowness = 2;
        deadstate = new DeadState(this, imageLoader.loadForestGoblinDeath());
        deadstate.slowness = 3;

        mainAtkState = new ActionState(
            this, imageLoader.loadForestGoblinAttack(),
            new int[] { 7, 8, 9, 10, 11 }, null, 115, 10, 2.2, 1.05f
        )
        .onFrame(7, () -> { if (this.gp != null) this.gp.playSound(SoundURL.GOBLIN_DAGGER_ATK); });

        this.scale = 1.45;
        this.width = 66;
        this.height = 108;
        this.speed = 4;
        this.flip = true;
        this.fleshnotsolid = true;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.aggroRadius = 500;
        this.leashRadius = 860;
        this.attackRange = 58;
        this.windupDuration = 2;
        this.attackCooldownMax = 28;
        this.recoverDuration = 6;

        this.tier = EnemyTier.NORMAL;
        this.stats.level = level;
        this.stats.hitrange = 20;
        this.stats.initMonsterStats(level, 85, 18, 10, 1.0);

        changeState(idlestate);
    }

    @Override
    protected State selectAttackState(Playertest player) {
        return mainAtkState;
    }
}
