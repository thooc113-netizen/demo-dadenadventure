package states;
import entities.*;
import states.*;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

public abstract class State {
    protected Entity e;
    public int yOffset = 0; 
    public int xOffset = 0;
    public Rectangle hitbox;
    public float dmgmulti = 1;
    public int  shakeintensity;
    public int knockbackintensity;
    public int knockbackintensitybutvertical;
    public int shaketime = 4;
    public boolean abletoshakehorizontally;
    public boolean abletoshakevertically;

    public State(Entity e) {
        this.e = e;
    }

    public void enter() {}
    public void exit() {}
    public abstract void update();
    public abstract BufferedImage getCurrentFrame(); 
}