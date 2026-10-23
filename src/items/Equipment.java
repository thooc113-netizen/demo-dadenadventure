package items;

import items.Rarity.rarity;

public class Equipment extends Item {

    public enum EquipType {
        WEAPON,
        HEAD,
        CHEST,
        SHIELD,
        BOOTS,
        GAUNTLET,
        RING,
        ARTIFACT;
    }

    public EquipType equipType;

    public int level = 1;
    public int upgradelevel = 0;

    public int baseatkBonus;
    public int basedefBonus;
    public int basehpBonus;

    public int finalatkBonus;
    public int finaldefBonus;
    public int finalhpBonus;

    public int gearScore;

    public Equipment(int id, String name, EquipType equipType, rarity r) {
        super(id, name, r);
        this.equipType = equipType;
        this.type = ItemType.EQUIP;
    }

    public Equipment(Equipment item) {
        super(item);
        this.level = item.level;
        this.upgradelevel = item.upgradelevel;
        this.baseatkBonus = item.baseatkBonus;
        this.basedefBonus = item.basedefBonus;
        this.basehpBonus = item.basehpBonus;
        this.equipType = item.equipType;
        this.finalatkBonus = item.finalatkBonus;
        this.finaldefBonus = item.finaldefBonus;
        this.finalhpBonus = item.finalhpBonus;
        this.gearScore = item.gearScore;
    }

    public void calculateStats() {
        int safeLevel = Math.max(1, this.level);
        double levelCurve = Math.pow(safeLevel - 1, 1.3);
        double rarityMult = this.rarestatus.rarityMultiplier();
        float upgradeMultiplier = 1.0f + (this.upgradelevel * 0.08f);
        if (this.baseatkBonus > 0) {
            double atkGrowth = this.baseatkBonus * 0.15;
            double levelBonus = atkGrowth * levelCurve * rarityMult;
            int rawAtk = this.baseatkBonus + (int) Math.round(levelBonus);
            this.finalatkBonus = Math.round(rawAtk * upgradeMultiplier);
        } else {
            this.finalatkBonus = 0;
        }

        if (this.basedefBonus > 0) {
            double defGrowth = this.basedefBonus * 0.15;
            double levelBonus = defGrowth * levelCurve * rarityMult;
            int rawDef = this.basedefBonus + (int) Math.round(levelBonus);
            this.finaldefBonus = Math.round(rawDef * upgradeMultiplier);
        } else {
            this.finaldefBonus = 0;
        }
        if (this.basehpBonus > 0) {
            double hpGrowth = this.basehpBonus * 0.20;
            double levelBonus = hpGrowth * levelCurve * rarityMult;
            int rawHp = this.basehpBonus + (int) Math.round(levelBonus);
            this.finalhpBonus = Math.round(rawHp * upgradeMultiplier);
        } else {
            this.finalhpBonus = 0;
        }

        this.gearScore = getGearScore();
    }

    public int getGearScore() {
        double statWeight = (this.finalatkBonus * 2.5)
                          + (this.finaldefBonus * 2.0)
                          + (this.finalhpBonus * 0.5);
        double rarityBonus = this.rarestatus.rarityMultiplier() * 10.0;
        return (int) Math.round(statWeight + rarityBonus + (this.level * 2));
    }
}