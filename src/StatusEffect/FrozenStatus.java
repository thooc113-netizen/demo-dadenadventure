package StatusEffect;

import java.awt.image.BufferedImage;

import GameStates.PlayState;
import entities.Entity;
import entities.FlyingEnemy;
import entities.GetImageClass;
import entities.VFXDraw;

public class FrozenStatus extends StatusEffect {
    private double addedDefMod = 0.0;

    public FrozenStatus() { initDefaults(); }
    public FrozenStatus(Entity owner) { super(owner); initDefaults(); }

    private void initDefaults() {
        this.name = "Frozen";
        this.drawAtCenter = true;
        this.drawScale = 1.35;
        this.drawAlpha = 0.65f;
        this.frameSpeed = 2;
        this.defaultDuration = 180;
        this.isDebuff = true;
        this.isCrowdControl = true;
    }

    @Override protected void resetModifierCache() { addedDefMod = 0.0; }

    @Override
    protected void applyStatModifiers() {
        if (owner != null && owner.stats != null) {
            addedDefMod = 0.15;
            owner.stats.defmod += addedDefMod;
        }
    }

    @Override
    protected void removeStatModifiers() {
        if (owner != null && owner.stats != null && addedDefMod > 0) {
            owner.stats.defmod = Math.max(0.1, owner.stats.defmod - addedDefMod);
            addedDefMod = 0.0;
        }
    }

    @Override
    protected void onApply() {
        if (owner == null) return;
        lockEntity();
        if (owner.currentstate != null) owner.currentstate.currentframe = 0;
        applyStatModifiers();
    }

    @Override
    protected void onActiveTick() {
        if (owner == null) return;
        if ((owner.stats != null && owner.stats.hp <= 0)
        || (owner instanceof FlyingEnemy fe && fe.isDying())) {
            deactivate();
            return;
        }
        lockEntity();
        if (owner.currentstate != null) owner.currentstate.currentframe = 0;
        if (owner.currentstate != owner.idlestate
        && owner.currentstate != owner.hitstate
        && owner.currentstate != owner.deadstate
        && owner.idlestate != null) {
            if (!owner.isGrounded() && owner.fallstate != null) {
                owner.changeState(owner.fallstate);
                owner.fallstate.currentframe = 0;
            } else {
                owner.changeState(owner.idlestate);
                if (owner.currentstate != null) owner.currentstate.currentframe = 0;
            }
        }
    }

    @Override
    protected void onExpire() {
        if (owner == null) return;
        owner.abletojump = true;
        owner.abletodash = true;
        owner.abletorun = true;
        owner.abletotransition = true;
        owner.ableToMove = true;
        removeStatModifiers();

        if (owner.gp != null && owner.gp.smg != null && owner.gp.smg.currentstate instanceof PlayState ps) {
            BufferedImage[] shatterFrames = new GetImageClass().loadStatusFrozenShatter();
            if (shatterFrames != null && shatterFrames[0] != null) {
                VFXDraw shatter = new VFXDraw(0, 0, owner.centerX, owner.centerY, shatterFrames, owner, owner.gp);
                int scaleFactor = (owner instanceof entities.Playertest) ? 2 : Math.max(1, (int) Math.round(owner.scale));
                shatter.vfxscale = 1.0;
                shatter.drawScale = scaleFactor * 1.35;
                shatter.ignoreEntityScale = true;
                shatter.speed = 1;
                shatter.followentity = true;
                ps.forevfx.add(shatter);
            }
        }
    }

    private void lockEntity() {
        owner.abletojump = false;
        owner.abletodash = false;
        owner.abletorun = false;
        owner.abletotransition = false;
        owner.ableToMove = false;
        owner.speed = 0;
    }
}
