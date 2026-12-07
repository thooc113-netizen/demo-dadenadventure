package entities;

import main.gamepanel;
import states.DeadState;
import states.EnemyAtkNo1State;
import states.EnemyAtkNo2State;
import states.EnemyAtkNo3State;
import states.FallState;
import states.HitState;
import states.IdleState;
import states.State;
import states.WalkState;

public class SilverWolf extends Enemy {
    private int closeRange = 185;
    private int biteRange = 356;
    private int biteCooldownMax = 140;
    private int biteCooldownTimer = 0;
    private int lastAtk1SfxFrame = -1;
    private int lastAtk2SfxFrame = -1;
    private int lastBiteSfxFrame = -1;

    public SilverWolf(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        idlestate = new IdleState(this, imageLoader.loadWolfIdle());
        idlestate.slowness = 6;

        fallstate = new FallState(this, imageLoader.loadWolfIdle());

        walkstate = new WalkState(this, imageLoader.loadWolfRun());
        walkstate.slowness = 3;

        hitstate = new HitState(this, imageLoader.loadWolfHurt());
        hitstate.slowness = 2;

        deadstate = new DeadState(this, imageLoader.loadWolfDeath());
        deadstate.slowness = 2;

        enemyatkno1state = new EnemyAtkNo1State(
        this,
        imageLoader.loadWolfAtkSingle(),
        6, 8,
        185, 27,
        2.0, 1.0f
        );
        enemyatkno1state.knockbackintensity = 7;
        enemyatkno1state.shakeintensity = 5;
        enemyatkno1state.shaketime = 6;

        float[] doubleDmg = new float[23];
        doubleDmg[10] = 0.85f;
        doubleDmg[14] = doubleDmg[16] = 1.15f;
        enemyatkno2state = new EnemyAtkNo2State(
        this,
        imageLoader.loadWolfAtkDouble(),
        new int[] { 10, 14, 16 },
        doubleDmg,
        206, 27,
        1.75, 1.0f
        );
        enemyatkno2state.knockbackintensity = 8;
        enemyatkno2state.shakeintensity = 6;
        enemyatkno2state.shaketime = 6;

        enemyatkno3state = new EnemyAtkNo3State(
        this,
        imageLoader.loadWolfAtkBite(),
        36, 40,
        315, 41,
        1.75, 1.65f
        );
        enemyatkno3state.knockbackintensity = 12;
        enemyatkno3state.shakeintensity = 8;
        enemyatkno3state.shaketime = 9;

        this.tier = EnemyTier.BOSS;
        this.flip = false;
        this.scale = 1.15;
        this.width = 124;
        this.height = 240;
        this.walkspeed = 10;
        this.fleshnotsolid = false;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.patrolRadius = 260;
        this.aggroRadius = 520;
        this.leashRadius = 780;
        this.attackRange = closeRange;
        this.facingDeadzone = 32;
        this.windupDuration = 0;
        this.attackCooldownMax = 65;
        this.recoverDuration = 18;

        this.stats.level = level;
        this.stats.initMonsterStats(level, 420, 48, 40, 0.80);
        this.stats.unitBaseEnergyShield = 150;
        this.stats.recalculateMonsterStats();
        this.stats.energyshield = this.stats.maxenergyshield;

        changeState(idlestate);
    }

    @Override
    public void update() {
        super.update();
        if (!active || currentstate == null || currentstate == deadstate) return;

        if (biteCooldownTimer > 0) {
            biteCooldownTimer--;
        }

        if (currentstate == enemyatkno1state && gp != null) {
            int f = currentstate.currentframe;
            if (f != lastAtk1SfxFrame && f == 5) {
                gp.playSound(SoundURL.WOLF_ATK1);
                lastAtk1SfxFrame = f;
            }
        } else {
            lastAtk1SfxFrame = -1;
        }

        if (currentstate == enemyatkno2state && gp != null) {
            int f = currentstate.currentframe;
            if (f != lastAtk2SfxFrame) {
                if (f == 9 || f == 13) {
                    gp.playSound(SoundURL.WOLF_ATK2);
                    lastAtk2SfxFrame = f;
                }
            }
        } else {
            lastAtk2SfxFrame = -1;
        }

        if (currentstate == enemyatkno3state && gp != null) {
            int f = currentstate.currentframe;
            if (f != lastBiteSfxFrame && f == 34) {
                gp.playSound(SoundURL.WOLF_BITE);
                lastBiteSfxFrame = f;
            }
        } else {
            lastBiteSfxFrame = -1;
        }
    }

    @Override
    protected boolean isPlayerInAttackRange(Playertest player) {
        if (player == null || player.collisionbox == null || this.collisionbox == null) return false;

        int dx = Math.abs(player.centerX - this.centerX);
        int dy = Math.abs(player.centerY - this.centerY);

        if (dx <= closeRange && dy <= 151) {
            return true;
        }

        if (biteCooldownTimer <= 0 && dx <= biteRange && dy <= 171 && hasLineOfSight(player)) {
            return true;
        }

        return false;
    }

    @Override
    protected State selectAttackState(Playertest player) {
        int dx = (player != null) ? Math.abs(player.centerX - this.centerX) : 0;

        if (dx <= closeRange) {
            return (Math.random() < 0.5) ? enemyatkno1state : enemyatkno2state;
        }

        biteCooldownTimer = biteCooldownMax;
        return enemyatkno3state;
    }
}
