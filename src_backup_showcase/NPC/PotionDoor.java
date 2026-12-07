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

public class PotionDoor extends Npc {
    public enum PotionDoorState {
        CLOSE,
        OPEN
    }

    private PotionDoorState state = PotionDoorState.CLOSE;
    private boolean openTriggered = false;
    public Runnable onOpenComplete;

    public PotionDoor(int offsetx, int offsety, int drawx, int drawy, Entity e, gamepanel gp) {
        this(offsetx, offsety, drawx, drawy, e, gp, null);
    }

    public PotionDoor(int offsetx, int offsety, int drawx, int drawy, Entity e, gamepanel gp, Runnable onOpenComplete) {
        super(offsetx, offsety, drawx, drawy, new GetImageClass().loadPotionDoor(), e, gp);
        this.name = "Apothecary's Cottage";
        this.onOpenComplete = onOpenComplete;
        this.vfxscale = 1.0;
        this.speed = 3.5;
        this.loop = false;
        setDoorState(PotionDoorState.CLOSE);
    }

    public PotionDoorState getDoorState() {
        return state;
    }

    public void setDoorState(PotionDoorState newState) {
        if (newState == null) return;
        this.state = newState;
        this.framecount = 0;

        if (newState == PotionDoorState.CLOSE) {
            this.currentframe = 0;
            this.openTriggered = false;
            this.isfinished = false;
        } else if (newState == PotionDoorState.OPEN) {
            this.currentframe = 0;
            this.drawtriggertext = false;
            this.openTriggered = false;
        }
    }

    public void resetToClose() {
        setDoorState(PotionDoorState.CLOSE);
    }

    @Override
    public void triggerState() {
        if (state == PotionDoorState.CLOSE) {
            if (gp != null) {
                gp.playSound(SoundURL.DOOR_WOOD_OPEN);
            }
            setDoorState(PotionDoorState.OPEN);
        }
    }

    protected boolean checkTrigger() {
        if (state != PotionDoorState.CLOSE || p == null) {
            return false;
        }
        int dx = p.centerX - this.drawx;
        int dy = p.centerY - this.drawy;
        return dx * dx + dy * dy < 110 * 110;
    }

    @Override
    public void update() {
        if (p == null && gp != null && gp.smg != null && gp.smg.currentstate instanceof PlayState ps) {
            p = ps.player;
        }

        if (state == PotionDoorState.OPEN && vfxeffect != null && vfxeffect.length > 0) {
            framecount++;
            if (framecount >= speed) {
                framecount = 0;
                if (currentframe < vfxeffect.length - 1) {
                    currentframe++;
                } else if (!openTriggered) {
                    openTriggered = true;
                    if (onOpenComplete != null) {
                        onOpenComplete.run();
                    }
                }
            }
        } else {
            currentframe = 0;
            framecount = 0;
        }

        drawtriggertext = checkTrigger();
        if (drawtriggertext && gp != null && gp.keyHandler != null && gp.keyHandler.interact) {
            gp.keyHandler.interact = false;
            triggerState();
        }
    }

    @Override
    public void draw(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        super.draw(g2);

        if (state == PotionDoorState.CLOSE && drawtriggertext && gp != null) {
            String interactText = "[E] Open";
            String doorLabel = this.name;

            if (Fonts.font1 != null) {
                g2.setFont(Fonts.get(Fonts.font1, Font.BOLD, 15f));
            } else {
                g2.setFont(new Font("Arial", Font.BOLD, 14));
            }

            FontMetrics fm = g2.getFontMetrics();
            int spriteH = (vfxeffect != null && currentframe >= 0 && currentframe < vfxeffect.length && vfxeffect[currentframe] != null)
            ? (int) (vfxeffect[currentframe].getHeight() * (ignoreEntityScale ? 1.0 : e.scale) * drawScale / vfxscale)
            : 130;
            int screenX = this.drawx - gp.cameraX;
            int topY = (this.drawy - gp.cameraY) - spriteH / 2;

            int labelW = fm.stringWidth(doorLabel);
            int labelX = screenX - labelW / 2;
            int labelY = topY - 24;
            g2.setColor(Color.BLACK);
            g2.drawString(doorLabel, labelX + 1, labelY + 1);
            g2.setColor(new Color(140, 245, 175));
            g2.drawString(doorLabel, labelX, labelY);

            int textW = fm.stringWidth(interactText);
            int textX = screenX - textW / 2;
            int textY = topY - 6;
            g2.setColor(Color.BLACK);
            g2.drawString(interactText, textX + 1, textY + 1);
            g2.setColor(Color.YELLOW);
            g2.drawString(interactText, textX, textY);
        }
    }
}
