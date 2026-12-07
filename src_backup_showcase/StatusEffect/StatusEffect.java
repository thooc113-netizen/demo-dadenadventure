package StatusEffect;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import GameStates.PlayState;
import entities.DamageText;
import entities.Entity;
import entities.FlyingEnemy;
import entities.SoundURL;

public abstract class StatusEffect {
    public int accumulateactivetime;
    public final int MAX_ACTIVE_TIME = 18000;
    public int defaultDuration = 300;
    public boolean active = false;
    public Entity owner;
    public Entity source;
    public double potencyMultiplier = 1.0;
    public BufferedImage[] frames;
    public int framecount = 0;

    protected int frameTick = 0;
    protected int frameSpeed = 4;
    protected int tickCounter = 0;

    public String name = "Status";
    public boolean isDebuff = true;
    public boolean isCrowdControl = false;
    public boolean drawAtCenter = false;
    public double drawScale = 1.0;
    public float drawAlpha = 0.9f;
    public int offsetX = 0;
    public int offsetY = 0;

    public StatusEffect() {
    }

    public StatusEffect(Entity owner) {
        this.owner = owner;
    }

    public void activate(Entity target, int durationTicks) {
        activate(null, target, durationTicks);
    }

    public void activate(Entity source, Entity target, int durationTicks) {
        if (target != null) {
            this.owner = target;
        }
        if (this.owner == null) return;

        this.source = (source != null) ? source : this.owner;

        double cPower = 0.0;
        if (this.source != null && this.source.stats != null) {
            cPower = Math.max(0.0, this.source.stats.controlPower);
        }
        this.potencyMultiplier = 1.0 + (cPower * 0.50);

        int adjustedDuration = durationTicks;
        if (isCrowdControl && this.owner.stats != null) {
            double resist = Math.max(0.0, Math.min(0.75, this.owner.stats.controlResist));
            adjustedDuration = Math.max(15, (int) Math.round(durationTicks * (1.0 + cPower) * (1.0 - resist)));
        } else if (isDebuff) {
            adjustedDuration = Math.max(30, (int) Math.round(durationTicks * (1.0 + cPower * 0.50)));
        } else {
            adjustedDuration = Math.max(30, (int) Math.round(durationTicks * (1.0 + cPower * 0.25)));
        }

        boolean wasActive = this.active;
        this.accumulateactivetime = Math.min(MAX_ACTIVE_TIME, Math.max(1, adjustedDuration));
        this.active = true;
        if (!wasActive && this.owner.gp != null) {
            if (this instanceof BurnStatus) this.owner.gp.playSound(SoundURL.STATUS_BURN);
            else if (this instanceof FrozenStatus) this.owner.gp.playSound(SoundURL.STATUS_FREEZE);
            else if (this instanceof PoisonStatus) this.owner.gp.playSound(SoundURL.STATUS_POISON);
            else if (this instanceof StunStatus) this.owner.gp.playSound(SoundURL.STATUS_STUN);
            else if (this instanceof SleepStatus) this.owner.gp.playSound(SoundURL.STATUS_SLEEP);
            else if (this instanceof HealStatus) this.owner.gp.playSound(SoundURL.STATUS_HEAL);
            else if (this instanceof BuffStatus) this.owner.gp.playSound(SoundURL.STATUS_BUFF);
            else if (this instanceof CurseStatus) this.owner.gp.playSound(SoundURL.STATUS_CURSE);
            else if (this instanceof JudgmentStatus) this.owner.gp.playSound(SoundURL.STATUS_JUDGMENT);
            else if (this instanceof NatureStatus) this.owner.gp.playSound(SoundURL.STATUS_NATURE);
            else if (this instanceof CharmStatus) this.owner.gp.playSound(SoundURL.STATUS_CHARM);
            else if (this instanceof ShieldStatus) this.owner.gp.playSound(SoundURL.STATUS_SHIELD);
            else if (this instanceof DebuffStatus) this.owner.gp.playSound(SoundURL.STATUS_DEBUFF);
        }
        this.tickCounter = 0;
        this.framecount = 0;
        this.frameTick = 0;

        if (!wasActive) {
            onApply();
        } else {
            onRefresh();
        }
    }

    public void trigger() {
        activate(this.owner, this.owner, this.defaultDuration);
    }

    public void trigger(Entity target) {
        activate(null, target, this.defaultDuration);
    }

    public void trigger(Entity source, Entity target) {
        activate(source, target, this.defaultDuration);
    }

    public void deactivate() {
        if (!this.active) return;
        this.active = false;
        this.accumulateactivetime = 0;
        onExpire();
        this.source = null;
        this.potencyMultiplier = 1.0;
    }

