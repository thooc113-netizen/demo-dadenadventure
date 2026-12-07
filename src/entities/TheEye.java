package entities;

import main.gamepanel;
import states.DeadState;
import states.HitState;

public class TheEye extends FlyingEnemy {

    public TheEye(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        this.tier = EnemyTier.DEFECTIVE;
        this.scale = 1;
        this.width = 72;
        this.height = 96;
        this.cbOffsetX = 0;
        this.cbOffsetY = 128; // Top-aligned flying hitbox (beam sweeps downward)
        this.speed = 4;
        this.fleshnotsolid = true;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.aggroRange = 380;
        this.leashRange = 600;
        this.facingDeadzone = 14;
        this.attackCooldownMax = 75;
        this.patrolSinAmp = 22.0;
        this.patrolSinFreq = 0.04;

        this.attackHitStart = 18;
        this.attackHitEnd = 28;
        this.attackFrameDelay = 1;

        this.stats.level = level;
        this.stats.initMonsterStats(level, 95, 24, 10, 1.0);
        this.stats.unitBaseEnergyShield = 65;
        this.stats.recalculateMonsterStats();
        this.stats.energyshield = this.stats.maxenergyshield;
        this.flip = true;

        this.idlestate = new FlyIdleState(this, imageLoader.loadTheEyeIdle());
        this.flyState = this.idlestate;
        this.attackState = new FlyAttackState(this, imageLoader.loadTheEyeAttack());
        this.hitstate = new HitState(this, imageLoader.loadTheEyeIdle());
        this.hitstate.slowness = 1;
        this.deadstate = new DeadState(this, imageLoader.loadTheEyeDeath());
        this.deadstate.slowness = 1;
        this.deadstate.yOffset = 0;

        this.flyToFallState = new FrameState(this, imageLoader.loadTheEyeIdle(), 2, false,
            () -> transitionState(FlyingState.FALLING)
        );
        this.fallingState = new FrameState(this, imageLoader.loadTheEyeIdle(), 3, true, null);

        transitionState(FlyingState.FLYING);
        syncCollisionBox();
        refreshCenter();
    }

    private int atkSfxTicks = 0;

    @Override
    public void update() {
        super.update();
        if (currentstate == attackState) {
            if (atkSfxTicks == 14 && gp != null) {
                gp.playSound(SoundURL.EYE_ATTACK);
            }
            atkSfxTicks++;
        } else {
            atkSfxTicks = 0;
        }
    }
}
