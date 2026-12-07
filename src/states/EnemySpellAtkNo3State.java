package states;

import entities.Entity;
import java.awt.Color;
import java.awt.image.BufferedImage;

public class EnemySpellAtkNo3State extends EnemySpellAtkNo2State {
    protected BufferedImage[] projectileFrames3;
    protected BufferedImage[] decayFrames3;
    public boolean[] castframes3;

    public EnemySpellAtkNo3State(Entity e, BufferedImage[] castFrames,
    BufferedImage[] projFrames1, BufferedImage[] projFrames2, BufferedImage[] projFrames3,
    int castFrame1, int castFrame2, int castFrame3,
    int spawnOffsetX, int spawnOffsetY,
    double projSpeed, double slowness) {
        this(e, castFrames, projFrames1, projFrames2, projFrames3, null, null, null,
        new int[] { castFrame1 }, new int[] { castFrame2 }, new int[] { castFrame3 },
        spawnOffsetX, spawnOffsetY, 48, 48, projSpeed, 100, 120, Color.ORANGE, slowness);
    }

    public EnemySpellAtkNo3State(Entity e, BufferedImage[] castFrames,
    BufferedImage[] projFrames1, BufferedImage[] projFrames2, BufferedImage[] projFrames3,
    int[] castFrames1, int[] castFrames2, int[] castFrames3,
    int spawnOffsetX, int spawnOffsetY,
    int projWidth, int projHeight, double projSpeed,
    int projDmgMulti, int projLife, Color projColor, double slowness) {
        this(e, castFrames, projFrames1, projFrames2, projFrames3, null, null, null,
        castFrames1, castFrames2, castFrames3, spawnOffsetX, spawnOffsetY,
        projWidth, projHeight, projSpeed, projDmgMulti, projLife, projColor, slowness);
    }

    public EnemySpellAtkNo3State(Entity e, BufferedImage[] castFrames,
    BufferedImage[] projFrames1, BufferedImage[] projFrames2, BufferedImage[] projFrames3,
    BufferedImage[] decayFrames1, BufferedImage[] decayFrames2, BufferedImage[] decayFrames3,
    int[] castFrames1, int[] castFrames2, int[] castFrames3,
    int spawnOffsetX, int spawnOffsetY,
    int projWidth, int projHeight, double projSpeed,
    int projDmgMulti, int projLife, Color projColor, double slowness) {
        super(e, castFrames, projFrames1, projFrames2, decayFrames1, decayFrames2,
        castFrames1, castFrames2, spawnOffsetX, spawnOffsetY,
        projWidth, projHeight, projSpeed, projDmgMulti, projLife, projColor, slowness);
        this.projectileFrames3 = projFrames3;
        this.decayFrames3 = decayFrames3;
        int len = (castFrames != null) ? castFrames.length : 0;
        this.castframes3 = buildFrameMask(len, castFrames3);
    }

    @Override
    protected boolean onCheckCastFrame(int frame) {
        boolean fired = super.onCheckCastFrame(frame);
        if (castframes3 != null && frame >= 0 && frame < castframes3.length && castframes3[frame]) {
            spawnProjectile(projectileFrames3, decayFrames3);
            fired = true;
        }
        return fired;
    }
}
