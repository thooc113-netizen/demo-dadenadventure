package pet;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import entities.Playertest;
import main.gamepanel;

public class Pet {
    public int x, y;
    public BufferedImage[] normalstate;
    public BufferedImage[] reststate;
    public BufferedImage[] normalToRestState;
    public BufferedImage[] restToNormalState;
    public boolean active = true;

    public String name = "Pet";
    public Playertest owner;
    public gamepanel gp;
    public petstate currentState = petstate.NORMAL;

    public int scale = 2;
    public int spriteOffsetX = 0;
    public int spriteOffsetY = 0;
    public boolean facingleft = false;

    public int frameIndex = 0;
    public int frameTick = 0;
    public int frameSpeed = 6;

    protected double posX, posY;
    protected double velX = 0, velY = 0;
    public int followOffsetX = -55;
    public int followOffsetY = -125;
    public double springStrength = 0.05;
    public double damping = 0.58;
    protected double floatTick = 0.0;
    public double floatAmplitudeX = 4.0;
    public double floatAmplitudeY = 3.5;
    public double floatSpeed = 0.05;

    protected int idleTimer = 0;
    public int restDelayTicks = 180;

    public int buffCooldown = 0;
    public int buffMaxCooldown = 600;
    public int buffDuration = 420;
    public boolean autoBuff = true;
    protected int buffEffectTimer = 0;

    public enum petstate {
        NORMAL, REST, NORMAL_TO_REST, REST_TO_NORMAL
    }

    public Pet() {
    }

    public Pet(Playertest owner, gamepanel gp) {
        bindOwner(owner, gp);
        resetPositionToOwner();
    }

    public void bindOwner(Playertest owner, gamepanel gp) {
        this.owner = owner;
        this.gp = (gp != null) ? gp : (owner != null ? owner.gp : null);
    }

    public void resetPositionToOwner() {
        if (owner == null) return;
        int dir = owner.facingleft ? -1 : 1;
        int cx = (owner.centerX != 0) ? owner.centerX : (owner.x + owner.width / 2);
        int cy = (owner.centerY != 0) ? owner.centerY : (owner.y + owner.height / 2);
        this.posX = cx + dir * followOffsetX;
        this.posY = cy + followOffsetY;
        this.velX = 0;
        this.velY = 0;
        this.x = (int) Math.round(posX);
        this.y = (int) Math.round(posY);
        this.facingleft = owner.facingleft;
    }

    public void setState(petstate newState) {
        if (newState == null || this.currentState == newState) return;
        this.currentState = newState;
        this.frameIndex = 0;
        this.frameTick = 0;
    }

    public BufferedImage[] getCurrentFrames() {
        switch (currentState) {
            case REST:
            if (reststate != null && reststate.length > 0) return reststate;
            break;
            case NORMAL_TO_REST:
            if (normalToRestState != null && normalToRestState.length > 0) return normalToRestState;
            break;
            case REST_TO_NORMAL:
            if (restToNormalState != null && restToNormalState.length > 0) return restToNormalState;
            break;
            case NORMAL:
            default:
            break;
        }
        return normalstate;
    }

    public boolean canBuff() {
        return active && owner != null && buffCooldown <= 0;
    }

    public void buff() {
        buff(this.owner);
    }

    public void buff(Playertest target) {
        if (!active || target == null) return;

        if (target.statusmng != null && target.statusmng.buff != null) {
            target.statusmng.trigger(target.statusmng.buff, buffDuration);
        }

        onBuff(target);
        this.buffCooldown = this.buffMaxCooldown;
        this.buffEffectTimer = 24;
    }

    protected void onBuff(Playertest target) {
    }

