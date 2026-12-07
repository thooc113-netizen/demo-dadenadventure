package entities;

import main.gamepanel;
import states.ActionState;
import states.DeadState;
import states.FallState;
import states.HitState;
import states.IdleState;
import states.State;
import states.WalkState;

public class ToxicMushroom extends Enemy {

    private final ActionState mainAtkState;

    public ToxicMushroom(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        idlestate = new IdleState(this, imageLoader.loadToxicMushroomIdle());
        idlestate.slowness = 4;
        fallstate = new FallState(this, imageLoader.loadToxicMushroomIdle());
        walkstate = new WalkState(this, imageLoader.loadToxicMushroomRun());
        walkstate.slowness = 2;
        hitstate = new HitState(this, imageLoader.loadToxicMushroomTakeHit());
        hitstate.slowness = 2;
        deadstate = new DeadState(this, imageLoader.loadToxicMushroomDeath());
        deadstate.slowness = 3;

        mainAtkState = new ActionState(
            this, imageLoader.loadToxicMushroomAttack(),
            new int[] { 8, 9, 10, 11 }, null, 104, 16, 2.4, 1.1f
        )
        .onFrame(8, () -> { if (this.gp != null) this.gp.playSound(SoundURL.SPORE_MUSHROOM_ATK); });

        this.scale = 1.25;
        this.width = 60;
        this.height = 96;
        this.speed = 3;
        this.flip = true;
        this.fleshnotsolid = true;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.aggroRadius = 500;
        this.leashRadius = 860;
        this.attackRange = 48;
        this.windupDuration = 2;
        this.attackCooldownMax = 28;
        this.recoverDuration = 6;

        this.tier = EnemyTier.DEFECTIVE;
        this.stats.level = level;
        this.stats.hitrange = 20;
        this.stats.initMonsterStats(level, 95, 19, 12, 1.0);

        changeState(idlestate);
    }

    @Override
    protected State selectAttackState(Playertest player) {
        return mainAtkState;
    }
}
