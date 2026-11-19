package entities;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import main.gamepanel;
import states.*;

public class Slime extends Enemy {

    public Slime(gamepanel gp, int x, int y, int width, int height, int level) {
        super(gp, x, y, width, height);

        // All Slime sheets are single-row strips of 156x156 frames.
        BufferedImage[] idleFrames = FlyingEnemy.safeFallback(
                FlyingEnemy.loadSheet("/Enemies/Slime/idle.png", 14), null);
        BufferedImage[] walkFrames = FlyingEnemy.safeFallback(
                FlyingEnemy.loadSheet("/Enemies/Slime/walk.png", 6), idleFrames);
        BufferedImage[] attackFrames = FlyingEnemy.safeFallback(
                FlyingEnemy.loadSheet("/Enemies/Slime/attack.png", 19), idleFrames);
        BufferedImage[] hurtFrames = FlyingEnemy.safeFallback(
                FlyingEnemy.loadSheet("/Enemies/Slime/hurt.png", 3), idleFrames);
        BufferedImage[] deathFrames = FlyingEnemy.safeFallback(
                FlyingEnemy.loadSheet("/Enemies/Slime/death.png", 11), idleFrames);

        idlestate = new IdleState(this, idleFrames);
        fallstate = new FallState(this, idleFrames);
        walkstate = new WalkState(this, walkFrames);
        atkno1state = new AtkNo1State(this, attackFrames);
        atkno1state.attackSound = SoundURL.SLIME_ATTACK;
        hitstate = new HitState(this, hurtFrames);
        deadstate = new DeadState(this, deathFrames);

        atkno1state.slowness = 3;

        this.scale = 2;

        // Collision box matches the visible slime body, not the 156x156 frame.
        this.width = 80;
        this.height = 40;

        // Frame is 156x156. Visible body spans x[56..99], y[..86].
        // offsetX = (80 - 156*2) / 2 = -116
        // offsetY = (156 - 86 - 1) * 2 = 138  (visible bottom lands on the feet line)
        this.spriteOffsetX = -116;
        this.spriteOffsetY = 138;

        this.showcollisionbox = false;
        this.showhitbox = false;
        this.flip = true;
        fleshnotsolid = true;
        this.stats.hitrange = 15;
        this.stats.initMonsterStats(level, 100, 8, 2, 1.0);

        changeState(idlestate);
    }

    @Override
    public void update() {
        super.update();
        // AtkNo1State shifts left-facing attacks by -100; Rat-style enemies reset it.
        atkno1state.xOffset = 0;
    }

    @Override
    public void draw(Graphics g) {
        super.draw(g);
        if (showcollisionbox)
            drawCollisionBox(g);
    }

}
