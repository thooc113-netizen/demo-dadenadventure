package StatusEffect;

import entities.Entity;

public class CurseStatus extends StatusEffect {
    private int reducedDamage = 0;
    private int reducedDefense = 0;
    private double reducedMobility = 0.0;
    public int executeFlatDamage = 15;
    public double sourceDmgPercent = 0.45;
    public double missingHpPercent = 0.08;

    public CurseStatus() { initDefaults(); }
    public CurseStatus(Entity owner) { super(owner); initDefaults(); }

    private void initDefaults() {
        this.name = "Curse";
        this.drawAtCenter = true;
        this.drawScale = 1.2;
        this.frameSpeed = 2;
        this.defaultDuration = 360;
        this.isDebuff = true;
        this.isCrowdControl = false;
    }

    @Override protected void resetModifierCache() { reducedDamage = 0; reducedDefense = 0; reducedMobility = 0.0; }

    @Override
    protected void applyStatModifiers() {
        if (owner == null || owner.stats == null) return;
        double dmgRatio = Math.min(0.35, 0.20 * potencyMultiplier);
        double defRatio = Math.min(0.40, 0.25 * potencyMultiplier);
        reducedDamage = Math.max(1, (int) Math.round(owner.stats.basedamage * dmgRatio));
        reducedDefense = (int) Math.round(owner.stats.defense * defRatio);
        reducedMobility = Math.min(0.35, owner.stats.mobility * 0.20);
        owner.stats.basedamage = Math.max(1, owner.stats.basedamage - reducedDamage);
        owner.stats.defense = Math.max(0, owner.stats.defense - reducedDefense);
        owner.stats.mobility = Math.max(0.35, owner.stats.mobility - reducedMobility);
    }

    @Override
    protected void removeStatModifiers() {
        if (owner == null || owner.stats == null) return;
        owner.stats.basedamage += reducedDamage;
        owner.stats.defense += reducedDefense;
        owner.stats.mobility += reducedMobility;
        reducedDamage = 0;
        reducedDefense = 0;
        reducedMobility = 0.0;
    }

    @Override
    protected void onExpire() {
        removeStatModifiers();
        if (owner == null || owner.stats == null) return;
        if (owner.stats.hp > 0) {
            int missingHp = Math.max(0, owner.stats.basemaxhp - owner.stats.hp);
            double hpDmg = capPercentHpDamage(missingHp * missingHpPercent, 1.50);
            double scaled = (getSourceBaseDamage() * sourceDmgPercent + hpDmg) * potencyMultiplier;
            int burstDmg = Math.max(executeFlatDamage, (int) Math.round(scaled));
            dealStatusDamage(burstDmg, true, true, entities.Element.DARK);
        }
    }
}
