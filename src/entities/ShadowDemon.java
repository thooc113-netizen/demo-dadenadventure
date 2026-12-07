package entities;

import main.gamepanel;
import states.DeadState;
import states.EnemyAtkNo1State;
import states.FallState;
import states.HitState;
import states.IdleState;
import states.State;
import states.WalkState;

public class ShadowDemon extends Enemy {
    public enum ShadowDemonAtkPattern {
        SHADOW_COMBO
    }

    private ShadowDemonAtkPattern currentPattern = ShadowDemonAtkPattern.SHADOW_COMBO;
    private int meleeRange = 165;
    private boolean enraged = false;
    private boolean stunnedThisPhase = false;
    private int lastAtkSfxFrame = -1;

    public ShadowDemon(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        idlestate = new IdleState(this, imageLoader.loadShadowDemonIdle());
        idlestate.slowness = 3.0;

        fallstate = new FallState(this, imageLoader.loadShadowDemonIdle());

        walkstate = new WalkState(this, imageLoader.loadShadowDemonRun());
        walkstate.slowness = 3.0;
        walkstate.yOffset = 18;

        hitstate = new HitState(this, imageLoader.loadShadowDemonHit());
        hitstate.slowness = 2.5;

        deadstate = new DeadState(this, imageLoader.loadShadowDemonDeath());
        deadstate.slowness = 4.0;

        float[] comboDmg = new float[28];
        for (int i = 5; i <= 10; i++) comboDmg[i] = 1.25f;
        for (int i = 18; i <= 21; i++) comboDmg[i] = 1.65f;
        enemyatkno1state = new EnemyAtkNo1State(
        this,
        imageLoader.loadShadowDemonCombo(),
        new int[] { 5, 6, 7, 8, 9, 10, 18, 19, 20, 21 },
        comboDmg,
        245, 30,
        4.2, 1.35f
        );
        enemyatkno1state.knockbackintensity = 8;
        enemyatkno1state.shakeintensity = 7;
        enemyatkno1state.shaketime = 6;

        this.tier = EnemyTier.BOSS;
        this.flip = true;
        this.scale = 0.95;
        this.width = 100;
        this.height = 230;
        this.walkspeed = 7;
        this.fleshnotsolid = false;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.patrolRadius = 260;
        this.aggroRadius = 720;
        this.leashRadius = 1100;
        this.attackRange = meleeRange;
        this.facingDeadzone = 14;
        this.windupDuration = 0;
        this.attackCooldownMax = 32;
        this.recoverDuration = 6;

        this.stats.level = level;
        this.stats.initMonsterStats(level, 420, 52, 38, 1.0);
        this.stats.unitBaseEnergyShield = 150;
        this.stats.recalculateMonsterStats();
        this.stats.energyshield = this.stats.maxenergyshield;

        changeState(idlestate);
    }

    @Override
    public void update() {
        super.update();
        if (!active || currentstate == null) return;

        if (currentstate == enemyatkno1state) {
            int f = enemyatkno1state.currentframe;
            enemyatkno1state.yOffset = (f <= 4) ? 16 : 0;
            if (f != lastAtkSfxFrame) {
                if (f == 5 && gp != null) gp.playSound(SoundURL.SHADOW_DEMON_ATK1);
                else if (f == 18 && gp != null) gp.playSound(SoundURL.SHADOW_DEMON_ATK2);
                lastAtkSfxFrame = f;
            }
        } else {
            lastAtkSfxFrame = -1;
        }

        if (currentstate == enemyatkno1state && enemyatkno1state.hitbox != null) {
            Playertest player = getPlayer();
            if (player != null && !stunnedThisPhase && this.hitlist.contains(player)) {
                stunnedThisPhase = true;
                if (player.statusmng != null && player.statusmng.stun != null) {
                    player.statusmng.trigger(player.statusmng.stun, this, 45);
                }
            }
        } else {
            stunnedThisPhase = false;
        }

        if (!enraged && stats.basemaxhp > 0 && stats.hp * 2 <= stats.basemaxhp) {
            enraged = true;
            this.walkspeed = 8;
            this.attackCooldownMax = 16;
            this.recoverDuration = 3;
            this.stats.haste *= 1.1;
        }
    }

    @Override
    protected State selectAttackState(Playertest player) {
        currentPattern = ShadowDemonAtkPattern.SHADOW_COMBO;
        return enemyatkno1state;
    }
}
