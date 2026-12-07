package entities;

import java.awt.Color;
import main.gamepanel;
import states.DeadState;
import states.EnemyAtkNo1State;
import states.EnemyAtkNo2State;
import states.EnemySpellAtkNo1State;
import states.FallState;
import states.HitState;
import states.IdleState;
import states.State;
import states.WalkState;

public class SpearKnight extends Enemy {
    public enum SpearKnightAtkPattern {
        SPEAR_THRUST,
        SPEAR_SWEEP,
        VOID_LANCE
    }

    private SpearKnightAtkPattern currentPattern = SpearKnightAtkPattern.SPEAR_THRUST;
    private int meleeRange = 165;
    private int spellRange = 540;
    private int spellCooldownMax = 110;
    private int spellCooldownTimer = 0;
    private int lastAtkSfxFrame = -1;
    private State lastAtkSfxState = null;

    public SpearKnight(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        idlestate = new IdleState(this, imageLoader.loadSpearKnightIdle());
        idlestate.slowness = 4;

        fallstate = new FallState(this, imageLoader.loadSpearKnightIdle());

        walkstate = new WalkState(this, imageLoader.loadSpearKnightRun());
        walkstate.slowness = 3;

        hitstate = new HitState(this, imageLoader.loadSpearKnightHit());
        hitstate.slowness = 3;

        deadstate = new DeadState(this, imageLoader.loadSpearKnightDeath());
        deadstate.slowness = 5;

        float[] atk1Dmg = new float[15];
        atk1Dmg[5] = atk1Dmg[6] = 1.25f;
        enemyatkno1state = new EnemyAtkNo1State(
        this,
        imageLoader.loadSpearKnightAtk1(),
        new int[] { 5, 6 },
        atk1Dmg,
        185, 20,
        3.0, 1.25f
        );
        enemyatkno1state.knockbackintensity = 7;
        enemyatkno1state.shakeintensity = 5;
        enemyatkno1state.shaketime = 5;

        float[] atk2Dmg = new float[19];
        atk2Dmg[8] = atk2Dmg[9] = 1.35f;
        atk2Dmg[10] = atk2Dmg[11] = 1.50f;
        enemyatkno2state = new EnemyAtkNo2State(
        this,
        imageLoader.loadSpearKnightAtk2(),
        new int[] { 8, 9, 10, 11 },
        atk2Dmg,
        200, 24,
        3.0, 1.40f
        );
        enemyatkno2state.knockbackintensity = 9;
        enemyatkno2state.shakeintensity = 6;
        enemyatkno2state.shaketime = 6;

        enemyspellatkno1state = new EnemySpellAtkNo1State(
        this,
        imageLoader.loadSpearKnightSpellCast(),
        imageLoader.loadNecroBlaster(),
        imageLoader.loadNecroHit(),
        new int[] { 4 },
        80, -24,
        100, 100, 12.0,
        120, 110, new Color(160, 32, 240), 1.35
        ) {
            @Override
            protected void spawnProjectile(java.awt.image.BufferedImage[] frames, java.awt.image.BufferedImage[] decay) {
                if (e.gp == null || e.gp.smg == null || !(e.gp.smg.currentstate instanceof GameStates.PlayState ps)) return;
                int sx = e.centerX + (e.facingleft ? -spawnOffsetX : spawnOffsetX) - projWidth / 2;
                int sy = e.centerY + spawnOffsetY - projHeight / 2;
                NecroBall ball = new NecroBall(sx, sy, projWidth, projHeight, projSpeed, e.facingleft, e, e.gp);
                ball.dmgmulti = projDmgMulti;
                ball.life = projLife;
                ball.pierce = 1;
                ps.projectiles.add(ball);
            }
        };

        this.tier = EnemyTier.ELITE;
        this.flip = true;
        this.scale = 2;
        this.width = 90;
        this.height = 156;
        this.walkspeed = 5;
        this.fleshnotsolid = false;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.patrolRadius = 200;
        this.aggroRadius = 560;
        this.leashRadius = 920;
        this.attackRange = meleeRange;
        this.facingDeadzone = 14;
        this.windupDuration = 2;
        this.attackCooldownMax = 28;
        this.recoverDuration = 6;

        this.stats.level = level;
        this.stats.initMonsterStats(level, 220, 38, 28, 1.0);
        this.stats.unitBaseEnergyShield = 80;
        this.stats.recalculateMonsterStats();
        this.stats.energyshield = this.stats.maxenergyshield;

        changeState(idlestate);
    }

    @Override
    public void update() {
        super.update();
        if (!active || currentstate == null) return;
        if (spellCooldownTimer > 0) {
            spellCooldownTimer--;
        }
        if (currentstate != lastAtkSfxState) {
            lastAtkSfxState = currentstate;
            lastAtkSfxFrame = -1;
        }
        if (currentstate == enemyatkno1state) {
            int f = enemyatkno1state.currentframe;
            if (f == 5 && lastAtkSfxFrame != f && gp != null) { gp.playSound(SoundURL.SPEAR_KNIGHT_THRUST); lastAtkSfxFrame = f; }
        } else if (currentstate == enemyatkno2state) {
            int f = enemyatkno2state.currentframe;
            if (f == 8 && lastAtkSfxFrame != f && gp != null) { gp.playSound(SoundURL.SPEAR_KNIGHT_SWEEP); lastAtkSfxFrame = f; }
        } else if (currentstate == enemyspellatkno1state) {
            int f = enemyspellatkno1state.currentframe;
            if (f == 4 && lastAtkSfxFrame != f && gp != null) { gp.playSound(SoundURL.SPEAR_KNIGHT_SPELL); lastAtkSfxFrame = f; }
        }
    }

    @Override
    protected boolean isPlayerInAttackRange(Playertest player) {
        if (player == null || player.collisionbox == null || this.collisionbox == null) return false;
        int dx = Math.abs(player.centerX - this.centerX);
        int dy = Math.abs(player.centerY - this.centerY);
        if (dx <= meleeRange && dy <= 95) return true;
        if (spellCooldownTimer <= 0 && dx <= spellRange && dy <= 105 && hasLineOfSight(player)) return true;
        return false;
    }

    @Override
    protected State selectAttackState(Playertest player) {
        int dx = (player != null) ? Math.abs(player.centerX - this.centerX) : 0;
        if (dx <= meleeRange) {
            if (Math.random() < 0.45) {
                currentPattern = SpearKnightAtkPattern.SPEAR_SWEEP;
                return enemyatkno2state;
            }
            currentPattern = SpearKnightAtkPattern.SPEAR_THRUST;
            return enemyatkno1state;
        }
        currentPattern = SpearKnightAtkPattern.VOID_LANCE;
        spellCooldownTimer = spellCooldownMax;
        return enemyspellatkno1state;
    }
}
