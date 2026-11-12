package GameStates;
import main.*;
import states.*;

import java.awt.Graphics;
import java.awt.Graphics2D;

import entities.*;
public abstract class GameState {
    StateManager smg;
    public gamepanel gp;
    GameState(StateManager smg , gamepanel gp){
        this.smg = smg;
        this.gp = gp;
    }
    public void enter(){};
    public void update(){};
    public void draw(Graphics g){}
}
