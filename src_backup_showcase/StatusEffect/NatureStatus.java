package StatusEffect;

import entities.Entity;

public class NatureStatus extends StatusEffect {
    public int tickInterval = 30;
    public int staminaPerTick = 5;
    public int hpPerTick = 4;
    public int shieldPerTick = 3;
    private double bonusMobility = 0.0;
    private double bonusHaste = 0.0;

    public NatureStatus() { initDefaults(); }
    public NatureStatus(Entity owner) { super(owner); initDefaults(); }

    private void initDefaults() {
        this.name = "Nature";
        this.drawAtCenter = true;
        this.drawScale = 0.75;
        this.frameSpeed = 2;
        this.defaultDuration = 360;
        this.isDebuff = false;
        this.isCrowdControl = false;
    }

    @Override protected void resetModifierCache() { bonusMobility = 0.0; bonusHaste = 0.0; }

    @Override
    protected void applyStatModifiers() {
        if (owner == null || owner.stats == null) return;
        bonusMobility = 0.15;
        bonusHaste = 0.10;
        owner.stats.mobility += bonusMobility;
        owner.stats.haste += bonusHaste;
    }

    @Override
    protected void removeStatModifiers() {
        if (owner == null || owner.stats == null) return;
        owner.stats.mobility = Math.max(0.4, owner.stats.mobility - bonusMobility);
        owner.stats.haste = Math.max(0.5, owner.stats.haste - bonusHaste);
        bonusMobility = 0.0;
        bonusHaste = 0.0;
    }

    @Override
    protected void onActiveTick() {
        if (owner == null || owner.stats == null || owner.stats.hp <= 0) return;
        if (tickCounter % tickInterval == 0) {
            int hpHeal = Math.max(hpPerTick, (int) Math.round(owner.stats.basemaxhp * 0.012 * potencyMultiplier));
            owner.stats.hp = Math.min(owner.stats.basemaxhp, owner.stats.hp + hpHeal);
            owner.stats.stamina = Math.min(owner.stats.basestamina, owner.stats.stamina + staminaPerTick);
            if (owner.stats.maxenergyshield > 0) {
                int shieldHeal = Math.max(shieldPerTick, (int) Math.round(owner.stats.maxenergyshield * 0.02 * potencyMultiplier));
                owner.stats.energyshield = Math.min(owner.stats.maxenergyshield, owner.stats.energyshield + shieldHeal);
            }
        }
    }
}
