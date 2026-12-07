package entities;

import main.gamepanel;
import states.ActionState;
import states.DeadState;
import states.FallState;
import states.HitState;
import states.IdleState;
import states.State;
import states.WalkState;

public class Djuac2 extends Enemy {

    public enum ShieldState {
        HAS_SHIELD,
        NO_SHIELD
    }

    private ShieldState shieldState = ShieldState.HAS_SHIELD;

    private final IdleState p1IdleState;
    private final IdleState p2IdleState;
    private final WalkState p1WalkState;
    private final WalkState p2WalkState;
    private final FallState p1FallState;
    private final FallState p2FallState;

    private final ActionState shieldAtkState;
    private final ActionState shieldBlockState;
    private final ActionState shieldBreakState;
    private final ActionState unshieldedAtkState;

    private int shieldBlockCount = 0;
    private int meleeRange = 135;

    public Djuac2(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        p1IdleState = new IdleState(this, imageLoader.loadDjuac2P1Idle());
        p1IdleState.slowness = 2.0;
        p2IdleState = new IdleState(this, imageLoader.loadDjuac2P2Idle());
        p2IdleState.slowness = 2.0;
        p1WalkState = new WalkState(this, imageLoader.loadDjuac2P1Walk());
        p1WalkState.slowness = 3.0;
        p2WalkState = new WalkState(this, imageLoader.loadDjuac2P2Walk());
        p2WalkState.slowness = 2.0;
        p1FallState = new FallState(this, imageLoader.loadDjuac2P1Idle());
        p2FallState = new FallState(this, imageLoader.loadDjuac2P2Idle());

        idlestate = p1IdleState;
        walkstate = p1WalkState;
        fallstate = p1FallState;

        hitstate = new HitState(this, imageLoader.loadDjuac2P2Hurt());
        hitstate.slowness = 2.0;
        deadstate = new DeadState(this, imageLoader.loadDjuac2P2Death());
        deadstate.slowness = 2.5;

        float[] p1AtkDmg = new float[19];
        for (int i = 13; i <= 17; i++) p1AtkDmg[i] = 1.25f;
        shieldAtkState = new ActionState(
            this,
            imageLoader.loadDjuac2P1Atk(),
            new int[] { 13, 14, 15, 16, 17 },
            p1AtkDmg,
            215, 24, 2.0, 1.25f
        )
        .knockback(8)
        .shake(5, 5)
        .onFrame(13, () -> { if (this.gp != null) this.gp.playSound(SoundURL.DJUAC2_SHIELD_ATK); });

        shieldBlockState = new ActionState(this, imageLoader.loadDjuac2P1ShieldPulse(), 2.0);

        shieldBreakState = new ActionState(this, imageLoader.loadDjuac2P1ToP2Break(), 1.8)
            .invincible(true)
            .onComplete(() -> {
                if (shieldState == ShieldState.HAS_SHIELD) {
                    shieldState = ShieldState.NO_SHIELD;
                    this.idlestate = p2IdleState;
                    this.walkstate = p2WalkState;
                    this.fallstate = p2FallState;
                    this.walkspeed = 6;
                    this.attackCooldownMax = 20;
                    this.recoverDuration = 4;
                }
            });

        float[] p2AtkDmg = new float[31];
        for (int i = 0; i <= 6; i++) p2AtkDmg[i] = 1.35f;
        for (int i = 16; i <= 22; i++) p2AtkDmg[i] = 1.55f;
        unshieldedAtkState = new ActionState(
            this,
            imageLoader.loadDjuac2P2Atk(),
            new int[] { 0, 1, 2, 3, 4, 5, 6, 16, 17, 18, 19, 20, 21, 22 },
            p2AtkDmg,
            250, 24, 1.8, 1.45f
        )
        .knockback(9)
        .shake(6, 6)
        .onFrame(0, () -> { if (this.gp != null) this.gp.playSound(SoundURL.DJUAC2_SPEAR_ATK); })
        .onFrame(16, () -> { if (this.gp != null) this.gp.playSound(SoundURL.DJUAC2_SPEAR_ATK); });

        this.tier = EnemyTier.BOSS;
        this.flip = false;
        this.scale = 2;
        this.width = 120;
        this.height = 190;
        this.walkspeed = 4;
        this.fleshnotsolid = false;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.patrolRadius = 180;
        this.aggroRadius = 520;
        this.leashRadius = 900;
        this.attackRange = meleeRange;
        this.facingDeadzone = 14;
        this.windupDuration = 2;
        this.attackCooldownMax = 28;
        this.recoverDuration = 6;

        this.stats.level = level;
        this.stats.initMonsterStats(level, 240, 40, 32, 1.0);
        this.stats.unitBaseEnergyShield = 0;
        this.stats.recalculateMonsterStats();
        this.stats.energyshield = 0;

        changeState(idlestate);
    }

    @Override
    public void takeDamage(int damage, Entity attacker, boolean spark, boolean needvfx) {
        if (!active || stats.hp <= 0 || currentstate == deadstate) return;

        if (shieldState == ShieldState.HAS_SHIELD) {
            if (currentstate == shieldBreakState) return;

            shieldBlockCount++;
            if (gp != null) {
                gp.playSound(SoundURL.SOLID_HIT);
                gp.playSound(SoundURL.SHIELD_BLOCK);
                gp.triggerCameraShake(6, 7, true, false);
            }
            if (spark && collisionbox != null) {
                int cx = collisionbox.x + collisionbox.width / 2;
                int cy = collisionbox.y + collisionbox.height / 2;
                generateSparkPartical(14, cx, cy, this.facingleft, 22, true);
            }

            aiState = AIState.ATTACK;
            if (shieldBlockCount > 10) {
                if (gp != null) {
                    gp.playSound(SoundURL.SHIELD_BREAK);
                    gp.triggerCameraShake(12, 12, true, true);
                }
                changeState(shieldBreakState);
            } else {
                changeState(shieldBlockState);
            }
            return;
        }

        super.takeDamage(damage, attacker, spark, needvfx);
    }

    @Override
    protected State selectAttackState(Playertest player) {
        return (shieldState == ShieldState.HAS_SHIELD) ? shieldAtkState : unshieldedAtkState;
    }
}
