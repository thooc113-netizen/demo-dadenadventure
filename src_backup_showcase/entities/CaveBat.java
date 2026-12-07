package entities;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import main.gamepanel;
import states.DeadState;
import states.HitState;

public class CaveBat extends FlyingEnemy {

    public CaveBat(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y - 90, width, height);
        GetImageClass imageLoader = new GetImageClass();

        BufferedImage[] flyFrames = imageLoader.loadCaveBatFly();
        BufferedImage[] attackFrames = imageLoader.loadCaveBatAttack1();
        BufferedImage[] hurtFrames = imageLoader.loadCaveBatHurt();
        BufferedImage[] deathFrames = imageLoader.loadCaveBatDie();

        this.scale = 2.4;
        this.speed = 3;
        this.flip = false;
        this.width = 76;
        this.height = 62;
        this.cbOffsetX = 20;
        this.cbOffsetY = 90;
        this.fleshnotsolid = true;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.aggroRange = 340;
        this.leashRange = 560;
        this.attackCooldownMax = 34;
        this.attackHitStart = 7;
        this.attackHitEnd = 12;
        this.attackFrameDelay = 3;

        this.tier = EnemyTier.NORMAL;
        this.stats.level = level;
        this.stats.initMonsterStats(level, 70, 15, 8, 1.0);

        this.idlestate = new FlyIdleState(this, imageLoader.loadCaveBatIdleFly());
        this.flyState = new FlyIdleState(this, flyFrames);
        this.attackState = new FlyAttackState(this, safeFallback(attackFrames, flyFrames));
        this.hitstate = new HitState(this, safeFallback(hurtFrames, flyFrames));
        this.deadstate = new DeadState(this, safeFallback(deathFrames, flyFrames));
        this.deadstate.yOffset = 0;

        this.flyToFallState = new FrameState(this, safeFallback(hurtFrames, flyFrames), 3, false,
            () -> transitionState(FlyingState.FALLING)
        );
        this.fallingState = new FrameState(this, safeFallback(hurtFrames, flyFrames), 3, true, null);

        transitionState(FlyingState.FLYING);
        syncCollisionBox();
        refreshCenter();
    }

    private boolean atkSfxPlayed = false;

    @Override
    public void update() {
        super.update();
        if (!active || currentstate == null) return;
        if (currentstate == attackState) {
            if (currentstate.currentframe == 7 && !atkSfxPlayed && gp != null) {
                gp.playSound(SoundURL.CAVE_BAT_ATK);
                atkSfxPlayed = true;
            }
        } else {
            atkSfxPlayed = false;
        }
    }

    @Override
    public void draw(Graphics g) {
        super.draw(g);
    }
}
