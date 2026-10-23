package entities;

import java.awt.image.BufferedImage;
import GameStates.PlayState;
import items.Item;
import main.gamepanel;

public class ItemDrop extends DropItem {
    
    public Item itemData;

    public ItemDrop(gamepanel gp, int x, int y, Item item) {
        super(gp, x, y, 24, 24);
        this.itemData = item;
        
        BufferedImage[] frames = new BufferedImage[1];
        if (item.image != null) {
            frames[0] = item.image;
        } else {
            frames[0] = new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
        }
        
        this.idlestate = new states.IdleState(this, frames);
        this.fallstate = new states.FallState(this, frames);
        
        this.scale = 2;
        this.showcollisionbox = true;
        this.showcollisionbox = false;
        
        this.changeState(fallstate);
    }

    @Override
    public void update() {
        super.update();
        if (gp.smg.currentstate instanceof PlayState) {
            
            collectFuct(((PlayState)gp.smg.currentstate).player);
        }
    }

    @Override
    public void collectFuct(Playertest p) {
        if (this.collisionbox.intersects(p.collisionbox)) {
            
            boolean isAdded = p.inventory.addItem(itemData);
            
            if (isAdded) {
                gp.playSound(18);
                remove();
            } else {
            }
        }
    }

    public void remove() {
        if (gp.smg.currentstate instanceof PlayState) {
            ((PlayState) gp.smg.currentstate).enemyList.remove(this);
        }
    }
}