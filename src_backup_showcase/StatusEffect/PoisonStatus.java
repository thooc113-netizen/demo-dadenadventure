package StatusEffect;

import entities.Entity;

public class PoisonStatus extends StatusEffect {
    public int tickInterval = 60;
    public int flatDamagePerTick = 5;
    public double sourceDmgPercent = 0.12;
    public double maxHpPercentPerTick = 0.025;

    public PoisonStatus() { initDefaults(); }
    public PoisonStatus(Entity owner) { super(owner); initDefaults(); }

    private void initDefaults() {
        this.name = "Poison";
        this.drawAtCenter = true;
        this.drawScale = 1.2;
        this.frameSpeed = 2;
        this.defaultDuration = 360;
        this.isDebuff = true;
        this.isCrowdControl = false;
    }

    @Override
    protected void onActiveTick() {
        if (owner == null || owner.stats == null || owner.stats.hp <= 0) return;
        if (tickCounter % tickInterval == 0) {
            double hpDmg = capPercentHpDamage(owner.stats.basemaxhp * maxHpPercentPerTick, 0.60);
            double scaled = (getSourceBaseDamage() * sourceDmgPercent + hpDmg) * potencyMultiplier;
            int dmg = Math.max(flatDamagePerTick, (int) Math.round(scaled));
            dealStatusDamage(dmg, false, false, entities.Element.POISON);
        }
    }
}
