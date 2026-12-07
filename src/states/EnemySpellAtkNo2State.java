package states;

import entities.Entity;
import java.awt.Color;
import java.awt.image.BufferedImage;

public class EnemySpellAtkNo2State extends EnemySpellAtkNo1State {
    protected BufferedImage[] projectileFrames2;
    protected BufferedImage[] decayFrames2;
    public boolean[] castframes2;

    public EnemySpellAtkNo2State(Entity e, BufferedImage[] castFrames,
    BufferedImage[] projFrames1, BufferedImage[] projFrames2,
    int castFrame1, int castFrame2,
    int spawnOffsetX, int spawnOffsetY,
    double projSpeed, double slowness) {
        this(e, castFrames, projFrames1, projFrames2, null, null,
        new int[] { castFrame1 }, new int[] { castFrame2 },
        spawnOffsetX, spawnOffsetY, 48, 48, projSpeed, 100, 120, Color.ORANGE, slowness);
    }

    public EnemySpellAtkNo2State(Entity e, BufferedImage[] castFrames,
    BufferedImage[] projFrames1, BufferedImage[] projFrames2,
    int[] castFrames1, int[] castFrames2,
    int spawnOffsetX, int spawnOffsetY,
    int projWidth, int projHeight, double projSpeed,
    int projDmgMulti, int projLife, Color projColor, double slowness) {
        this(e, castFrames, projFrames1, projFrames2, null, null,
        castFrames1, castFrames2, spawnOffsetX, spawnOffsetY,
        projWidth, projHeight, projSpeed, projDmgMulti, projLife, projColor, slowness);
    }

    public EnemySpellAtkNo2State(Entity e, BufferedImage[] castFrames,
    BufferedImage[] projFrames1, BufferedImage[] projFrames2,
    BufferedImage[] decayFrames1, BufferedImage[] decayFrames2,
    int[] castFrames1, int[] castFrames2,
    int spawnOffsetX, int spawnOffsetY,
    int projWidth, int projHeight, double projSpeed,
    int projDmgMulti, int projLife, Color projColor, double slowness) {
        super(e, castFrames, projFrames1, decayFrames1, castFrames1, spawnOffsetX, spawnOffsetY,
        projWidth, projHeight, projSpeed, projDmgMulti, projLife, projColor, slowness);
        this.projectileFrames2 = projFrames2;
        this.decayFrames2 = decayFrames2;
        int len = (castFrames != null) ? castFrames.length : 0;
        this.castframes2 = buildFrameMask(len, castFrames2);
    }

    @Override
    protected boolean onCheckCastFrame(int frame) {
        boolean fired = super.onCheckCastFrame(frame);
        if (castframes2 != null && frame >= 0 && frame < castframes2.length && castframes2[frame]) {
            spawnProjectile(projectileFrames2, decayFrames2);
            fired = true;
        }
        return fired;
    }
}
