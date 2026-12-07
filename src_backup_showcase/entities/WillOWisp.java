package entities;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import main.gamepanel;
import states.DeadState;
import states.HitState;

public class WillOWisp extends FlyingEnemy {

    public WillOWisp(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y - 70, width, height);
        GetImageClass imageLoader = new GetImageClass();

        BufferedImage[] flyFrames = imageLoader.loadWillOWispFly();
        BufferedImage[] attackFrames = imageLoader.loadWillOWispAttack();
        BufferedImage[] hurtFrames = imageLoader.loadWillOWispHurt();
        BufferedImage[] deathFrames = imageLoader.loadWillOWispDeath();

        this.scale = 1.45;
        this.speed = 3;
        this.flip = true;
        this.width = 66;
        this.height = 96;
        this.cbOffsetX = 12;
        this.cbOffsetY = 102;
        this.fleshnotsolid = true;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.aggroRange = 360;
        this.leashRange = 580;
        this.attackCooldownMax = 36;
        this.attackHitStart = 5;
        this.attackHitEnd = 8;
        this.attackFrameDelay = 3;

        this.tier = EnemyTier.NORMAL;
        this.stats.level = level;
        this.stats.initMonsterStats(level, 70, 18, 10, 1.0);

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
            if (currentstate.currentframe == 5 && !atkSfxPlayed && gp != null) {
                gp.playSound(SoundURL.WILLOWISP_ATK);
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
