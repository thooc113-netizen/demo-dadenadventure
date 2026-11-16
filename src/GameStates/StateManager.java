package GameStates;

import main.*;
import java.awt.Graphics;

public class StateManager {
    public GameState currentstate;
    public GameState previousstate;
    
    public GameState playstate;
    public InventoryState inventoryState;
    public SpotifyState spotifyState;
    public BlackSmithState blacksmithstate;
    public MenuState menuState;
    public JeweryState jeweryState;
    
    gamepanel gp;

    public StateManager(gamepanel gp) {
        this.gp = gp;
        
        // Khởi tạo PlayState trước vì các state khác cần lấy data Player từ đây
        playstate = new PlayState(gp, this);
        spotifyState = new SpotifyState(this, gp);
        inventoryState = new InventoryState(this, gp, ((PlayState)playstate).player);
        blacksmithstate = new BlackSmithState(this, gp);
        menuState = new MenuState(this, gp);
        jeweryState = new JeweryState(this , gp);

        
        // Bắt đầu game ở màn hình Menu
        changeState(menuState);
    }

    public void changeState(GameState newstate) {
        newstate.enter();
        previousstate = currentstate;
        currentstate = newstate;
    }

    public void update() {
        if (gp.mouseHandler.mouseClicked && currentstate != playstate) {
            System.out.println((gp.cameraX) + " " + (gp.cameraY));
        }

        if (currentstate instanceof SpotifyState) {
            if (gp.keyHandler.esc) {
                gp.playSound(entities.SoundURL.UI_CLOSE);
                changeState(previousstate == null ? playstate : previousstate);
                gp.keyHandler.esc = false;
            }
        } else {
            if (gp.keyHandler.sportify) {
                changeState(spotifyState);
                gp.keyHandler.sportify = false; 
            }
            if (currentstate == playstate && gp.keyHandler.menustate) {
                changeState(menuState);
                gp.keyHandler.menustate = false;
            }
        }

        currentstate.update();
    }

    public void draw(Graphics g) {
        currentstate.draw(g);
    }
}