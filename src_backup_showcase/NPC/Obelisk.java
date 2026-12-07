package NPC;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import GameStates.PlayState;
import Map.Map;
import java.util.function.Supplier;
import entities.Entity;
import entities.GetImageClass;
import entities.SoundURL;
import font.Fonts;
import main.gamepanel;

public class Obelisk extends Npc {
    public enum ObeliskState {
        LOOP,
        COLLAPSE
    }

    private ObeliskState state = ObeliskState.LOOP;
    private final BufferedImage[] loopFrames;
    private final BufferedImage[] collapseFrames;
    private boolean portalSpawned = false;
    public Map nextMap;
    public Supplier<Map> nextMapSupplier;

    public Obelisk(int offsetx, int offsety, int drawx, int drawy, Entity e, gamepanel gp) {
        this(offsetx, offsety, drawx, drawy, new GetImageClass(), e, gp);
    }

    public Obelisk(int offsetx, int offsety, int drawx, int drawy, Entity e, gamepanel gp, Map nextMap) {
        this(offsetx, offsety, drawx, drawy, new GetImageClass(), e, gp);
        this.nextMap = nextMap;
    }

    public Obelisk(int offsetx, int offsety, int drawx, int drawy, Entity e, gamepanel gp, Supplier<Map> nextMapSupplier) {
        this(offsetx, offsety, drawx, drawy, new GetImageClass(), e, gp);
        this.nextMapSupplier = nextMapSupplier;
    }

    private Obelisk(int offsetx, int offsety, int drawx, int drawy, GetImageClass loader, Entity e, gamepanel gp) {
        super(offsetx, offsety, drawx, drawy, loader.loadObeliskIdle(), e, gp);
        this.name = "Ancient Obelisk";
        this.loopFrames = this.vfxeffect;
        this.collapseFrames = loader.loadObeliskCollapse();
        this.vfxscale = 3;
        this.speed = 3;
        setObeliskState(ObeliskState.LOOP);
    }

    public ObeliskState getState() {
        return state;
    }

    public void setObeliskState(ObeliskState newState) {
        if (newState == null) return;
        this.state = newState;
        this.currentframe = 0;
        this.framecount = 0;

        if (newState == ObeliskState.LOOP) {
            this.vfxeffect = this.loopFrames;
            this.loop = true;
            this.speed = 3.0;
        } else {
            this.vfxeffect = this.collapseFrames;
            this.loop = false;
            this.drawtriggertext = false;
            this.speed = 4.0;
        }
    }

    @Override
    public void triggerState() {
        if (state == ObeliskState.LOOP) {
            if (gp != null) {
                gp.playSound(SoundURL.OBELISK_COLLAPSE);
            }
            setObeliskState(ObeliskState.COLLAPSE);
        }
    }

    protected boolean checkTrigger() {
        if (state != ObeliskState.LOOP || p == null) {
            return false;
        }
        return checkPlayerDistance();
    }

    protected void updateLogic() {
        if (gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps) {
            p = ps.player;
        }

        drawtriggertext = checkTrigger();
        if (drawtriggertext && gp != null && gp.keyHandler != null && gp.keyHandler.interact) {
            gp.keyHandler.interact = false;
            triggerState();
        }
    }

    public void updateFrames() {
        if (isfinished || vfxeffect == null || vfxeffect.length == 0) return;

        framecount++;
        if (framecount >= speed) {
            if (currentframe >= vfxeffect.length - 1) {
                if (state == ObeliskState.LOOP) {
                    currentframe = 0;
                } else if (state == ObeliskState.COLLAPSE) {
                    onCollapseFinished();
                }
            } else {
                currentframe++;
            }
            framecount -= speed;
        }
    }

    protected void onCollapseFinished() {
        if (!portalSpawned) {
            portalSpawned = true;
            if (gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps) {
                Portal portal = new Portal(0, 0, this.drawx, this.drawy, this.e, this.gp, Portal.PortalType.INTERACTABLE, this.nextMap);
                portal.nextMapSupplier = this.nextMapSupplier;
                ps.vfxlist.add(portal);
            }
        }
        this.isfinished = true;
    }

    @Override
    public void update() {
        updateLogic();
        updateFrames();
    }

    @Override
    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        super.draw(g2);

        if (state == ObeliskState.LOOP && drawtriggertext && gp != null) {
            String interactText = "[E] Activate";
            String npcName = this.name;

            if (Fonts.font3 != null || Fonts.font1 != null) {
                g2.setFont(Fonts.get(Fonts.font1, Font.BOLD, 15f));
            } else {
                g2.setFont(new Font("Arial", Font.BOLD, 14));
            }

            FontMetrics fm = g2.getFontMetrics();
            int screenX = this.drawx - gp.cameraX;
            int screenY = this.drawy - gp.cameraY;

            int nameW = fm.stringWidth(npcName);
            g2.setColor(Color.BLACK);
            g2.drawString(npcName, screenX - nameW / 2 + 1, screenY - 125 + 1);
            g2.setColor(new Color(185, 115, 255));
            g2.drawString(npcName, screenX - nameW / 2, screenY - 125);

            int textW = fm.stringWidth(interactText);
            g2.setColor(Color.BLACK);
            g2.drawString(interactText, screenX - textW / 2 + 1, screenY - 105 + 1);
            g2.setColor(Color.YELLOW);
            g2.drawString(interactText, screenX - textW / 2, screenY - 105);
        }
    }
}
