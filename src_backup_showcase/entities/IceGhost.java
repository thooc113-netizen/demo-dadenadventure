package entities;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import main.gamepanel;
import states.DeadState;
import states.HitState;

public class IceGhost extends FlyingEnemy {

    public IceGhost(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();

        BufferedImage[] flyFrames = imageLoader.loadIceGhostFly();
        BufferedImage[] attackFrames = imageLoader.loadIceGhostAttack1();
        BufferedImage[] hurtFrames = imageLoader.loadIceGhostHurt();
        BufferedImage[] deathFrames = imageLoader.loadIceGhostDie();

        this.scale = 1.25;
        this.speed = 3;
        this.flip = false;
        this.width = 64;
        this.height = 76;
        this.cbOffsetX = 36;
        this.cbOffsetY = 16;
        this.fleshnotsolid = true;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.aggroRange = 380;
        this.leashRange = 620;
        this.attackCooldownMax = 34;
        this.attackHitStart = 8;
        this.attackHitEnd = 13;
        this.attackFrameDelay = 3;

        this.tier = EnemyTier.NORMAL;
        this.stats.level = level;
        this.stats.initMonsterStats(level, 95, 20, 12, 1.0);

        this.idlestate = new FlyIdleState(this, imageLoader.loadIceGhostIdleFly());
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
            if (currentstate.currentframe == 8 && !atkSfxPlayed && gp != null) {
                gp.playSound(SoundURL.ICE_GHOST_ATK);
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
