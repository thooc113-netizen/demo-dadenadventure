package entities;

import main.gamepanel;
import states.ActionState;
import states.DeadState;
import states.FallState;
import states.HitState;
import states.IdleState;
import states.State;
import states.WalkState;

public class GoblinDagger extends Enemy {

    private final ActionState mainAtkState;

    public GoblinDagger(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        idlestate = new IdleState(this, imageLoader.loadGoblinDaggerIdle());
        idlestate.slowness = 4;
        fallstate = new FallState(this, imageLoader.loadGoblinDaggerIdle());
        walkstate = new WalkState(this, imageLoader.loadGoblinDaggerRun());
        walkstate.slowness = 2;
        hitstate = new HitState(this, imageLoader.loadGoblinDaggerHurt());
        hitstate.slowness = 2;
        deadstate = new DeadState(this, imageLoader.loadGoblinDaggerDeath());
        deadstate.slowness = 3;

        mainAtkState = new ActionState(
            this, imageLoader.loadGoblinDaggerAttack(),
            new int[] { 5, 6, 7 }, null, 98, 14, 2.2, 1.0f
        )
        .onFrame(5, () -> { if (this.gp != null) this.gp.playSound(SoundURL.GOBLIN_DAGGER_ATK); });

        this.scale = 1.35;
        this.width = 64;
        this.height = 104;
        this.speed = 5;
        this.flip = true;
        this.fleshnotsolid = true;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.aggroRadius = 500;
        this.leashRadius = 860;
        this.attackRange = 44;
        this.windupDuration = 2;
        this.attackCooldownMax = 28;
        this.recoverDuration = 6;

        this.tier = EnemyTier.NORMAL;
        this.stats.level = level;
        this.stats.hitrange = 20;
        this.stats.initMonsterStats(level, 80, 18, 8, 1.0);

        changeState(idlestate);
    }

    @Override
    protected State selectAttackState(Playertest player) {
        return mainAtkState;
    }
}
