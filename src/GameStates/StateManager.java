package GameStates;
import main.*;
import states.*;

import java.awt.Graphics;

import entities.*;
public class StateManager {
       public GameState currentstate;
       gamepanel gp;
       public StateManager(gamepanel gp){
              this.gp = gp;
              changeState(new PlayState(gp , this , "map1"));
       }
       public void changeState(GameState newstate){
              newstate.enter();
              currentstate = newstate;
       }
       public void update(){
              currentstate.update();
       }
       public void draw(Graphics g){
              currentstate.draw(g);  
       }

}
