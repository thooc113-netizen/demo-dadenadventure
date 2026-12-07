package entities;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import main.gamepanel;
import states.DeadState;
import states.HitState;

public class Bat extends FlyingEnemy {
    public Bat(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);

        BufferedImage[] flyFrames = loadSheet("/Enemies/Bat/fly.png", 11);
        BufferedImage[] attackFrames = loadSheet("/Enemies/Bat/attack.png", 11);
        BufferedImage[] hurtFrames = loadSheet("/Enemies/Bat/hurt.png", 3);
        BufferedImage[] deathFrames = loadSheet("/Enemies/Bat/death.png", 4);
        BufferedImage[] fallFrames = loadSheet("/Enemies/Bat/fall.png", 5);
        BufferedImage[] flyToFallFrames = loadSheet("/Enemies/Bat/fly-to-fall.png", 3);

        this.scale = 2;
        this.speed = 3;
        this.width = 80;
        this.height = 55;
        this.cbOffsetX = 82;
        this.cbOffsetY = 95;
        this.flip = true;
        this.fleshnotsolid = true;
        this.showcollisionbox = false;
        this.showhitbox = false;

        this.aggroRange = 320;
        this.leashRange = 540;
        this.attackCooldownMax = 34;

        this.tier = EnemyTier.NORMAL;
        this.stats.level = level;
        this.stats.initMonsterStats(level, 65, 14, 8, 1.0);

        this.idlestate = new FlyIdleState(this, flyFrames);
        this.flyState = this.idlestate;
        this.attackState = new FlyAttackState(this, safeFallback(attackFrames, flyFrames));
        this.hitstate = new HitState(this, safeFallback(hurtFrames, flyFrames));
        this.deadstate = new DeadState(this, safeFallback(deathFrames, flyFrames));
        this.deadstate.yOffset = 0;

        this.flyToFallState = new FrameState(this, safeFallback(flyToFallFrames, flyFrames), 6, false,
        () -> transitionState(FlyingState.FALLING)
        );
        this.fallingState = new FrameState(this, safeFallback(fallFrames, flyFrames), 5, true, null);

        transitionState(FlyingState.FLYING);
        syncCollisionBox();
        refreshCenter();
    }

    private int atkSfxTicks = 0;

    @Override
    public void update() {
        super.update();
        if (currentstate == attackState) {
            if (atkSfxTicks == 12 && gp != null) {
                gp.playSound(SoundURL.BAT_ATTACK);
            }
            atkSfxTicks++;
        } else {
            atkSfxTicks = 0;
        }
    }

    @Override
    public void draw(Graphics g) {
        super.draw(g);
    }
}
