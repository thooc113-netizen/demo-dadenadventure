package NPC;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import GameStates.PlayState;
import entities.Entity;
import entities.Playertest;
import entities.VFXDraw;
import main.gamepanel;

public class Npc extends VFXDraw{
    public String name;
    public static Playertest p;
    public boolean drawtriggertext;
    public Npc(int offsetx, int offsety, int drawx, int drawy, BufferedImage[] vfxeffect, Entity e, gamepanel gp) {
        super(offsetx, offsety, drawx, drawy, vfxeffect, e, gp);
        this.loop = true;
    }
    public void triggerState(){}
    @Override
    public void update(){
    super.update();
    if(p == null){
    if(this.gp.smg != null) p = ((PlayState)(gp.smg.currentstate)).player;
    }
    else{
    drawtriggertext = checkPlayerDistance();
    if(drawtriggertext && e.gp.keyHandler.interact){
        e.gp.keyHandler.interact = false;
        triggerState();
    }
    }
    }

    public boolean checkPlayerDistance(){
        return ((p.centerX-this.drawx)*(p.centerX-this.drawx) + (p.centerY-this.drawy)*(p.centerY-this.drawy)) < 500*500;
    }
    @Override
    public void draw(Graphics g){
        super.draw(g);
    }


}
