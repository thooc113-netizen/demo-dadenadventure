package StatusEffect;

import entities.Entity;
import entities.FlyingEnemy;

public class SleepStatus extends StatusEffect {
    public SleepStatus() { initDefaults(); }
    public SleepStatus(Entity owner) { super(owner); initDefaults(); }

    private void initDefaults() {
        this.name = "Sleep";
        this.drawAtCenter = false;
        this.drawScale = 1.0;
        this.frameSpeed = 2;
        this.offsetY = 6;
        this.defaultDuration = 240;
        this.isDebuff = true;
        this.isCrowdControl = true;
    }

    @Override
    protected void onApply() {
        if (owner == null) return;
        lockOwner();
    }

    @Override
    protected void onActiveTick() {
        if (owner == null) return;
        if ((owner.stats != null && owner.stats.hp <= 0)
        || (owner instanceof FlyingEnemy fe && fe.isDying())) {
            deactivate();
            return;
        }
        if (tickCounter > 3 && owner.hitFlashTimer > 0) {
            deactivate();
            return;
        }
        lockOwner();
        if (owner.currentstate != owner.idlestate
        && owner.currentstate != owner.hitstate
        && owner.currentstate != owner.deadstate) {
            if (!owner.isGrounded() && owner.fallstate != null) {
                if (owner.currentstate != owner.fallstate) owner.changeState(owner.fallstate);
            } else if (owner.idlestate != null) {
                owner.changeState(owner.idlestate);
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
    }

    private void lockOwner() {
        owner.abletojump = false;
        owner.abletodash = false;
        owner.abletorun = false;
        owner.abletotransition = false;
        owner.ableToMove = false;
        owner.speed = 0;
    }
}
