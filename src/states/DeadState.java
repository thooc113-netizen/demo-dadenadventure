package states;

import entities.*;
import states.*;
import java.awt.image.BufferedImage;

import GameStates.PlayState;

public class DeadState extends GroundedState {
    BufferedImage[] currentframes;
    int currentframe = 0;
    int framecount = 0;
    int currenttransitionframe = 0;
    int transitionframecount;
    boolean facing;

    public DeadState(Entity e, BufferedImage[] frames) {
        super(e);
        currentframes = frames;
        facing = e.facingleft;
        
    }

    @Override
    public void enter() {
        currentframe = 0;
        framecount = 0;
    }

    @Override
    public void update() {
        e.facingleft = facing;
        e.verticalvelocity = 0;
        framecount++;
        if (framecount >= 4) {
            if (currentframe == currentframes.length-1) {
                e.active = false;
                if(!(this.e instanceof Playertest)){
                DropItemGenerate.dropLoot(e.stats.level , e.centerX , e.centerY , (PlayState)e.gp.smg.currentstate);
                }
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