package states;

import entities.*;
import GameStates.PlayState;
import java.awt.image.BufferedImage;

/** A brief release animation: energy is retained, not converted to random fragments. */
public class SoulRelease extends State {
    private final BufferedImage[] frames;
    private int ticks;
    private int frame;
    public SoulRelease(Entity entity, BufferedImage[] frames) { super(entity); this.frames = frames; }
    @Override public void enter() {
        ticks = frame = 0;
        e.gp.keyHandler.wannaturnsoulon = false;
        e.gp.playSound(SoundURL.TIME_STOP);
    }
    @Override public void update() {
        PlayState ps = (PlayState) e.gp.smg.playstate;
        ticks++;
        frame = Math.min(frames.length - 1, ticks * frames.length / 30);
        ps.timestop = ticks >= 12 && ticks < 18;
        if (ticks == 12) {
            Playertest player = (Playertest) e;
            player.SoulReleased = true;
            player.soul.showCast(18, new java.awt.Color(125, 225, 255));
        }
        if (ticks >= 30) e.changeState(e.idlestate);
    }
    @Override public void exit() {
        if (e.gp.smg != null && e.gp.smg.playstate instanceof PlayState ps) ps.timestop = false;
    }
    @Override public BufferedImage getCurrentFrame() { return frames[frame]; }
}
