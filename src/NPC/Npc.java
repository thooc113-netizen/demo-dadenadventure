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
        if (this.gp != null && this.gp.smg != null && this.gp.smg.currentstate instanceof PlayState ps) {
            p = ps.player;
        }
        if (p != null) {
            drawtriggertext = checkPlayerDistance();
            if (drawtriggertext && e.gp.keyHandler.interact) {
                e.gp.keyHandler.interact = false;
                triggerState();
            }
        }
    }

    protected static BufferedImage cropPortrait(BufferedImage frame, int x, int y, int w, int h) {
        if (frame == null) return null;
        int cx = Math.max(0, Math.min(x, frame.getWidth() - 1));
        int cy = Math.max(0, Math.min(y, frame.getHeight() - 1));
        int cw = Math.max(1, Math.min(w, frame.getWidth() - cx));
        int ch = Math.max(1, Math.min(h, frame.getHeight() - cy));
        return frame.getSubimage(cx, cy, cw, ch);
    }

    public boolean checkPlayerDistance(){
        return ((p.centerX-this.drawx)*(p.centerX-this.drawx) + (p.centerY-this.drawy)*(p.centerY-this.drawy)) < 125*125;
    }
    @Override
    public void draw(Graphics g){
        super.draw(g);
    }
}
