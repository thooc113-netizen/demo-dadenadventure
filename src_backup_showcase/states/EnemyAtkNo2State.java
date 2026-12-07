package states;

import entities.Entity;
import java.awt.image.BufferedImage;

public class EnemyAtkNo2State extends EnemyAtkNo1State {
    public EnemyAtkNo2State(Entity e, BufferedImage[] frames) {
        super(e, frames);
    }

    public EnemyAtkNo2State(Entity e, BufferedImage[] frames, int hitStartFrame, int hitEndFrame,
    int hitReach, int extraHeight, double slowness, float dmgMulti) {
        super(e, frames, hitStartFrame, hitEndFrame, hitReach, extraHeight, slowness, dmgMulti);
    }

    public EnemyAtkNo2State(Entity e, BufferedImage[] frames, int[] activeHitFrames, float[] phaseDmgMulti,
    int hitReach, int extraHeight, double slowness, float defaultDmgMulti) {
        super(e, frames, activeHitFrames, phaseDmgMulti, hitReach, extraHeight, slowness, defaultDmgMulti);
    }
}
