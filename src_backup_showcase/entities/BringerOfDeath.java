package entities;

import java.awt.Color;
import main.gamepanel;
import states.ActionState;
import states.DeadState;
import states.EnemySpellAtkNo1State;
import states.FallState;
import states.HitState;
import states.IdleState;
import states.State;
import states.WalkState;

public class BringerOfDeath extends Enemy {

    private final ActionState scytheCleaveState;
    private final EnemySpellAtkNo1State deathSpellState;
    private int spellCooldown = 0;
    private int lastSpellSfxFrame = -1;

    public BringerOfDeath(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        idlestate = new IdleState(this, imageLoader.loadBringerOfDeathIdle());
        idlestate.slowness = 3;
        fallstate = new FallState(this, imageLoader.loadBringerOfDeathIdle());
        walkstate = new WalkState(this, imageLoader.loadBringerOfDeathWalk());
        walkstate.slowness = 2.5;
        hitstate = new HitState(this, imageLoader.loadBringerOfDeathHurt());
        hitstate.slowness = 2;
        deadstate = new DeadState(this, imageLoader.loadBringerOfDeathDeath());
        deadstate.slowness = 2.5;

        scytheCleaveState = new ActionState(
            this, imageLoader.loadBringerOfDeathAttack(),
            new int[] { 8, 9, 10, 11, 12 }, null, 295, 65, 2.2, 1.4f
        ).knockback(10).shake(6, 8)
        .onFrame(8, () -> { if (this.gp != null) this.gp.playSound(SoundURL.BRINGER_CLEAVE); });

        deathSpellState = new EnemySpellAtkNo1State(
            this,
            imageLoader.loadBringerOfDeathCast(),
            imageLoader.loadBringerOfDeathSpell(),
            new int[] { 9 },
            40, -60,
            96, 120, 6.5,
            135, 110, new Color(160, 70, 230),
            2.5
        );
        enemyspellatkno1state = deathSpellState;

        this.scale = 1.45;
        this.width = 92;
        this.height = 168;
        this.speed = 3;
        this.flip = false;
        this.fleshnotsolid = false;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.aggroRadius = 640;
        this.leashRadius = 980;
        this.attackRange = 220;
        this.windupDuration = 3;
        this.attackCooldownMax = 34;
        this.recoverDuration = 8;

        this.tier = EnemyTier.ELITE;
        this.stats.level = level;
        this.stats.hitrange = 30;
        this.stats.initMonsterStats(level, 420, 36, 48, 0.95);

        changeState(idlestate);
    }

    @Override
    protected boolean isPlayerInAttackRange(Playertest player) {
        if (player == null) return false;
        double dist = Math.abs(player.centerX - this.centerX);
        if (spellCooldown <= 0 && dist <= 460 && dist > attackRange) {
            return true;
        }
        return super.isPlayerInAttackRange(player);
    }

    @Override
    protected State selectAttackState(Playertest player) {
        double dist = (player != null) ? Math.abs(player.centerX - this.centerX) : 0;
        if (spellCooldown <= 0 && dist > attackRange) {
            spellCooldown = 160;
            return deathSpellState;
        }
        return scytheCleaveState;
    }

    @Override
    public void update() {
        if (spellCooldown > 0) spellCooldown--;
        super.update();
        if (currentstate == deathSpellState && gp != null) {
            int f = currentstate.currentframe;
            if (f != lastSpellSfxFrame && f == 0) {
                gp.playSound(SoundURL.BRINGER_SPELL);
                lastSpellSfxFrame = f;
            }
        } else {
            lastSpellSfxFrame = -1;
        }
    }
}
