package StatusEffect;

import entities.Entity;

public class HealStatus extends StatusEffect {
    public int tickInterval = 60;
    public int flatHealPerTick = 12;
    public double maxHpPercentPerTick = 0.03;
    public double sourceDmgPercent = 0.12;

    public HealStatus() { initDefaults(); }
    public HealStatus(Entity owner) {
        super(owner);
        initDefaults();
        this.frameSpeed = 2;
        this.offsetY = -100;
        this.drawScale = 1.5;
    }

    private void initDefaults() {
        this.name = "Heal";
        this.drawAtCenter = true;
        this.drawScale = 0.75;
        this.frameSpeed = 2;
        this.defaultDuration = 300;
        this.isDebuff = false;
        this.isCrowdControl = false;
    }

    @Override
    protected void onActiveTick() {
        if (owner == null || owner.stats == null || owner.stats.hp <= 0) return;
        if (tickCounter % tickInterval == 0) {
            double scaled = (owner.stats.basemaxhp * maxHpPercentPerTick + getSourceBaseDamage() * sourceDmgPercent) * potencyMultiplier;
            int heal = Math.max(flatHealPerTick, (int) Math.round(scaled));
            owner.stats.hp = Math.min(owner.stats.basemaxhp, owner.stats.hp + heal);
        }
    }
}
