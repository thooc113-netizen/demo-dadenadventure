package entities;

import java.awt.image.BufferedImage;
import main.gamepanel;
import states.DeadState;
import states.EnemyAtkNo1State;
import states.FallState;
import states.HitState;
import states.IdleState;
import states.State;
import states.WalkState;

public class Mushroom extends Enemy {
    public enum MushroomAtkState {
        HEADBUTT
    }

    private MushroomAtkState currentAtk = MushroomAtkState.HEADBUTT;
    private final State stunAnimState;
    private boolean atkSfxPlayed = false;

    public Mushroom(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        BufferedImage[] idleFrames = imageLoader.loadMushroomIdle();
        idlestate = new IdleState(this, idleFrames);
        fallstate = new FallState(this, idleFrames);
        walkstate = new WalkState(this, imageLoader.loadMushroomRun());
        hitstate = new HitState(this, imageLoader.loadMushroomHurt());
        deadstate = new DeadState(this, imageLoader.loadMushroomDeath());
        stunAnimState = new MushroomStunState(this, imageLoader.loadMushroomStun());
        enemyatkno1state = new EnemyAtkNo1State(
        this,
        imageLoader.loadMushroomAttack(),
        new int[] { 5, 6, 7 },
        null,
        118, 12,
        2.8, 1.3f
        );
        enemyatkno1state.knockbackintensity = 8;

        this.scale = 3;
        this.width = 72;
        this.height = 78;
        this.speed = 3;
        this.fleshnotsolid = true;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.aggroRadius = 480;
        this.leashRadius = 820;
        this.attackRange = 56;
        this.windupDuration = 3;
        this.attackCooldownMax = 34;
        this.recoverDuration = 7;

        this.tier = EnemyTier.NORMAL;
        this.stats.level = level;
        this.stats.initMonsterStats(level, 125, 21, 20, 1.0);

        changeState(idlestate);
    }

    @Override
    protected State selectAttackState(Playertest player) {
        currentAtk = MushroomAtkState.HEADBUTT;
        return enemyatkno1state;
    }

    @Override
    protected void updateAttack(Playertest player) {
        switch (currentAtk) {
            case HEADBUTT -> {
                if (currentstate != enemyatkno1state) {
                    attackCooldownTimer = attackCooldownMax;
                    recoverTimer = recoverDuration;
                    aiState = AIState.RECOVER;
                    changeState(idlestate);
                }
            }
        }
    }

    @Override
    public void update() {
        super.update();
        if (!active || currentstate == deadstate) return;
        if (currentstate == enemyatkno1state) {
            if (currentstate.currentframe == 4 && !atkSfxPlayed && gp != null) {
                gp.playSound(SoundURL.MUSHROOM_ATTACK);
                atkSfxPlayed = true;
            }
        } else {
            atkSfxPlayed = false;
        }
        if (statusmng != null && statusmng.stun != null && statusmng.stun.active) {
            if (currentstate != stunAnimState) {
                changeState(stunAnimState);
                if (gp != null) gp.playSound(SoundURL.MUSHROOM_STUN);
            }
        }
    }

    private static class MushroomStunState extends State {
        private final BufferedImage[] frames;
        private int tickCount = 0;

        public MushroomStunState(Entity e, BufferedImage[] frames) {
            super(e);
            this.frames = frames;
        }

        @Override
        public void enter() {
            currentframe = 0;
            tickCount = 0;
        }

        @Override
        public void update() {
            if (frames == null || frames.length == 0) return;
            if (++tickCount >= 4) {
                tickCount = 0;
                currentframe = (currentframe + 1) % frames.length;
            }
            if (e.statusmng == null || e.statusmng.stun == null || !e.statusmng.stun.active) {
                e.changeState(e.idlestate);
            }
        }

        @Override
        public BufferedImage getCurrentFrame() {
            return (frames != null && frames.length > 0) ? frames[currentframe] : null;
        }
    }
}
