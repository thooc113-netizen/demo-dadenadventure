package states;

import entities.*;
import states.*;
import java.awt.image.BufferedImage;

public class DodgeAtkNo1State extends GroundedState {
    BufferedImage[] currentframes;
    int currentframe = 0;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean currentfacing;
    boolean nextatk = false;

    public DodgeAtkNo1State(Entity e, BufferedImage[] frames) {
        super(e);
        currentframes = frames;
    }

    @Override
    public void enter() {
        nextatk = false;
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
        this.xOffset = -100;
        if(e.backdodgeatk_fxsmokeFrames!= null){
            VFXDraw dashsmoke = new VFXDraw(-15 , -45 , e.x, e.y, e.backdodgeatk_fxsmokeFrames , e );
            dashsmoke.enterfacingleft = e.facingleft;
            dashsmoke.speed = 5;
            e.gp.vfxlist.add(dashsmoke);
        }
    }

    @Override
    public void update() {
        framecount++;
        e.facingleft = currentfacing;
        if(currentframe <= 6 && currentframe >=2){
            if(currentfacing) e.x -= 35;
            else e.x +=35;
        }
        if(currentframe >= 5 && e.wantToAtk() == true) nextatk = true;
        if (framecount >= 2) {
            if (currentframe == currentframes.length-1) {
                if(nextatk == true) {
                    e.changeState(e.dodgeatkno2state);
                }
                else e.changeState(e.walkstate);
                xOffset = 0;
                return;
            }
            currentframe++;
            framecount = 0;
        }
    }

    @Override
    public BufferedImage getCurrentFrame() {
        return currentframes[currentframe];
    }
}