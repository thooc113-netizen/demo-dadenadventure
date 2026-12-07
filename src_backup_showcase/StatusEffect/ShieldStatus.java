package StatusEffect;

import entities.Entity;

public class ShieldStatus extends StatusEffect {
    public int bonusShieldAmount = 60;
    private int grantedShield = 0;

    public ShieldStatus() { initDefaults(); }
    public ShieldStatus(Entity owner) { super(owner); initDefaults(); }

    private void initDefaults() {
        this.name = "Shield";
        this.drawAtCenter = true;
        this.drawScale = 1.1;
        this.frameSpeed = 2;
        this.defaultDuration = 360;
        this.isDebuff = false;
        this.isCrowdControl = false;
    }

    @Override protected void resetModifierCache() { grantedShield = 0; }

    @Override
    protected void applyStatModifiers() {
        if (owner == null || owner.stats == null) return;
        int scaledShield = (int) Math.round((owner.stats.basemaxhp * 0.20 + owner.stats.maxenergyshield * 0.25) * potencyMultiplier);
        grantedShield = Math.max(bonusShieldAmount, scaledShield);
        owner.stats.maxenergyshield += grantedShield;
        owner.stats.energyshield = Math.min(owner.stats.maxenergyshield, owner.stats.energyshield + grantedShield);
    }

    @Override
    protected void removeStatModifiers() {
        if (owner == null || owner.stats == null || grantedShield <= 0) return;
        owner.stats.maxenergyshield = Math.max(0, owner.stats.maxenergyshield - grantedShield);
        owner.stats.energyshield = Math.min(owner.stats.energyshield, owner.stats.maxenergyshield);
        grantedShield = 0;
    }

    @Override
    protected void onRefresh() {
        if (owner == null || owner.stats == null) return;
        owner.stats.energyshield = Math.min(owner.stats.maxenergyshield, owner.stats.energyshield + grantedShield);
    }
}
