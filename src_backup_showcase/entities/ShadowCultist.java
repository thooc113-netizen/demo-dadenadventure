package entities;

import main.gamepanel;
import states.ActionState;
import states.DeadState;
import states.FallState;
import states.HitState;
import states.IdleState;
import states.State;
import states.WalkState;

public class ShadowCultist extends Enemy {

    private final ActionState spawnState;
    private final ActionState escapeState;
    private final ActionState strike1State;
    private final ActionState strike2State;
    private int escapeCooldown = 0;

    public ShadowCultist(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        idlestate = new IdleState(this, imageLoader.loadShadowCultistIdle());
        idlestate.slowness = 3;
        fallstate = new FallState(this, imageLoader.loadShadowCultistIdle());
        walkstate = new WalkState(this, imageLoader.loadShadowCultistWalk());
        walkstate.slowness = 2;
        hitstate = new HitState(this, imageLoader.loadShadowCultistHurt());
        hitstate.slowness = 2;
        deadstate = new DeadState(this, imageLoader.loadShadowCultistDie());
        deadstate.slowness = 2.5;

        spawnState = new ActionState(this, imageLoader.loadShadowCultistSpawn(), 2.5).invincible(true)
            .onFrame(1, () -> { if (this.gp != null) this.gp.playSound(SoundURL.CULTIST_SPAWN); });

        escapeState = new ActionState(this, imageLoader.loadShadowCultistEscape(), 2.0)
            .invincible(true)
            .onFrame(1, () -> { if (this.gp != null) this.gp.playSound(SoundURL.CULTIST_ESCAPE); })
            .onComplete(() -> {
                int step = this.facingleft ? 140 : -140;
                this.x = checkHorizontalPrediction(this.x + step);
            });

        strike1State = new ActionState(
            this, imageLoader.loadShadowCultistAttack1(),
            new int[] { 10, 11, 12, 13, 14 }, null, 115, 10, 2.0, 1.1f
        ).onFrame(10, () -> { if (this.gp != null) this.gp.playSound(SoundURL.CULTIST_ATK); });
        strike2State = new ActionState(
            this, imageLoader.loadShadowCultistAttack2(),
            new int[] { 14, 15, 16, 17, 24, 25, 26 }, null, 125, 12, 1.8, 1.25f
        ).onFrame(14, () -> { if (this.gp != null) this.gp.playSound(SoundURL.CULTIST_ATK); })
         .onFrame(24, () -> { if (this.gp != null) this.gp.playSound(SoundURL.CULTIST_ATK); });

        this.scale = 1.45;
        this.width = 56;
        this.height = 114;
        this.speed = 3;
        this.flip = false;
        this.spriteOffsetY = -6;
        this.fleshnotsolid = true;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.aggroRadius = 520;
        this.leashRadius = 880;
        this.attackRange = 62;
        this.windupDuration = 2;
        this.attackCooldownMax = 28;
        this.recoverDuration = 6;

        this.tier = EnemyTier.NORMAL;
        this.stats.level = level;
        this.stats.hitrange = 20;
        this.stats.initMonsterStats(level, 110, 22, 14, 1.0);

        aiState = AIState.ATTACK;
        changeState(spawnState);
    }

    @Override
    protected State selectAttackState(Playertest player) {
        if (escapeCooldown <= 0 && Math.random() < 0.25) {
            escapeCooldown = 160;
            return escapeState;
        }
        return (Math.random() < 0.5) ? strike1State : strike2State;
    }

    @Override
    public void update() {
        if (escapeCooldown > 0) escapeCooldown--;
        super.update();
    }
}
