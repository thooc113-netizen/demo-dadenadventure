package entities;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import javax.imageio.ImageIO;

import main.gamepanel;
import main.*;
import states.*;
public class Rat extends Entity {

    public Rat(gamepanel gp, int x, int y, int width, int height , int level) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();
        idlestate = new IdleState(this, imageLoader.loadRatIdle() );
        fallstate = new FallState(this, imageLoader.loadRatIdle());
        atkno1state = new AtkNo1State(this, imageLoader.loadRatAttackBite());
        deadstate = new DeadState(this, imageLoader.loadRatDeath());
        hitstate  = new HitState(this , imageLoader.loadRatHurt());
        //hit_vfxFrames = imageLoader.loadHitVFXShine();
        this.scale = 3;
        changeState(idlestate);
        this.width = 110;
        this.height = 60;
        stats.basemaxhp = 200;
        stats.hp = stats.basemaxhp;
        this.showcollisionbox = false;
        this.spriteOffsetX = -50;
        this.spriteOffsetY = 75;
        this.stats.defmod = 0.5;
        this.stats.level = level;
        fleshnotsolid = true;
    }

    @Override
    public void update() {
        super.update();
    }

    @Override
    public void draw(Graphics g) {
        super.draw(g);
        if (showcollisionbox)
            drawCollisionBox(g);
    }

}
