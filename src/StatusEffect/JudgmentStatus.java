package StatusEffect;

import entities.Entity;

public class JudgmentStatus extends StatusEffect {
    public int tickInterval = 60;
    public int smiteFlatDamage = 10;
    public double sourceDmgPercent = 0.18;
    public double maxHpPercentPerTick = 0.025;
    private int reducedDefense = 0;
    private double reducedHaste = 0.0;

    public JudgmentStatus() { initDefaults(); }
    public JudgmentStatus(Entity owner) { super(owner); initDefaults(); }

    private void initDefaults() {
        this.name = "Judgment";
        this.drawAtCenter = true;
        this.drawScale = 0.75;
        this.frameSpeed = 2;
        this.defaultDuration = 300;
        this.isDebuff = true;
        this.isCrowdControl = false;
    }

    @Override protected void resetModifierCache() { reducedDefense = 0; reducedHaste = 0.0; }

    @Override
    protected void applyStatModifiers() {
        if (owner == null || owner.stats == null) return;
        double defRatio = Math.min(0.50, 0.30 * potencyMultiplier);
        double hasteRatio = Math.min(0.30, 0.15 * potencyMultiplier);
        reducedDefense = (int) Math.round(owner.stats.defense * defRatio);
        reducedHaste = Math.min(0.30, owner.stats.haste * hasteRatio);
        owner.stats.defense = Math.max(0, owner.stats.defense - reducedDefense);
        owner.stats.haste = Math.max(0.5, owner.stats.haste - reducedHaste);
    }

    @Override
    protected void removeStatModifiers() {
        if (owner == null || owner.stats == null) return;
        owner.stats.defense += reducedDefense;
        owner.stats.haste += reducedHaste;
        reducedDefense = 0;
        reducedHaste = 0.0;
    }

    @Override
    protected void onActiveTick() {
        if (owner == null || owner.stats == null || owner.stats.hp <= 0) return;
        if (tickCounter % tickInterval == 0) {
            double hpDmg = capPercentHpDamage(owner.stats.basemaxhp * maxHpPercentPerTick, 0.65);
            double scaled = (getSourceBaseDamage() * sourceDmgPercent + hpDmg) * potencyMultiplier;
            int dmg = Math.max(smiteFlatDamage, (int) Math.round(scaled));
            dealStatusDamage(dmg, false, false, entities.Element.HOLY);
        }
    }
}
