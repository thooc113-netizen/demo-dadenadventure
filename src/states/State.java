package states;
import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public abstract class State {
    protected Entity e;
    public int yOffset = 0; 
    public int xOffset = 0;

    public State(Entity e) {
        this.e = e;
    }

    public void enter() {}
    public void exit() {}
    public abstract void update();
    public abstract BufferedImage getCurrentFrame(); 
}