package NPC;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;

import GameStates.PlayState;
import entities.Entity;
import entities.GetImageClass;
import entities.SoundURL;
import font.Fonts;
import main.gamepanel;

public class JewelerDoor extends Npc {
    public enum JewelerDoorState {
        CLOSE,
        OPEN
    }

    private JewelerDoorState state = JewelerDoorState.CLOSE;
    private boolean openTriggered = false;
    public Runnable onOpenComplete;

    public JewelerDoor(int offsetx, int offsety, int drawx, int drawy, Entity e, gamepanel gp) {
        this(offsetx, offsety, drawx, drawy, e, gp, null);
    }

    public JewelerDoor(int offsetx, int offsety, int drawx, int drawy, Entity e, gamepanel gp, Runnable onOpenComplete) {
        super(offsetx, offsety, drawx, drawy, new GetImageClass().loadJewelerDoor(), e, gp);
        this.name = "Jeweler's Atelier";
        this.onOpenComplete = onOpenComplete;

        this.vfxscale = 1.0;
        this.speed = 3.5;
        this.loop = false;
        setDoorState(JewelerDoorState.CLOSE);
    }

    public JewelerDoorState getDoorState() {
        return state;
    }

    public void setDoorState(JewelerDoorState newState) {
        if (newState == null) return;
        this.state = newState;
        this.framecount = 0;

        if (newState == JewelerDoorState.CLOSE) {
            this.currentframe = 0;
            this.openTriggered = false;
            this.isfinished = false;
        } else if (newState == JewelerDoorState.OPEN) {
            this.currentframe = 0;
            this.drawtriggertext = false;
            this.openTriggered = false;
        }
    }

    public void resetToClose() {
        setDoorState(JewelerDoorState.CLOSE);
    }

    @Override
    public void triggerState() {
        if (state == JewelerDoorState.CLOSE) {
            if (gp != null) {
                gp.playSound(SoundURL.DOOR_JEWELER_OPEN);
            }
            setDoorState(JewelerDoorState.OPEN);
        }
    }

    protected boolean checkTrigger() {
        if (state != JewelerDoorState.CLOSE || p == null) {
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

        if (state == JewelerDoorState.OPEN && vfxeffect != null && vfxeffect.length > 0) {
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

        if (state == JewelerDoorState.CLOSE && drawtriggertext && gp != null) {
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

            int nameW = fm.stringWidth(doorLabel);
            g2.setColor(Color.BLACK);
            g2.drawString(doorLabel, screenX - nameW / 2 + 1, screenY - 92 + 1);
            g2.setColor(new Color(145, 225, 255));
            g2.drawString(doorLabel, screenX - nameW / 2, screenY - 92);

            int textW = fm.stringWidth(interactText);
            g2.setColor(Color.BLACK);
            g2.drawString(interactText, screenX - textW / 2 + 1, screenY - 72 + 1);
            g2.setColor(Color.YELLOW);
            g2.drawString(interactText, screenX - textW / 2, screenY - 72);
        }
    }
}
