package states;

import entities.*;
import states.*;

import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import GameStates.PlayState;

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
        this.shakeintensity = 10;
        this.dmgmulti = 1.2f;
        this.knockbackintensity = 0;
    }

    @Override
    public void enter() {
        e.gp.shakehorizontally = false;
        e.gp.shakevertically = false;
        nextatk = false;
        currentframe = 0;
        framecount = 0;
        currentfacing = e.facingleft;
        this.xOffset = -100;
        if(e.backdodgeatk_fxsmokeFrames!= null){
            VFXDraw dashsmoke = new VFXDraw(-15 , -45 , e.x, e.y, e.backdodgeatk_fxsmokeFrames , e, e.gp);
            dashsmoke.enterfacingleft = e.facingleft;
            dashsmoke.speed = 5;
            ((PlayState) e.gp.smg.currentstate).vfxlist.add(dashsmoke);
        }
        e.gp.shakehorizontally = true;
        e.gp.shakevertically = true;
        e.gp.playSound(10);
        VFXDraw darkboost = new VFXDraw(+40 , -85  , e.centerX , e.centerY ,imageloader.loadDarkSpell02() , e , e.gp );
        darkboost.enterfacingleft = !e.facingleft;
        if(e.facingleft) darkboost.offsetx = -200;
        darkboost.speed = 5;
        ((PlayState) e.gp.smg.currentstate).vfxlist.add(darkboost);
    }

    @Override
    public void update() {
        if(currentframe == 2) e.gp.playSound(5);
        e.gp.shakehorizontally = true;
        e.gp.shakevertically = true;
        framecount++;
        if (currentframe >= 2 && currentframe <= 12) {
            int frameheight = e.collisionbox.height ;
            int framewidth = e.collisionbox.width*2 ;
            int hitrange = e.stats.hitrange*4;
            if (e.facingleft) {
                hitbox = new Rectangle(e.x - hitrange, e.y - frameheight, hitrange, frameheight);
            } else {
                hitbox = new Rectangle(e.x + e.collisionbox.width - 40, e.y - frameheight, hitrange, frameheight);
            }
        
        } else {
            hitbox = null; 
        }
        e.facingleft = currentfacing;
        if(currentframe <= 6 && currentframe >=2){
            if(currentfacing) e.x -= 50;
            else e.x +=50;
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