    public void updateLogic() {
        if (!active) return;

        if (buffCooldown > 0) {
            buffCooldown--;
        }
        if (buffEffectTimer > 0) {
            buffEffectTimer--;
        }

        if (owner == null) return;
        if (gp == null) {
            gp = owner.gp;
        }

        int dir = owner.facingleft ? -1 : 1;
        floatTick += floatSpeed;
        if (floatTick > Math.PI * 4) {
            floatTick -= Math.PI * 4;
        }
        double swayX = Math.sin(floatTick) * floatAmplitudeX;
        double swayY = Math.sin(floatTick * 2.0) * floatAmplitudeY;

        double targetX = owner.centerX + dir * followOffsetX + swayX;
        double targetY = owner.centerY + followOffsetY + swayY;

        double ax = (targetX - posX) * springStrength;
        double ay = (targetY - posY) * springStrength;
        velX = (velX + ax) * damping;
        velY = (velY + ay) * damping;
        posX += velX;
        posY += velY;

        this.x = (int) Math.round(posX);
        this.y = (int) Math.round(posY);

        if (Math.abs(velX) > 0.6) {
            facingleft = velX < 0;
        } else {
            facingleft = owner.facingleft;
        }

        boolean ownerIdle = (owner.currentstate != null && owner.currentstate == owner.idlestate);
        if (ownerIdle) {
            idleTimer++;
            if (idleTimer >= restDelayTicks && currentState == petstate.NORMAL) {
                if (normalToRestState != null && normalToRestState.length > 0) {
                    setState(petstate.NORMAL_TO_REST);
                } else {
                    setState(petstate.REST);
                }
            }
        } else {
            idleTimer = 0;
            if (currentState == petstate.REST || currentState == petstate.NORMAL_TO_REST) {
                if (restToNormalState != null && restToNormalState.length > 0) {
                    setState(petstate.REST_TO_NORMAL);
                } else {
                    setState(petstate.NORMAL);
                }
            }
        }

        if (autoBuff && canBuff()) {
            buff(owner);
        }
    }

    public void updateFrames() {
        if (!active) return;

        BufferedImage[] frames = getCurrentFrames();
        if (frames == null || frames.length == 0) return;

        frameTick++;
        if (frameTick >= frameSpeed) {
            frameTick = 0;
            frameIndex++;
            if (frameIndex >= frames.length) {
                if (currentState == petstate.NORMAL_TO_REST) {
                    setState(petstate.REST);
                } else if (currentState == petstate.REST_TO_NORMAL) {
                    setState(petstate.NORMAL);
                } else {
                    frameIndex = 0;
                }
            }
        }
    }

    public void update() {
        if (!active) return;
        updateLogic();
        updateFrames();
    }

    public void draw(Graphics g) {
        if (!active || g == null) return;

        int camX = (gp != null) ? gp.cameraX : 0;
        int camY = (gp != null) ? gp.cameraY : 0;
        int screenX = this.x - camX + spriteOffsetX;
        int screenY = this.y - camY + spriteOffsetY;

        Graphics2D g2d = (g instanceof Graphics2D) ? (Graphics2D) g : null;

        if (g2d != null && buffEffectTimer > 0) {
            Composite oldComp = g2d.getComposite();
            float alpha = Math.min(1.0f, buffEffectTimer / 24.0f) * 0.65f;
            g2d.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
            g2d.setColor(new Color(120, 235, 255));
            int ringRadius = 18 + (24 - buffEffectTimer);
            g2d.drawOval(screenX - ringRadius, screenY - ringRadius, ringRadius * 2, ringRadius * 2);
            g2d.setComposite(oldComp);
        }

        BufferedImage[] frames = getCurrentFrames();
        if (frames != null && frames.length > 0) {
            BufferedImage img = frames[frameIndex % frames.length];
            if (img != null) {
                int drawW = img.getWidth() * Math.max(1, scale);
                int drawH = img.getHeight() * Math.max(1, scale);
                int drawX = screenX - drawW / 2;
                int drawY = screenY - drawH / 2;

                if (!facingleft) {
                    g.drawImage(img, drawX, drawY, drawW, drawH, null);
                } else {
                    g.drawImage(img, drawX + drawW, drawY, -drawW, drawH, null);
                }
                return;
            }
        }

        if (g2d != null) {
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2d.setColor(new Color(100, 220, 255, 90));
            g2d.fillOval(screenX - 14, screenY - 14, 28, 28);
            g2d.setColor(new Color(180, 245, 255, 220));
            g2d.fillOval(screenX - 8, screenY - 8, 16, 16);
        }
    }
}
