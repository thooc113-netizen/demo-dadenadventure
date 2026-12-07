package NPC;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import GameStates.PlayState;
import entities.Entity;
import entities.GetImageClass;
import entities.SoundURL;
import font.Fonts;
import main.gamepanel;

public class Door extends Npc {
    public enum DoorState {
        CLOSE,
        OPEN
    }

    public enum DoorType {
        BLACKSMITH,
        JEWELER
    }

    private DoorState state = DoorState.CLOSE;
    private final DoorType doorType;
    private boolean openTriggered = false;
    public Runnable onOpenComplete;

    public Door(int offsetx, int offsety, int drawx, int drawy, Entity e, gamepanel gp, DoorType doorType) {
        this(offsetx, offsety, drawx, drawy, e, gp, doorType, null);
    }

    public Door(int offsetx, int offsety, int drawx, int drawy, Entity e, gamepanel gp, DoorType doorType, Runnable onOpenComplete) {
        super(offsetx, offsety, drawx, drawy, loadFramesForType(doorType), e, gp);
        this.doorType = doorType != null ? doorType : DoorType.BLACKSMITH;
        this.onOpenComplete = onOpenComplete;
        this.name = (this.doorType == DoorType.BLACKSMITH) ? "Blacksmith's Forge" : "Jeweler's Atelier";

        this.vfxscale = 1.0;
        this.speed = 3.5;
        this.loop = false;
        setDoorState(DoorState.CLOSE);
    }

    private static BufferedImage[] loadFramesForType(DoorType type) {
        return new GetImageClass().loadDoorBlacksmith();
    }

    public DoorState getDoorState() {
        return state;
    }

    public DoorType getDoorType() {
        return doorType;
    }

    public void setDoorState(DoorState newState) {
        if (newState == null) return;
        this.state = newState;
        this.framecount = 0;

        if (newState == DoorState.CLOSE) {
            this.currentframe = 0;
            this.openTriggered = false;
            this.isfinished = false;
        } else if (newState == DoorState.OPEN) {
            this.currentframe = 0;
            this.drawtriggertext = false;
            this.openTriggered = false;
        }
    }

    public void resetToClose() {
        setDoorState(DoorState.CLOSE);
    }

    @Override
    public void triggerState() {
        if (state == DoorState.CLOSE) {
            if (gp != null) {
                gp.playSound(SoundURL.DOOR_WOOD_OPEN);
            }
            setDoorState(DoorState.OPEN);
        }
    }

    protected boolean checkTrigger() {
        if (state != DoorState.CLOSE || p == null) {
            return false;
        }
        return checkPlayerDistance();
    }

    protected void onOpenFinished() {
        if (!openTriggered) {
            openTriggered = true;
            if (onOpenComplete != null) {
                onOpenComplete.run();
            }
        }
    }

    @Override
    public void update() {
        if (p == null && gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps) {
            p = ps.player;
        }

        drawtriggertext = checkTrigger();
        if (drawtriggertext && gp != null && gp.keyHandler != null && gp.keyHandler.interact) {
            gp.keyHandler.interact = false;
            triggerState();
        }

        if (state == DoorState.OPEN && vfxeffect != null && vfxeffect.length > 0) {
            if (currentframe < vfxeffect.length - 1) {
                framecount++;
                if (framecount >= speed) {
                    currentframe++;
                    framecount -= speed;
                    if (currentframe >= vfxeffect.length - 1) {
                        currentframe = vfxeffect.length - 1;
                        onOpenFinished();
                    }
                }
            } else if (!openTriggered) {
                onOpenFinished();
            }
        }
    }

    @Override
    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        super.draw(g2);

        if (state == DoorState.CLOSE && drawtriggertext && gp != null) {
            String interactText = "[E] Open";
            String doorLabel = this.name;

            if (Fonts.font3 != null || Fonts.font1 != null) {
                g2.setFont(Fonts.get(Fonts.font1, Font.BOLD, 15f));
            } else {
                g2.setFont(new Font("Arial", Font.BOLD, 14));
            }

            FontMetrics fm = g2.getFontMetrics();
            int screenX = this.drawx - gp.cameraX;
            int screenY = this.drawy - gp.cameraY;

            Color titleColor = (doorType == DoorType.BLACKSMITH)
            ? new Color(255, 165, 65)
            : new Color(155, 225, 255);

            int nameW = fm.stringWidth(doorLabel);
            g2.setColor(Color.BLACK);
            g2.drawString(doorLabel, screenX - nameW / 2 + 1, screenY - 96 + 1);
            g2.setColor(titleColor);
            g2.drawString(doorLabel, screenX - nameW / 2, screenY - 96);

            int textW = fm.stringWidth(interactText);
            g2.setColor(Color.BLACK);
            g2.drawString(interactText, screenX - textW / 2 + 1, screenY - 76 + 1);
            g2.setColor(Color.YELLOW);
            g2.drawString(interactText, screenX - textW / 2, screenY - 76);
        }
    }
}
