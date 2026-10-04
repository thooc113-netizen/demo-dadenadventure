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
            BufferedImage sheet = ImageIO.read(getClass().getResourceAsStream("/dummy/IDLE.png"));
            frames[0] = sheet;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return frames;
    }

    public BufferedImage[] loadDummyHit() {
        BufferedImage[] frames = new BufferedImage[7];
        try {
            BufferedImage sheet = ImageIO.read(getClass().getResourceAsStream("/dummy/HIT.png"));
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
            BufferedImage sheet = ImageIO.read(getClass().getResourceAsStream("/dummy/BREAKING.png"));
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
        int collisionboxX = this.x;
        int collisionboxY = this.y - 120;
        int collisionboxWidth = 100;
        int collisionboxHeight = 120;
        collisionbox = new Rectangle(collisionboxX, collisionboxY, collisionboxWidth, collisionboxHeight);
        basemaxhp = 100000;
        hp = basemaxhp;
        this.showcollisionbox = true;

    }



    @Override
    public void update() {
        super.update();
        if (currentstate == walkstate && facingleft == true) {
            collisionbox.x = this.x - 10;
            collisionbox.width = 100;
            collisionbox.height = 120;
        } else if (currentstate == walkstate && facingleft == false) {
            collisionbox.x = this.x;
            collisionbox.width = 100;
            collisionbox.height = 120;
        } else {
            collisionbox.x = this.x + 70;
            collisionbox.y = this.y - 190;
            collisionbox.width = 100;
            collisionbox.height = 130;
        }
    }

    @Override
    public void draw(Graphics g) {
        super.draw(g);
        if (showcollisionbox)
            drawCollisionBox(g);
    }

}