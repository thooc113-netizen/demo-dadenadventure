package entities;

import GameStates.PlayState;
import java.awt.Color;
import java.awt.image.BufferedImage;
import main.gamepanel;
import states.ActionState;
import states.DeadState;
import states.EnemySpellAtkNo1State;
import states.FallState;
import states.HitState;
import states.IdleState;
import states.State;
import states.WalkState;

public class Broco extends Enemy {

    private final ActionState meleeComboState;
    private final ActionState blockState;
    private final ActionState counterState;
    private final EnemySpellAtkNo1State plasmaCannonState;

    private final BufferedImage[] groundSmokeFrames;
    private int lastWalkSmokeFrame = -1;
    private boolean deathSmokeSpawned = false;

    private int meleeRange = 275;
    private int spellRange = 650;
    private int spellCooldownMax = 75;
    private int spellCooldownTimer = 0;

    private int blockCooldownMax = 210;
    private int blockCooldownTimer = 0;
    private int blockedDamageAccum = 0;
    private boolean counterStarted = false;
    private boolean enraged = false;

    public Broco(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        idlestate = new IdleState(this, imageLoader.loadBossIdle());
        idlestate.slowness = 3;
        fallstate = new FallState(this, imageLoader.loadBossIdle());
        walkstate = new WalkState(this, imageLoader.loadBossWalk());
        walkstate.slowness = 3;
        hitstate = new HitState(this, imageLoader.loadBossHurt());
        hitstate.slowness = 2;
        deadstate = new DeadState(this, imageLoader.loadBossDeath());
        deadstate.slowness = 6;

        float[] phaseDmg = new float[89];
        phaseDmg[10] = 1.0f;
        phaseDmg[24] = 1.15f;
        phaseDmg[38] = phaseDmg[39] = phaseDmg[40] = 1.35f;
        phaseDmg[60] = phaseDmg[61] = phaseDmg[62] = 1.75f;
        meleeComboState = new ActionState(
            this,
            imageLoader.loadBossAttack(),
            new int[] { 10, 24, 38, 39, 40, 60, 61, 62 },
            phaseDmg,
            350, 36, 1.5, 1.15f
        )
        .knockback(8)
        .shake(6, 7)
        .onFrame(6, () -> { if (this.gp != null) this.gp.playSound(SoundURL.BROCO_ATK1_1); })
        .onFrame(20, () -> { if (this.gp != null) this.gp.playSound(SoundURL.BROCO_ATK1_2); })
        .onFrame(36, () -> { if (this.gp != null) this.gp.playSound(SoundURL.BROCO_ATK1_3); })
        .onFrame(59, () -> { if (this.gp != null) this.gp.playSound(SoundURL.BROCO_SLAM); });

        blockState = new ActionState(this, imageLoader.loadBossBlock(), 6.0)
            .holdForTicks(120);

        float[] counterPhaseDmg = new float[29];
        counterPhaseDmg[12] = counterPhaseDmg[13] = 1.85f;
        counterPhaseDmg[14] = counterPhaseDmg[15] = counterPhaseDmg[16] = 1.55f;
        counterState = new ActionState(
            this,
            imageLoader.loadBossCounter(),
            new int[] { 12, 13, 14, 15, 16 },
            counterPhaseDmg,
            340, 36, 2.0, 1.65f
        )
        .knockback(18)
        .shake(14, 12)
        .onFrame(10, () -> { if (this.gp != null) this.gp.playSound(SoundURL.BROCO_SPELL_CHARGE); })
        .onFrame(12, () -> { if (this.gp != null) this.gp.playSound(SoundURL.BROCO_ATK1_3); })
        .onComplete(() -> {
            this.ishitted = false;
            this.counterStarted = false;
        });

        plasmaCannonState = new EnemySpellAtkNo1State(
            this,
            imageLoader.loadBossSpellCast(),
            imageLoader.loadBossBullet(),
            imageLoader.loadBossBulletDecay(),
            new int[] { 14 },
            120, -24,
            200, 110, 26.0,
            160, 150, new Color(110, 255, 80), 1.5
        );
        plasmaCannonState.decayScale = 1.15;
        plasmaCannonState.decayDelay = 1;
        plasmaCannonState.projStunDuration = 55;
        plasmaCannonState.projKnockback = 18;
        plasmaCannonState.projShakeDuration = 14;
        plasmaCannonState.projShakeIntensity = 12;
        enemyspellatkno1state = plasmaCannonState;

        this.groundSmokeFrames = imageLoader.loadSmoke2Platformer();

        this.tier = EnemyTier.BOSS;
        this.flip = false;
        this.scale = 1;
        this.width = 110;
        this.height = 160;
        this.walkspeed = 6;
        this.fleshnotsolid = false;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.patrolRadius = 220;
        this.aggroRadius = 640;
        this.leashRadius = 1000;
        this.attackRange = meleeRange;
        this.facingDeadzone = 16;
        this.windupDuration = 2;
        this.attackCooldownMax = 30;
        this.recoverDuration = 6;

        this.stats.level = level;
        this.stats.initMonsterStats(level, 280, 44, 35, 0.85);
        this.stats.unitBaseEnergyShield = 110;
        this.stats.recalculateMonsterStats();
        this.stats.energyshield = this.stats.maxenergyshield;

        changeState(idlestate);
    }

