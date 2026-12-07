package entities;

import GameStates.PlayState;
import java.awt.image.BufferedImage;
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

public class Wraith extends Enemy {
    private final BufferedImage[] groundSmokeFrames;
    private int attackCycle = 0;
    private int lastAtk1SfxFrame = -1;
    private int lastAtk2SfxFrame = -1;
    private int lastAtk3SfxFrame = -1;
    private boolean atk3SmokeSpawned = false;
    private boolean deathSmokeSpawned = false;

    public Wraith(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        idlestate = new IdleState(this, imageLoader.loadWraithIdle());
        idlestate.slowness = 3;

        fallstate = new FallState(this, imageLoader.loadWraithIdle());

        walkstate = new WalkState(this, imageLoader.loadWraithWalk());
        walkstate.slowness = 3;

        hitstate = new HitState(this, imageLoader.loadWraithIdle());
        hitstate.slowness = 2;

        deadstate = new DeadState(this, imageLoader.loadWraithDeath());
        deadstate.slowness = 3;

        float[] atk1Dmg = new float[19];
        atk1Dmg[8] = atk1Dmg[9] = atk1Dmg[10] = atk1Dmg[11] = 1.0f;
        enemyatkno1state = new EnemyAtkNo1State(
        this,
        imageLoader.loadWraithAtk1(),
        new int[] { 8, 9, 10, 11 },
        atk1Dmg,
        275, 40,
        2.0, 1.0f
        );
        enemyatkno1state.knockbackintensity = 8;
        enemyatkno1state.shakeintensity = 5;
        enemyatkno1state.shaketime = 6;

        float[] atk2Dmg = new float[19];
        atk2Dmg[8] = atk2Dmg[9] = atk2Dmg[10] = atk2Dmg[11] = 1.15f;
        enemyatkno2state = new EnemyAtkNo2State(
        this,
        imageLoader.loadWraithAtk2(),
        new int[] { 8, 9, 10, 11 },
        atk2Dmg,
        295, 50,
        2.0, 1.15f
        );
        enemyatkno2state.knockbackintensity = 10;
        enemyatkno2state.shakeintensity = 6;
        enemyatkno2state.shaketime = 7;

        float[] atk3Dmg = new float[43];
        for (int i = 26; i <= 34; i++) {
            atk3Dmg[i] = (i >= 30) ? 1.45f : 1.10f;
        }
        enemyatkno3state = new EnemyAtkNo3State(
        this,
        imageLoader.loadWraithAtk3(),
        new int[] { 26, 27, 28, 29, 30, 31, 32, 33, 34 },
        atk3Dmg,
        310, 60,
        2.0, 1.35f
        );
        enemyatkno3state.knockbackintensity = 12;
        enemyatkno3state.shakeintensity = 8;
        enemyatkno3state.shaketime = 9;

        this.groundSmokeFrames = imageLoader.loadSmoke2Platformer();

        this.tier = EnemyTier.ELITE;
        this.flip = true;
        this.scale = 2.0;
        this.width = 116;
        this.height = 280;
        this.speed = 5;
        this.walkspeed = 5;
        this.fleshnotsolid = false;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.patrolRadius = 260;
        this.aggroRadius = 560;
        this.leashRadius = 860;
        this.attackRange = 180;
        this.facingDeadzone = 20;
        this.windupDuration = 12;
        this.attackCooldownMax = 65;
        this.recoverDuration = 18;

        this.stats.level = level;
        this.stats.initMonsterStats(level, 240, 38, 28, 0.85);
        this.stats.unitBaseEnergyShield = 120;
        this.stats.recalculateMonsterStats();
        this.stats.energyshield = this.stats.maxenergyshield;

        changeState(idlestate);
    }

    @Override
    public void update() {
        super.update();
        if (!active || currentstate == null) return;

        if (currentstate == enemyatkno1state && gp != null) {
            int f = currentstate.currentframe;
            if (f != lastAtk1SfxFrame && f == 6) {
                gp.playSound(SoundURL.WRAITH_ATK1);
                lastAtk1SfxFrame = f;
            }
        } else {
            lastAtk1SfxFrame = -1;
        }

        if (currentstate == enemyatkno2state && gp != null) {
            int f = currentstate.currentframe;
            if (f != lastAtk2SfxFrame && f == 6) {
                gp.playSound(SoundURL.WRAITH_ATK2);
                lastAtk2SfxFrame = f;
            }
        } else {
            lastAtk2SfxFrame = -1;
        }

        if (currentstate == enemyatkno3state) {
            int f = currentstate.currentframe;
            if (gp != null && f != lastAtk3SfxFrame) {
                if (f == 4) {
                    gp.playSound(SoundURL.WRAITH_ATK3_SPIN);
                    lastAtk3SfxFrame = f;
                } else if (f == 25) {
                    gp.playSound(SoundURL.WRAITH_ATK3_SLAM);
                    lastAtk3SfxFrame = f;
                }
            }
            if (f == 28 && !atk3SmokeSpawned) {
                atk3SmokeSpawned = true;
                spawnGroundSmoke(this.centerX + (facingleft ? -180 : 180), this.y - 16, 2.0, 4);
            }
        } else {
            lastAtk3SfxFrame = -1;
            atk3SmokeSpawned = false;
        }

        if (currentstate == deadstate) {
            if (currentstate.currentframe == 12 && !deathSmokeSpawned) {
                deathSmokeSpawned = true;
                spawnGroundSmoke(this.centerX, this.y - 28, 1.8, 4);
            }
        } else {
            deathSmokeSpawned = false;
        }
    }

    private void spawnGroundSmoke(int wx, int wy, double vfxScale, int speed) {
        if (groundSmokeFrames == null || groundSmokeFrames.length == 0 || groundSmokeFrames[0] == null) return;
        if (gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps) {
            VFXDraw smoke = new VFXDraw(0, 0, wx, wy, groundSmokeFrames, this, gp);
            smoke.vfxscale = vfxScale;
            smoke.speed = speed;
            smoke.enterfacingleft = this.facingleft;
            ps.vfxlist.add(smoke);
        }
    }

    @Override
    protected State selectAttackState(Playertest player) {
        int choice = attackCycle % 3;
        attackCycle++;
        return switch (choice) {
            case 0 -> enemyatkno1state;
            case 1 -> enemyatkno2state;
            default -> enemyatkno3state;
        };
    }
}
