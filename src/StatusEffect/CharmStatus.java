package StatusEffect;

import entities.Enemy;
import entities.Entity;
import entities.FlyingEnemy;

public class CharmStatus extends StatusEffect {
    private int reducedDamage = 0;
    private double reducedMobility = 0.0;

    public CharmStatus() { initDefaults(); }
    public CharmStatus(Entity owner) { super(owner); initDefaults(); }

    private void initDefaults() {
        this.name = "Charm";
        this.drawAtCenter = false;
        this.drawScale = 1.0;
        this.frameSpeed = 2;
        this.offsetY = 6;
        this.defaultDuration = 240;
        this.isDebuff = true;
        this.isCrowdControl = true;
    }

    @Override protected void resetModifierCache() { reducedDamage = 0; reducedMobility = 0.0; }

    @Override
    protected void applyStatModifiers() {
        if (owner == null || owner.stats == null) return;
        double dmgRatio = Math.min(0.45, 0.30 * potencyMultiplier);
        reducedDamage = Math.max(1, (int) Math.round(owner.stats.basedamage * dmgRatio));
        reducedMobility = 0.30;
        owner.stats.basedamage = Math.max(1, owner.stats.basedamage - reducedDamage);
        owner.stats.mobility = Math.max(0.35, owner.stats.mobility - reducedMobility);
    }

    @Override
    protected void removeStatModifiers() {
        if (owner == null || owner.stats == null) return;
        owner.stats.basedamage += reducedDamage;
        owner.stats.mobility += reducedMobility;
        reducedDamage = 0;
        reducedMobility = 0.0;
    }

    @Override
    protected void onActiveTick() {
        if (owner == null) return;
        if ((owner.stats != null && owner.stats.hp <= 0)
        || (owner instanceof FlyingEnemy fe && fe.isDying())) {
            deactivate();
            return;
        }
        if (owner instanceof Enemy enemy) {
            enemy.idleCounter = Math.max(enemy.idleCounter, 10);
            if (enemy.currentstate != enemy.idlestate
            && enemy.currentstate != enemy.hitstate
            && enemy.currentstate != enemy.deadstate
            && enemy.idlestate != null) {
                enemy.changeState(enemy.idlestate);
            }
        }
    }
}
