package entities;

import main.gamepanel;
import states.ActionState;
import states.DeadState;
import states.FallState;
import states.HitState;
import states.IdleState;
import states.State;
import states.WalkState;

public class AshKnight extends Enemy {

    private final ActionState slashState;
    private final ActionState chargeState;
    private final ActionState leapSlamState;
    private int specialCooldown = 0;

    public AshKnight(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        idlestate = new IdleState(this, imageLoader.loadAshKnightIdle());
        idlestate.slowness = 4;
        fallstate = new FallState(this, imageLoader.loadAshKnightIdle());
        walkstate = new WalkState(this, imageLoader.loadAshKnightWalk());
        walkstate.slowness = 2;
        hitstate = new HitState(this, imageLoader.loadAshKnightHurt());
        hitstate.slowness = 2;
        deadstate = new DeadState(this, imageLoader.loadAshKnightDeath());
        deadstate.slowness = 3;

        slashState = new ActionState(
            this, imageLoader.loadAshKnightAttack(),
            new int[] { 5, 6, 7, 8 }, null, 175, 22, 2.5, 1.25f
        ).knockback(8).shake(5, 6)
        .onFrame(5, () -> { if (this.gp != null) this.gp.playSound(SoundURL.ASH_KNIGHT_SLASH); });

        chargeState = new ActionState(
            this, imageLoader.loadAshKnightCharge(),
            new int[] { 4, 5, 6, 7, 8, 9 }, null, 180, 14, 2.2, 1.15f
        ).withDash(8, 3, 9).knockback(12)
        .onFrame(3, () -> { if (this.gp != null) this.gp.playSound(SoundURL.ASH_KNIGHT_CHARGE); });

        leapSlamState = new ActionState(
            this, imageLoader.loadAshKnightLeap(),
            new int[] { 6, 7, 8, 9 }, null, 195, 28, 2.4, 1.45f
        ).withJump(-14, 6, 2, 9).knockback(12).shake(8, 10)
        .onFrame(2, () -> { if (this.gp != null) this.gp.playSound(SoundURL.ASH_KNIGHT_LEAP); });

        this.scale = 1.35;
        this.width = 90;
        this.height = 175;
        this.speed = 3;
        this.flip = true;
        this.fleshnotsolid = false;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.aggroRadius = 600;
        this.leashRadius = 960;
        this.attackRange = 115;
        this.windupDuration = 3;
        this.attackCooldownMax = 34;
        this.recoverDuration = 7;

        this.tier = EnemyTier.ELITE;
        this.stats.level = level;
        this.stats.hitrange = 28;
        this.stats.initMonsterStats(level, 280, 32, 42, 1.0);

        changeState(idlestate);
    }

    @Override
    protected boolean isPlayerInAttackRange(Playertest player) {
        if (player == null) return false;
        double dist = Math.abs(player.centerX - this.centerX);
        if (specialCooldown <= 0 && dist <= 260 && dist > attackRange) {
            return true;
        }
        return super.isPlayerInAttackRange(player);
    }

    @Override
    protected State selectAttackState(Playertest player) {
        double dist = (player != null) ? Math.abs(player.centerX - this.centerX) : 0;
        if (specialCooldown <= 0 && dist > attackRange) {
            specialCooldown = 140;
            return (Math.random() < 0.5) ? chargeState : leapSlamState;
        }
        return slashState;
    }

    @Override
    public void update() {
        if (specialCooldown > 0) specialCooldown--;
        super.update();
    }
}