    public void reapplyStatModifiers() {
        if (!this.active) return;
        resetModifierCache();
        applyStatModifiers();
    }

    public int getSourceBaseDamage() {
        if (source != null && source.stats != null) {
            return Math.max(1, source.stats.basedamage);
        }
        if (owner != null && owner.stats != null) {
            return Math.max(1, owner.stats.basedamage);
        }
        return 1;
    }

    protected double capPercentHpDamage(double percentHpDmg, double maxSourceRatio) {
        return Math.min(percentHpDmg, getSourceBaseDamage() * maxSourceRatio);
    }

    protected void dealStatusDamage(int dmg, boolean absorbWithShield, boolean showCritText) {
        dealStatusDamage(dmg, absorbWithShield, showCritText, entities.Element.NONE);
    }

    protected void dealStatusDamage(int dmg, boolean absorbWithShield, boolean showCritText, entities.Element element) {
        if (owner == null || owner.stats == null || owner.stats.hp <= 0) return;
        int finalDmg = Math.max(1, dmg);

        if (absorbWithShield && owner.stats.energyshield > 0) {
            int remain = finalDmg - owner.stats.energyshield;
            if (remain > 0) {
                owner.stats.energyshield = 0;
                owner.stats.hp = Math.max(0, owner.stats.hp - remain);
            } else {
                owner.stats.energyshield -= finalDmg;
            }
        } else {
            owner.stats.hp = Math.max(0, owner.stats.hp - finalDmg);
        }

        if (owner.gp != null && owner.gp.smg != null && owner.gp.smg.currentstate instanceof PlayState ps) {
            int tx = (owner.collisionbox != null) ? owner.centerX : owner.x;
            int ty = (owner.collisionbox != null) ? (owner.collisionbox.y - 6) : (owner.y - 80);
            if (element != null && element != entities.Element.NONE) {
                ps.dmgtext.add(new DamageText(tx, ty, String.valueOf(finalDmg), element.color, showCritText ? 34 : 22, showCritText, owner.gp));
            } else {
                ps.dmgtext.add(new DamageText(tx, ty, finalDmg, showCritText, false, owner.gp));
            }
        }

        if (owner.stats.hp <= 0) {
            if (owner instanceof FlyingEnemy fe) {
                fe.transitionState(FlyingEnemy.FlyingState.FLY_TO_FALL);
            } else if (owner.deadstate != null) {
                owner.changeState(owner.deadstate);
            }
            deactivate();
        }
    }

    public void updateFrames() {
        if (!active || frames == null || frames.length == 0) return;
        frameTick++;
        if (frameTick >= frameSpeed) {
            frameTick = 0;
            framecount++;
            if (framecount >= frames.length) {
                framecount = 0;
            }
        }
    }

    public void ownerupdate() {
        if (active == true) {
            if (accumulateactivetime > 0) {
                accumulateactivetime--;
                tickCounter++;
                onActiveTick();
            }
            if (accumulateactivetime <= 0) {
                deactivate();
            }
        }
    }

    public void update() {
        if (!active) return;
        updateFrames();
        ownerupdate();
    }

    public void draw(Graphics g) {
        if (!active || owner == null || owner.gp == null || frames == null || frames.length == 0) return;
        BufferedImage img = frames[framecount % frames.length];
        if (img == null) return;

        int scaleFactor = (owner instanceof entities.Playertest) ? 2 : Math.max(1, (int) Math.round(owner.scale));
        int drawW = Math.max(1, (int) Math.round(img.getWidth() * scaleFactor * drawScale));
        int drawH = Math.max(1, (int) Math.round(img.getHeight() * scaleFactor * drawScale));
        int drawX = (owner.centerX - owner.gp.cameraX) - drawW / 2 + offsetX;
        int drawY = drawAtCenter
        ? (owner.centerY - owner.gp.cameraY) - drawH / 2 + offsetY
        : (owner.collisionbox.y - owner.gp.cameraY) - drawH + 12 + offsetY;

        if (g instanceof Graphics2D g2) {
            Composite old = g2.getComposite();
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0.05f, Math.min(1.0f, drawAlpha))));
            g2.drawImage(img, drawX, drawY, drawW, drawH, null);
            g2.setComposite(old);
        } else {
            g.drawImage(img, drawX, drawY, drawW, drawH, null);
        }
    }

    protected void resetModifierCache() {}
    protected void applyStatModifiers() {}
    protected void removeStatModifiers() {}

    protected void onApply() {
        applyStatModifiers();
    }
    protected void onRefresh() {}
    protected void onActiveTick() {}
    protected void onExpire() {
        removeStatModifiers();
    }
}
