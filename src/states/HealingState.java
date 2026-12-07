package states;

import java.awt.image.BufferedImage;
import entities.Entity;
import entities.Playertest;
import entities.SoundURL;
import items.Consumable;

public class HealingState extends State {
    private final BufferedImage[] currentframes;
    private double framecount = 0;
    private boolean currentfacing;
    private int pendingSlotIndex = -1;
    private boolean consumed = false;

    public HealingState(Entity e, BufferedImage[] frames) {
        super(e);
        this.currentframes = frames;
    }

    public void startWithSlot(int slotIndex) {
        this.pendingSlotIndex = slotIndex;
        this.consumed = false;
    }

    @Override
    public void enter() {
        currentframe = 0;
        framecount = 0;
        consumed = false;
        currentfacing = e.facingleft;
        this.xOffset = 0;
        this.yOffset = 0;
        this.slowness = 1.0;
        e.ableToMove = false;
        if (e.gp != null) {
            e.gp.playSound(SoundURL.POTION_DRINK);
        }
    }

    @Override
    public void update() {
        e.facingleft = currentfacing;

        if (!consumed && currentframe >= 38) {
            consumePendingItem();
        }

        framecount += 1.0;
        while (framecount >= slowness) {
            framecount -= slowness;
            currentframe++;
        }

        if (currentframes == null || currentframe >= currentframes.length) {
            if (!consumed) {
                consumePendingItem();
            }
            e.ableToMove = true;
            if (!e.isGrounded() && e.fallstate != null) {
                e.changeState(e.fallstate);
            } else {
                e.changeState(e.idlestate);
            }
        }
    }

    private void consumePendingItem() {
        consumed = true;
        if (!(e instanceof Playertest p) || p.inventory == null || p.inventory.quickConsumables == null) {
            return;
        }
        if (pendingSlotIndex < 0 || pendingSlotIndex >= p.inventory.quickConsumables.length) {
            return;
        }
        Consumable item = p.inventory.quickConsumables[pendingSlotIndex];
        if (item != null && item.count > 0) {
            item.consume(p, false);
            if (item.count <= 0) {
                p.inventory.quickConsumables[pendingSlotIndex] = null;
            }
        }
    }

    @Override
    public void exit() {
        e.ableToMove = true;
        pendingSlotIndex = -1;
    }

    @Override
    public BufferedImage getCurrentFrame() {
        if (currentframes == null || currentframes.length == 0) {
            return null;
        }
        int idx = Math.max(0, Math.min(currentframe, currentframes.length - 1));
        return currentframes[idx];
    }
}
