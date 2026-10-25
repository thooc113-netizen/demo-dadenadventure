package GameStates;
import main.*;
import states.*;

import java.awt.Graphics;

import entities.*;
public class StateManager {
       public GameState currentstate;
       public GameState previousstate;
       public GameState playstate;
       public InventoryState inventoryState;
       public SpotifyState spotifyState;
       gamepanel gp;
       public StateManager(gamepanel gp){
              this.gp = gp;
              playstate = new PlayState(gp , this);
              spotifyState = new SpotifyState(this , gp);
              inventoryState = new InventoryState(this , gp , ((PlayState)playstate).player);
              changeState(playstate);
       }
       public void changeState(GameState newstate){
              newstate.enter();
              previousstate = currentstate;
              currentstate = newstate;
       }
       public void update(){
              if(currentstate instanceof SpotifyState){
              if(gp.keyHandler.esc == true){
              currentstate = playstate;
              gp.keyHandler.esc = false;
              }
              }
              else{
              if(gp.keyHandler.sportify == true){
              currentstate = spotifyState;
              }
              }
       
              currentstate.update();
       }
       public void draw(Graphics g){
              currentstate.draw(g);  
       }

}
