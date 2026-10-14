package entities;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import javax.imageio.ImageIO;

import main.gamepanel;
import main.*;
import states.*;

public class Dummy extends Entity {
    public BufferedImage[] loadDummyIdle() {
        BufferedImage[] frames = new BufferedImage[1];
        try {
            BufferedImage sheet = ImageIO.read(getClass().getResourceAsStream("/Enemies/dummy/IDLE.png"));
            frames[0] = sheet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return frames;
    }

    public BufferedImage[] loadDummyHit() {
        BufferedImage[] frames = new BufferedImage[7];
        try {
            BufferedImage sheet = ImageIO.read(getClass().getResourceAsStream("/Enemies/dummy/HIT.png"));
            int frameWidth = sheet.getWidth() / 7; // Cắt đều 7 mảnh
            int frameHeight = sheet.getHeight();
            for (int i = 0; i < 7; i++) {
                frames[i] = sheet.getSubimage(i * frameWidth, 0, frameWidth, frameHeight);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return frames;
    }

    public BufferedImage[] loadDummyDead() {
        BufferedImage[] frames = new BufferedImage[9];
        try {
            BufferedImage sheet = ImageIO.read(getClass().getResourceAsStream("/Enemies/dummy/BREAKING.png"));
            int frameWidth = sheet.getWidth() / 9;// Cắt đều 11 mảnh
            int frameHeight = sheet.getHeight();
            for (int i = 0; i < 9; i++) {
                frames[i] = sheet.getSubimage(i * frameWidth, 0, frameWidth, frameHeight);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return frames;
    }

    public Dummy(gamepanel gp, int x, int y, int width, int height) {
        super(gp, x, y, width, height);
        GetImageClass imageLoader = new GetImageClass();
        idlestate = new IdleState(this, loadDummyIdle());
        fallstate = new FallState(this, loadDummyIdle());
        hitstate = new HitState(this, loadDummyHit());
        deadstate = new DeadState(this, loadDummyDead());
        this.scale = 3;
        changeState(idlestate);
        this.width = 100;
        this.height = 120;
        stats.basemaxhp = 200;
        stats.hp = stats.basemaxhp;
        this.showcollisionbox = false;
        this.spriteOffsetX = -70;
        this.spriteOffsetY = 13;
        fleshnotsolid = false;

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