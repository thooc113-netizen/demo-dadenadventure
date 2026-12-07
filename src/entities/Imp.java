package entities;

import main.gamepanel;
import states.DeadState;
import states.HitState;

public class Imp extends FlyingEnemy {

    public Imp(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        this.tier = EnemyTier.NORMAL;
        this.scale = 1.45;
        this.flip = true;
        this.width = 72;
        this.height = 96;
        this.cbOffsetX = 0;
        this.cbOffsetY = 82; // Top-aligned flying hitbox
        this.speed = 4;
        this.fleshnotsolid = false;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.aggroRange = 360;
        this.leashRange = 580;
        this.facingDeadzone = 14;
        this.attackCooldownMax = 30;
        this.patrolSinAmp = 18.0;
        this.patrolSinFreq = 0.05;

        this.attackHitStart = 8;
        this.attackHitEnd = 12;
        this.attackFrameDelay = 2;

        this.stats.level = level;
        this.stats.initMonsterStats(level, 85, 22, 12, 1.0);
        this.stats.unitBaseEnergyShield = 30;
        this.stats.recalculateMonsterStats();
        this.stats.energyshield = this.stats.maxenergyshield;

        this.idlestate = new FlyIdleState(this, imageLoader.loadImpIdle());
        this.flyState = this.idlestate;
        this.attackState = new FlyAttackState(this, imageLoader.loadImpAttack());
        this.hitstate = new HitState(this, imageLoader.loadImpHurt());
        this.hitstate.slowness = 1;
        this.deadstate = new DeadState(this, imageLoader.loadImpDeath());
        this.deadstate.slowness = 1;
        this.deadstate.yOffset = 0;

        this.flyToFallState = new FrameState(this, imageLoader.loadImpHurt(), 2, false,
            () -> transitionState(FlyingState.FALLING)
        );
        this.fallingState = new FrameState(this, imageLoader.loadImpHurt(), 3, true, null);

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
                gp.playSound(SoundURL.IMP_ATTACK);
            }
            atkSfxTicks++;
        } else {
            atkSfxTicks = 0;
        }
    }
}