    @Override
    public void takeDamage(int damage, Entity attacker, boolean spark, boolean needvfx) {
        if (currentstate == blockState && active && stats.hp > 0 && currentstate != deadstate) {
            this.ishitted = true;
            blockedDamageAccum += Math.max(0, damage);

            if (gp != null) {
                gp.playSound(SoundURL.SOLID_HIT);
                gp.playSound(SoundURL.SHIELD_BLOCK);
                gp.triggerCameraShake(14, 16, true, true);
            }

            if (attacker != null) {
                int dir = (attacker.centerX < this.centerX) ? -1 : 1;
                attacker.knockbackVelocity = dir * 24;
                if (attacker.statusmng != null && attacker.statusmng.stun != null) {
                    attacker.statusmng.trigger(attacker.statusmng.stun, this, 90);
                }
            }

            if (!counterStarted) {
                startCounter(attacker instanceof Playertest ? (Playertest) attacker : getPlayer());
            }
            return;
        }
        super.takeDamage(damage, attacker, spark, needvfx);
    }

    private void startCounter(Playertest player) {
        counterStarted = true;
        faceTargetWithDeadzone(player);
        float bonusMulti = Math.min(1.25f, blockedDamageAccum / 120.0f);
        if (counterState.frameDmgMulti != null) {
            counterState.frameDmgMulti[12] = 1.85f + bonusMulti;
            counterState.frameDmgMulti[13] = 1.85f + bonusMulti;
            counterState.frameDmgMulti[14] = 1.55f + bonusMulti * 0.75f;
            counterState.frameDmgMulti[15] = 1.55f + bonusMulti * 0.75f;
            counterState.frameDmgMulti[16] = 1.55f + bonusMulti * 0.75f;
        }
        aiState = AIState.ATTACK;
        changeState(counterState);
    }

    private int lastSpellSfxFrame = -1;

    @Override
    public void update() {
        super.update();
        if (!active || currentstate == null) return;

        if (currentstate == plasmaCannonState && gp != null) {
            int f = currentstate.currentframe;
            if (f != lastSpellSfxFrame) {
                if (f == 0) {
                    gp.playSound(SoundURL.BROCO_SPELL_CHARGE);
                    lastSpellSfxFrame = f;
                } else if (f == 14) {
                    gp.playSound(SoundURL.BROCO_SPELL_FIRE);
                    lastSpellSfxFrame = f;
                }
            }
        } else {
            lastSpellSfxFrame = -1;
        }

        if (currentstate == walkstate && isGrounded()) {
            int f = walkstate.currentframe;
            if ((f == 8 || f == 20) && f != lastWalkSmokeFrame) {
                lastWalkSmokeFrame = f;
                spawnGroundSmoke(this.centerX + (facingleft ? -50 : 50), this.y - 12, 1.5, 5);
            } else if (f != 8 && f != 20) {
                lastWalkSmokeFrame = -1;
            }
        } else {
            lastWalkSmokeFrame = -1;
        }

        if (currentstate == deadstate) {
            if (deadstate.currentframe == 16 && !deathSmokeSpawned) {
                deathSmokeSpawned = true;
                spawnGroundSmoke(this.centerX, this.y - 18, 2.0, 5);
            }
            return;
        } else {
            deathSmokeSpawned = false;
        }

        if (spellCooldownTimer > 0) spellCooldownTimer--;
        if (blockCooldownTimer > 0) blockCooldownTimer--;

        if (!enraged && stats.basemaxhp > 0 && stats.hp * 2 <= stats.basemaxhp) {
            enraged = true;
            this.attackCooldownMax = 18;
            this.spellCooldownMax = 45;
            this.blockCooldownMax = 135;
            this.recoverDuration = 4;
            this.windupDuration = 1;
            this.stats.haste *= 1.25;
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
    protected boolean isPlayerInAttackRange(Playertest player) {
        if (player == null || player.collisionbox == null || this.collisionbox == null) return false;
        int dx = Math.abs(player.centerX - this.centerX);
        int dy = Math.abs(player.centerY - this.centerY);
        if (dx <= meleeRange && dy <= 100) return true;
        if (spellCooldownTimer <= 0 && dx <= spellRange && dy <= 110 && hasLineOfSight(player)) return true;
        return false;
    }

    @Override
    protected State selectAttackState(Playertest player) {
        int dx = (player != null) ? Math.abs(player.centerX - this.centerX) : 0;
        if (dx <= meleeRange) {
            if (blockCooldownTimer <= 0 && Math.random() < 0.30) {
                blockCooldownTimer = blockCooldownMax;
                this.ishitted = false;
                blockedDamageAccum = 0;
                counterStarted = false;
                return blockState;
            }
            if (spellCooldownTimer <= 0 && dx > 75 && Math.random() < 0.25) {
                spellCooldownTimer = spellCooldownMax;
                return plasmaCannonState;
            }
            return meleeComboState;
        }
        spellCooldownTimer = spellCooldownMax;
        return plasmaCannonState;
    }
}
