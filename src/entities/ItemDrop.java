package entities;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import GameStates.PlayState;
import items.Item;
import main.gamepanel;

public class ItemDrop extends DropItem {

    public Item itemData;
    public int pickupDelay = 25; 

    public ItemDrop(gamepanel gp, int x, int y, Item item) {
        super(gp, x, y, 48, 48);
        this.itemData = item;
        this.startchasingdistant = 220;
        this.width = 48;
        this.height = 48; 

        BufferedImage[] frames = new BufferedImage[]{
            (item != null && item.image != null) ? item.image : new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB)
        };

        this.idlestate = new states.IdleState(this, frames);
        this.fallstate = new states.FallState(this, frames);
        this.scale = 2;
        this.showcollisionbox = false;
        this.changeState(fallstate);
    }

    @Override
    public void update() {
        super.update();
        if (pickupDelay > 0) {
            pickupDelay--;
            return;
        }
        if (gp.smg.currentstate instanceof PlayState ps && pickupDelay <= 0) {
            Playertest p = ps.player;

            if (p.inventory.shouldAutoCollect(itemData)) {
                this.chasePlayer(p);
                this.collectFuct(p);
            }
        }
    }

    @Override
    public void collectFuct(Playertest p) {
        if (this.collisionbox.intersects(p.collisionbox)) {
            if (p.inventory.addItem(itemData)) {
                gp.playSound(18);
                remove();
            }
        }
    }

    public void remove() {
        if (gp.smg.currentstate instanceof PlayState ps) {
            ps.enemyList.remove(this);
        }
    }

    @Override 
    public void draw(Graphics g){
        g.drawImage(this.currentstate.getCurrentFrame() , this.x - gp.cameraX , this.y - gp.cameraY - this.collisionbox.height , 48 , 48 , null);
        drawCollisionBox(g);    
    }
}