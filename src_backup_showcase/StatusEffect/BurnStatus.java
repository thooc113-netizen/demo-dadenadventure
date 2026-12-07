package StatusEffect;

import entities.Entity;

public class BurnStatus extends StatusEffect {
    public int tickInterval = 45;
    public int burnDamagePerTick = 8;
    public double sourceDmgPercent = 0.16;
    public double targetMaxHpPercent = 0.01;
    private int defenseReduced = 0;

    public BurnStatus() { initDefaults(); }
    public BurnStatus(Entity owner) { super(owner); initDefaults(); }

    private void initDefaults() {
        this.name = "Burn";
        this.drawAtCenter = true;
        this.drawScale = 0.90;
        this.offsetY = -8;
        this.drawAlpha = 0.88f;
        this.frameSpeed = 2;
        this.defaultDuration = 300;
        this.isDebuff = true;
        this.isCrowdControl = false;
    }

    @Override protected void resetModifierCache() { defenseReduced = 0; }

    @Override
    protected void applyStatModifiers() {
        if (owner == null || owner.stats == null) return;
        double shredRatio = Math.min(0.35, 0.15 * potencyMultiplier);
        defenseReduced = (int) Math.round(owner.stats.defense * shredRatio);
        owner.stats.defense = Math.max(0, owner.stats.defense - defenseReduced);
    }

    @Override
    protected void removeStatModifiers() {
        if (owner != null && owner.stats != null && defenseReduced > 0) {
            owner.stats.defense += defenseReduced;
            defenseReduced = 0;
        }
    }

    @Override
    protected void onActiveTick() {
        if (owner == null || owner.stats == null || owner.stats.hp <= 0) return;
        if (tickCounter % tickInterval == 0) {
            double hpDmg = capPercentHpDamage(owner.stats.basemaxhp * targetMaxHpPercent, 0.50);
            double scaled = (getSourceBaseDamage() * sourceDmgPercent + hpDmg) * potencyMultiplier;
            int dmg = Math.max(burnDamagePerTick, (int) Math.round(scaled));
            dealStatusDamage(dmg, true, false, entities.Element.FIRE);
        }
    }
}
