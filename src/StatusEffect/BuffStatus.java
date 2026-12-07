package StatusEffect;

import entities.Entity;

public class BuffStatus extends StatusEffect {
    private int bonusDamage = 0;
    private double bonusHaste = 0.0;
    private double bonusMobility = 0.0;

    public BuffStatus() { initDefaults(); }
    public BuffStatus(Entity owner) { super(owner); initDefaults(); }

    private void initDefaults() {
        this.name = "Buff";
        this.drawAtCenter = true;
        this.drawScale = 1.5;
        this.frameSpeed = 2;
        this.defaultDuration = 420;
        this.offsetY = + 15;
        this.isDebuff = false;
        this.isCrowdControl = false;
    }

    @Override protected void resetModifierCache() { bonusDamage = 0; bonusHaste = 0.0; bonusMobility = 0.0; }

    @Override
    protected void applyStatModifiers() {
        if (owner == null || owner.stats == null) return;
        bonusDamage = Math.max(3, (int) Math.round(owner.stats.basedamage * 0.20));
        bonusHaste = 0.20;
        bonusMobility = 0.20;
        owner.stats.basedamage += bonusDamage;
        owner.stats.haste += bonusHaste;
        owner.stats.mobility += bonusMobility;
    }

    @Override
    protected void removeStatModifiers() {
        if (owner == null || owner.stats == null) return;
        owner.stats.basedamage = Math.max(1, owner.stats.basedamage - bonusDamage);
        owner.stats.haste = Math.max(0.5, owner.stats.haste - bonusHaste);
        owner.stats.mobility = Math.max(0.4, owner.stats.mobility - bonusMobility);
        bonusDamage = 0;
        bonusHaste = 0.0;
        bonusMobility = 0.0;
    }
}
