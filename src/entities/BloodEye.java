package entities;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import main.gamepanel;
import states.DeadState;
import states.HitState;

public class BloodEye extends FlyingEnemy {

    public BloodEye(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y - 75, width, height);
        GetImageClass imageLoader = new GetImageClass();

        BufferedImage[] flyFrames = imageLoader.loadBloodEyeFlight();
        BufferedImage[] attackFrames = imageLoader.loadBloodEyeAttack();
        BufferedImage[] hurtFrames = imageLoader.loadBloodEyeTakeHit();
        BufferedImage[] deathFrames = imageLoader.loadBloodEyeDeath();

        this.scale = 1.4;
        this.speed = 4;
        this.flip = true;
        this.width = 64;
        this.height = 58;
        this.cbOffsetX = 24;
        this.cbOffsetY = 8;
        this.fleshnotsolid = true;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.aggroRange = 360;
        this.leashRange = 600;
        this.attackCooldownMax = 30;
        this.attackHitStart = 7;
        this.attackHitEnd = 11;
        this.attackFrameDelay = 3;

        this.tier = EnemyTier.NORMAL;
        this.stats.level = level;
        this.stats.initMonsterStats(level, 80, 17, 9, 1.05);

        this.idlestate = new FlyIdleState(this, flyFrames);
        this.flyState = this.idlestate;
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
                gp.playSound(SoundURL.BLOOD_EYE_ATK);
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
