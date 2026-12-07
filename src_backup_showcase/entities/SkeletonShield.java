package entities;

import main.gamepanel;
import states.ActionState;
import states.DeadState;
import states.FallState;
import states.HitState;
import states.IdleState;
import states.State;
import states.WalkState;

public class SkeletonShield extends Enemy {

    private final ActionState slashState;
    private final ActionState shieldBlockState;
    private int blockCooldown = 0;

    public SkeletonShield(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        idlestate = new IdleState(this, imageLoader.loadSkeletonShieldIdle());
        idlestate.slowness = 4;
        fallstate = new FallState(this, imageLoader.loadSkeletonShieldIdle());
        walkstate = new WalkState(this, imageLoader.loadSkeletonShieldWalk());
        walkstate.slowness = 3;
        hitstate = new HitState(this, imageLoader.loadSkeletonShieldTakeHit());
        hitstate.slowness = 2;
        deadstate = new DeadState(this, imageLoader.loadSkeletonShieldDeath());
        deadstate.slowness = 3;

        slashState = new ActionState(
            this, imageLoader.loadSkeletonShieldAttack(),
            new int[] { 7, 8, 9, 10, 11 }, null, 135, 14, 2.4, 1.2f
        ).onFrame(7, () -> { if (this.gp != null) this.gp.playSound(SoundURL.SKELETON_SHIELD_ATK); });

        shieldBlockState = new ActionState(this, imageLoader.loadSkeletonShieldShield(), 2.5)
            .invincible(true);

        this.scale = 1.25;
        this.width = 68;
        this.height = 128;
        this.speed = 3;
        this.flip = true;
        this.fleshnotsolid = false;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.aggroRadius = 520;
        this.leashRadius = 860;
        this.attackRange = 76;
        this.windupDuration = 2;
        this.attackCooldownMax = 30;
        this.recoverDuration = 6;

        this.tier = EnemyTier.DEFECTIVE;
        this.stats.level = level;
        this.stats.hitrange = 22;
        this.stats.initMonsterStats(level, 145, 22, 24, 1.0);

        changeState(idlestate);
    }

    @Override
    public void takeDamage(int damage, Entity attacker, boolean spark, boolean needvfx) {
        if (!active || stats.hp <= 0 || currentstate == deadstate) return;
        if (blockCooldown <= 0 && currentstate != shieldBlockState && Math.random() < 0.45) {
            blockCooldown = 120;
            if (gp != null) gp.playSound(SoundURL.SKELETON_SHIELD_BLOCK);
            aiState = AIState.ATTACK;
            changeState(shieldBlockState);
            return;
        }
        super.takeDamage(damage, attacker, spark, needvfx);
    }

    @Override
    protected State selectAttackState(Playertest player) {
        return slashState;
    }

    @Override
    public void update() {
        if (blockCooldown > 0) blockCooldown--;
        super.update();
    }
}
