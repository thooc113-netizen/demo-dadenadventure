package entities;

import main.gamepanel;
import states.ActionState;
import states.DeadState;
import states.FallState;
import states.HitState;
import states.IdleState;
import states.State;
import states.WalkState;

public class OrcBrute extends Enemy {

    private final ActionState mainAtkState;

    public OrcBrute(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        idlestate = new IdleState(this, imageLoader.loadOrcBruteIdle());
        idlestate.slowness = 4;
        fallstate = new FallState(this, imageLoader.loadOrcBruteIdle());
        walkstate = new WalkState(this, imageLoader.loadOrcBruteWalk());
        walkstate.slowness = 2;
        hitstate = new HitState(this, imageLoader.loadOrcBruteHurt());
        hitstate.slowness = 2;
        deadstate = new DeadState(this, imageLoader.loadOrcBruteDeath());
        deadstate.slowness = 3;

        mainAtkState = new ActionState(
            this, imageLoader.loadOrcBruteAttack(),
            new int[] { 5, 6, 7, 8 }, null, 155, 24, 2.8, 1.35f
        )
        .onFrame(6, () -> { if (this.gp != null) this.gp.playSound(SoundURL.ORC_BRUTE_SMASH); });

        this.scale = 1.35;
        this.width = 96;
        this.height = 175;
        this.speed = 3;
        this.flip = true;
        this.fleshnotsolid = false;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.aggroRadius = 500;
        this.leashRadius = 860;
        this.attackRange = 78;
        this.windupDuration = 2;
        this.attackCooldownMax = 28;
        this.recoverDuration = 6;

        this.tier = EnemyTier.ELITE;
        this.stats.level = level;
        this.stats.hitrange = 20;
        this.stats.initMonsterStats(level, 210, 26, 38, 1.0);

        changeState(idlestate);
    }

    @Override
    protected State selectAttackState(Playertest player) {
        return mainAtkState;
    }
}
