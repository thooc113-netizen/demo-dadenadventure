package entities;

import main.gamepanel;
import states.ActionState;
import states.DeadState;
import states.FallState;
import states.HitState;
import states.IdleState;
import states.State;
import states.WalkState;

public class SporeMushroom extends Enemy {

    private final ActionState mainAtkState;

    public SporeMushroom(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        idlestate = new IdleState(this, imageLoader.loadSporeMushroomIdle());
        idlestate.slowness = 4;
        fallstate = new FallState(this, imageLoader.loadSporeMushroomIdle());
        walkstate = new WalkState(this, imageLoader.loadSporeMushroomMove());
        walkstate.slowness = 2;
        hitstate = new HitState(this, imageLoader.loadSporeMushroomHurt());
        hitstate.slowness = 2;
        deadstate = new DeadState(this, imageLoader.loadSporeMushroomDeath());
        deadstate.slowness = 3;

        mainAtkState = new ActionState(
            this, imageLoader.loadSporeMushroomAttack(),
            new int[] { 5, 6, 7, 8 }, null, 98, 16, 2.5, 1.05f
        )
        .onFrame(5, () -> { if (this.gp != null) this.gp.playSound(SoundURL.SPORE_MUSHROOM_ATK); });

        this.scale = 1.55;
        this.width = 76;
        this.height = 92;
        this.speed = 3;
        this.flip = true;
        this.fleshnotsolid = true;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.aggroRadius = 500;
        this.leashRadius = 860;
        this.attackRange = 36;
        this.windupDuration = 2;
        this.attackCooldownMax = 28;
        this.recoverDuration = 6;

        this.tier = EnemyTier.NORMAL;
        this.stats.level = level;
        this.stats.hitrange = 20;
        this.stats.initMonsterStats(level, 75, 16, 10, 1.0);

        changeState(idlestate);
    }

    @Override
    protected State selectAttackState(Playertest player) {
        return mainAtkState;
    }
}
