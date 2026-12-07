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
import Map.TrainingGroundMap;
import entities.Entity;
import entities.GetImageClass;
import entities.SoundURL;
import font.Fonts;
import main.gamepanel;

public class Portal extends Npc {
    public enum PortalState {
        APPEAR,
        LOOP,
        COLLAPSE
    }

    public enum PortalType {
        INTERACTABLE,
        EXIT_ONLY
    }

    private PortalState state = PortalState.APPEAR;
    private final PortalType type;
    private final BufferedImage[] appearFrames;
    private final BufferedImage[] loopFrames;
    private final BufferedImage[] collapseFrames;
    public Map nextMap;
    public Supplier<Map> nextMapSupplier;

    public Portal(int offsetx, int offsety, int drawx, int drawy, Entity e, gamepanel gp) {
        this(offsetx, offsety, drawx, drawy, e, gp, PortalType.INTERACTABLE);
    }

    public Portal(int offsetx, int offsety, int drawx, int drawy, Entity e, gamepanel gp, PortalType type) {
        this(offsetx, offsety, drawx, drawy, new GetImageClass(), e, gp, type);
    }

    public Portal(int offsetx, int offsety, int drawx, int drawy, Entity e, gamepanel gp, PortalType type, Map nextMap) {
        this(offsetx, offsety, drawx, drawy, new GetImageClass(), e, gp, type);
        this.nextMap = nextMap;
    }

    private Portal(int offsetx, int offsety, int drawx, int drawy, GetImageClass loader, Entity e, gamepanel gp, PortalType type) {
        super(offsetx, offsety, drawx, drawy, loader.loadPortalAppear(), e, gp);
        this.name = "Rift Portal";
        this.type = (type != null) ? type : PortalType.INTERACTABLE;
        this.appearFrames = this.vfxeffect;
        this.loopFrames = loader.loadPortalLoop();
        this.collapseFrames = loader.loadPortalCollapse();
        this.vfxscale = 0.75;
        this.speed = 2.4;
        setPortalState(PortalState.APPEAR);
    }

    public PortalState getState() {
        return state;
    }

    public PortalType getType() {
        return type;
    }

    public void setPortalState(PortalState newState) {
        if (newState == null) return;
        this.state = newState;
        this.currentframe = 0;
        this.framecount = 0;

        switch (newState) {
            case APPEAR -> {
                this.vfxeffect = this.appearFrames;
                this.loop = false;
                this.drawtriggertext = false;
                this.speed = 90.0 / 69.0;
                if (gp != null) {
                    gp.playSound(SoundURL.PORTAL_OPEN);
                }
            }
            case LOOP -> {
                this.vfxeffect = this.loopFrames;
                this.loop = true;
                this.speed = 316.0 / 110.0;
            }
            case COLLAPSE -> {
                this.vfxeffect = this.collapseFrames;
                this.loop = false;
                this.drawtriggertext = false;
                this.speed = 150.0 / 107.0;
            }
        }
    }

    @Override
    public void triggerState() {
        if (type == PortalType.INTERACTABLE && state == PortalState.LOOP && p != null) {
            p.portal = this;
            if (p.teleportinstate != null) {
                p.changeState(p.teleportinstate);
            }
        }
    }

    public void triggerCollapseFromPlayer() {
        if (state != PortalState.COLLAPSE && !isfinished) {
            if (gp != null) {
                gp.playSound(SoundURL.PORTAL_CLOSE);
            }
            setPortalState(PortalState.COLLAPSE);
        }
    }

    protected boolean checkTrigger() {
        if (type != PortalType.INTERACTABLE || state != PortalState.LOOP || p == null) {
            return false;
        }
        return checkPlayerDistance();
    }

    protected void updateLogic() {
        if (p == null && gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps) {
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
        while (framecount >= speed && !isfinished) {
            framecount -= speed;
            if (currentframe >= vfxeffect.length - 1) {
                PortalState prevState = state;
                switch (state) {
                    case APPEAR -> {
                        if (type == PortalType.EXIT_ONLY) {
                            if (p != null && p.currentstate == p.teleportoutstate) {
                                setPortalState(PortalState.LOOP);
                            } else {
                                triggerCollapseFromPlayer();
                            }
                        } else {
                            setPortalState(PortalState.LOOP);
                        }
                    }
                    case LOOP -> currentframe = 0;
                    case COLLAPSE -> onCollapseFinished();
                }
                if (state != prevState || isfinished) {
                    break;
                }
            } else {
                currentframe++;
            }
        }
    }

    protected void onCollapseFinished() {
        this.isfinished = true;
        if (type == PortalType.INTERACTABLE && p != null && p.teleported
        && gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps) {
            Map target;
            if (nextMap != null) {
                target = nextMap;
            } else if (nextMapSupplier != null) {
                target = nextMapSupplier.get();
            } else {
                target = new TrainingGroundMap(ps, gp);
            }
            ps.changeMapWithTransition(target, target.spawnX, target.spawnY);
        }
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

        if (type == PortalType.INTERACTABLE && state == PortalState.LOOP && drawtriggertext && gp != null) {
            String interactText = "[E] Enter Portal";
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
            g2.drawString(npcName, screenX - nameW / 2 + 1, screenY - 120 + 1);
            g2.setColor(new Color(120, 230, 255));
            g2.drawString(npcName, screenX - nameW / 2, screenY - 120);

            int textW = fm.stringWidth(interactText);
            g2.setColor(Color.BLACK);
            g2.drawString(interactText, screenX - textW / 2 + 1, screenY - 100 + 1);
            g2.setColor(Color.YELLOW);
            g2.drawString(interactText, screenX - textW / 2, screenY - 100);
        }
    }
}
