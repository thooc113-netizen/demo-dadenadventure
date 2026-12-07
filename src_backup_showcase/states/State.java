package states;
import entities.*;
import states.*;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public abstract class State {
    protected Entity e;
    public int currentframe = 0;
    public int yOffset = 0;
    public int xOffset = 0;
    public Rectangle hitbox;
    public float dmgmulti = 1;
    public int  shakeintensity;
    public int knockbackintensity;
    public int knockbackintensitybutvertical;
    public int selfKnockback = 0;
    public int shaketime = 4;
    public double  slowness = 2;
    public boolean abletoshakehorizontally;
    public boolean abletoshakevertically;
    public int staminaConsume = 0;
    public int collisionWidth = 48;
    public int collisionHeight = 104;
    public GetImageClass imageloader = new GetImageClass();
    public BufferedImage[] hitvfx;

    public State(Entity e) {
        this.e = e;
        if(e instanceof Playertest )
        this.slowness = 3;
    }
    public void createSymmetricHitbox(int rangeReach, int extraHeight) {
        int h = e.collisionbox.height + extraHeight;
        int yPos = e.y - h;
        int backOverlap = 20;
        int totalWidth = rangeReach + backOverlap;

        if (e.facingleft) {
            hitbox = new Rectangle(e.centerX - rangeReach, yPos, totalWidth, h);
        } else {
            hitbox = new Rectangle(e.centerX - backOverlap, yPos, totalWidth, h);
        }
    }

    public void enter() {}
    public void exit() {}
    public abstract void update();
    public abstract BufferedImage getCurrentFrame();
}
