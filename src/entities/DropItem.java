package entities;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.Random;
import javax.imageio.ImageIO;

import GameStates.PlayState;
import main.gamepanel;
import main.*;
import states.*;

public class DropItem extends Entity {
    int randomspawnXspeed;
    int randomspawnYspeed;
    int frictionCounter = 0;
    int startchasingdistant = 200;

    private static final Random rand = new Random();

    public boolean chaseplayer;
    public BufferedImage[] loadIdle() {return null;}

    public DropItem(gamepanel gp, int x, int y, int width, int height) {
        super(gp, x, y, width, height);
        this.scale = 3;

        this.randomspawnXspeed = rand.nextInt(20) - 10;
        if (this.randomspawnXspeed == 0) {
            this.randomspawnXspeed = rand.nextBoolean() ? 3 : -3;
        }

        this.randomspawnYspeed = -(rand.nextInt(7) + 12);

        this.verticalvelocity = this.randomspawnYspeed;
        changeState(fallstate);
    }

    @Override
    public void takeDamage(int dmg, Entity attacker, boolean spark , boolean needvfx) {}

    @Override
    public void update() {
        super.update();

        if (randomspawnXspeed != 0) {
            this.x = checkHorizontalPrediction(this.x + randomspawnXspeed);
            syncCollisionBox();

            frictionCounter++;
            int frictionRate = isGrounded() ? 2 : 6;

            if (frictionCounter >= frictionRate) {
                if (randomspawnXspeed > 0) {
                    randomspawnXspeed--;
                } else if (randomspawnXspeed < 0) {
                    randomspawnXspeed++;
                }
                frictionCounter = 0;
            }
        }
        
    }

    @Override
    public void draw(Graphics g) {
        super.draw(g);
        if (showcollisionbox)
            drawCollisionBox(g);
    }

    public void chasePlayer(Playertest p){
        int X = (p.collisionbox.x*2 + p.collisionbox.width)/2;
        int Y = (p.collisionbox.y*2 + p.collisionbox.height)/2;
        int coinx = (this.collisionbox.x*2 + this.collisionbox.width)/2;
        int coiny = (this.collisionbox.y*2 + this.collisionbox.height)/2;
        
        long dx = coinx - X;
        long dy = coiny - Y;
        long distSq = dx * dx + dy * dy;
        long threshold = (long) startchasingdistant * startchasingdistant;

        if(distSq < threshold){
            startchasingdistant = 1000;
            int horizontalchasing = (X - coinx)/15;
            int verticalchasing = (Y - coiny)/5;
            this.x += horizontalchasing; 
            this.y += verticalchasing;
            this.syncCollisionBox();
        }
    }
    public void collectFuct(Playertest p){}
}