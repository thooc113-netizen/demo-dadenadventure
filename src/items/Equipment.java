package items;

import java.util.ArrayList;
import java.util.List;
import entities.StatModifier;
import entities.StatModifier.StatType;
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

    public double baseHasteBonus;
    public double baseMobilityBonus;
    public double baseCritRateBonus;
    public double baseBlockRateBonus;

    public int finalatkBonus;
    public int finaldefBonus;
    public int finalhpBonus;
    public int finalEnergyShieldBonus;
    public int finalManaBonus;
    public int finalSoulEnergyBonus;

    public double finalHasteBonus;
    public double finalMobilityBonus;
    public double finalCritRateBonus;
    public double finalCritSeverityBonus;
    public double finalArmorPenBonus;
    public double finalSkillRecoveryBonus;
    public double finalControlPowerBonus;
    public double finalHpRegenBonus;
    public double finalBlockRateBonus;
    public double finalBlockSeverityBonus;
    public double finalControlResistBonus;
    public double finalExpGainBonus;

    public int gearScore;

    public int Durability;
    public int MaxDurability;

    public List<StatModifier> substats = new ArrayList<>();

    public Equipment(int id, String name, EquipType equipType, rarity r) {
        super(id, name, r);
        this.equipType = equipType;
        this.type = ItemType.EQUIP;
        if(this.rarestatus.rare  == rarity.COMMON) this.MaxDurability = 50;
        else if((this.rarestatus.rare  == rarity.UNCOMMON)) this.MaxDurability = 100;
        else if((this.rarestatus.rare  == rarity.RARE)) this.MaxDurability = 200;
        else if((this.rarestatus.rare  == rarity.EPIC)) this.MaxDurability = 500;
        else if((this.rarestatus.rare  == rarity.LEGENDARY)) this.MaxDurability = 1000;
        else if((this.rarestatus.rare  == rarity.MYTHIC)) this.MaxDurability = 2500;
        this.Durability = MaxDurability/2;
    }

    public Equipment(Equipment item) {
        super(item);
        this.level = item.level;
        this.upgradelevel = item.upgradelevel;
        this.equipType = item.equipType;

        this.baseatkBonus = item.baseatkBonus;
        this.basedefBonus = item.basedefBonus;
        this.basehpBonus = item.basehpBonus;

        this.baseHasteBonus = item.baseHasteBonus;
        this.baseMobilityBonus = item.baseMobilityBonus;
        this.baseCritRateBonus = item.baseCritRateBonus;
        this.baseBlockRateBonus = item.baseBlockRateBonus;
        this.MaxDurability = item.MaxDurability;
        this.Durability = item.Durability;
        rollSubstats();
    }

    public void rollSubstats() {
        this.substats.clear();

        int numSubstats = 1;
        if (this.rarestatus != null && this.rarestatus.rare != null) {
            switch (this.rarestatus.rare) {
                case COMMON:    numSubstats = 1; break;
                case UNCOMMON:  numSubstats = 2; break;
                case RARE:      numSubstats = 3; break;
                case EPIC:      numSubstats = 4; break;
                case LEGENDARY:
                case MYTHIC:    numSubstats = 5; break;
            }
        }

        StatType[] allTypes = StatType.values();
        for (int i = 0; i < numSubstats; i++) {
            int randomIndex = (int) (Math.random() * allTypes.length);
            StatModifier mod = new StatModifier(null, allTypes[randomIndex], this);
            mod.RandomSubstats();
            this.substats.add(mod);
        }

        calculateStats();
    }

    public void calculateStats() {
        int safeLevel = Math.max(1, this.level);
        double levelCurve = Math.pow(safeLevel - 1, 1.3);
        double rarityMult = (this.rarestatus != null) ? this.rarestatus.rarityMultiplier() : 1.0;
        float upgradeMultiplier = 1.0f + (this.upgradelevel * 0.08f);

        
        if (this.baseatkBonus > 0) {
            double levelBonus = (this.baseatkBonus * 0.15) * levelCurve * rarityMult;
            this.finalatkBonus = Math.round((this.baseatkBonus + (int) Math.round(levelBonus)) * upgradeMultiplier);
        } else {
            this.finalatkBonus = 0;
        }

        if (this.basedefBonus > 0) {
            double levelBonus = (this.basedefBonus * 0.15) * levelCurve * rarityMult;
            this.finaldefBonus = Math.round((this.basedefBonus + (int) Math.round(levelBonus)) * upgradeMultiplier);
        } else {
            this.finaldefBonus = 0;
        }

        if (this.basehpBonus > 0) {
            double levelBonus = (this.basehpBonus * 0.20) * levelCurve * rarityMult;
            this.finalhpBonus = Math.round((this.basehpBonus + (int) Math.round(levelBonus)) * upgradeMultiplier);
        } else {
            this.finalhpBonus = 0;
        }

        double percentLevelFactor = 1.0 + (0.06 * Math.sqrt(safeLevel - 1));
        double percentRarityFactor = 1.0 + ((rarityMult - 1.0) * 0.25);
        double percentUpgradeFactor = 1.0 + (this.upgradelevel * 0.03);

        this.finalHasteBonus = (this.baseHasteBonus > 0)
                ? this.baseHasteBonus * percentLevelFactor * percentRarityFactor * percentUpgradeFactor : 0.0;
        this.finalMobilityBonus = (this.baseMobilityBonus > 0)
                ? this.baseMobilityBonus * percentLevelFactor * percentRarityFactor * percentUpgradeFactor : 0.0;
        this.finalCritRateBonus = (this.baseCritRateBonus > 0)
                ? this.baseCritRateBonus * percentLevelFactor * percentRarityFactor * percentUpgradeFactor : 0.0;
        this.finalBlockRateBonus = (this.baseBlockRateBonus > 0)
                ? this.baseBlockRateBonus * percentLevelFactor * percentRarityFactor * percentUpgradeFactor : 0.0;

        this.finalEnergyShieldBonus = 0;
        this.finalManaBonus = 0;
        this.finalSoulEnergyBonus = 0;
        this.finalCritSeverityBonus = 0.0;
        this.finalArmorPenBonus = 0.0;
        this.finalSkillRecoveryBonus = 0.0;
        this.finalControlPowerBonus = 0.0;
        this.finalHpRegenBonus = 0.0;
        this.finalBlockSeverityBonus = 0.0;
        this.finalControlResistBonus = 0.0;
        this.finalExpGainBonus = 0.0;

        
        if (this.substats != null) {
            for (StatModifier mod : this.substats) {
                mod.recalculate();

                this.finalatkBonus          += Math.round(mod.damage);
                this.finaldefBonus          += Math.round(mod.defense);
                this.finalhpBonus           += Math.round(mod.maxHp);
                this.finalEnergyShieldBonus += Math.round(mod.maxEnergyShield);
                this.finalManaBonus         += Math.round(mod.maxMana);
                this.finalSoulEnergyBonus   += Math.round(mod.maxSoulEnergy);

                this.finalHasteBonus         += mod.haste;
                this.finalMobilityBonus      += mod.mobility;
                this.finalCritRateBonus      += mod.critRate;
                this.finalCritSeverityBonus  += mod.critSeverity;
                this.finalArmorPenBonus      += mod.armorPen;
                this.finalSkillRecoveryBonus += mod.skillRecovery;
                this.finalControlPowerBonus  += mod.controlPower;
                this.finalHpRegenBonus       += mod.hpRegen;
                this.finalBlockRateBonus     += mod.blockRate;
                this.finalBlockSeverityBonus += mod.blockSeverity;
                this.finalControlResistBonus += mod.controlResist;
                this.finalExpGainBonus       += mod.expGain;
            }
        }

        
        this.finalHasteBonus         = Math.min(0.35, round3(this.finalHasteBonus));
        this.finalMobilityBonus      = Math.min(0.35, round3(this.finalMobilityBonus));
        this.finalCritRateBonus      = Math.min(0.25, round3(this.finalCritRateBonus));
        this.finalBlockRateBonus     = Math.min(0.40, round3(this.finalBlockRateBonus));
        this.finalArmorPenBonus      = Math.min(0.35, round3(this.finalArmorPenBonus));
        this.finalSkillRecoveryBonus = Math.min(0.35, round3(this.finalSkillRecoveryBonus));
        this.finalCritSeverityBonus  = Math.min(0.80, round3(this.finalCritSeverityBonus));
        this.finalBlockSeverityBonus = Math.min(0.50, round3(this.finalBlockSeverityBonus));
        this.finalControlPowerBonus  = Math.min(0.40, round3(this.finalControlPowerBonus));
        this.finalControlResistBonus = Math.min(0.40, round3(this.finalControlResistBonus));
        this.finalExpGainBonus       = Math.min(0.50, round3(this.finalExpGainBonus));
        this.finalHpRegenBonus       = round3(this.finalHpRegenBonus);
        // gear score
        double flatWeight = (this.finalatkBonus * 2.5)
                          + (this.finaldefBonus * 2.0)
                          + (this.finalhpBonus * 0.5)
                          + (this.finalEnergyShieldBonus * 0.8)
                          + (this.finalManaBonus * 0.4)
                          + (this.finalSoulEnergyBonus * 1.2)
                          + (this.finalHpRegenBonus * 3.0);

        double percentWeight = (this.finalHasteBonus * 100 * 3.0)
                             + (this.finalMobilityBonus * 100 * 2.5)
                             + (this.finalCritRateBonus * 100 * 4.0)
                             + (this.finalCritSeverityBonus * 100 * 1.5)
                             + (this.finalArmorPenBonus * 100 * 3.0)
                             + (this.finalSkillRecoveryBonus * 100 * 2.5)
                             + (this.finalBlockRateBonus * 100 * 3.0)
                             + (this.finalBlockSeverityBonus * 100 * 2.0)
                             + (this.finalControlPowerBonus * 100 * 2.0)
                             + (this.finalControlResistBonus * 100 * 2.0)
                             + (this.finalExpGainBonus * 100 * 1.5);

        double rarityBonus = rarityMult * 10.0;
        this.gearScore = (int) Math.round(flatWeight + percentWeight + rarityBonus + (safeLevel * 2));
        if (this.MaxDurability > 0 && this.Durability <= 0) {
            this.finalatkBonus = 0;
            this.finaldefBonus = 0;
            this.finalhpBonus = 0;
            this.finalEnergyShieldBonus = 0;
            this.finalManaBonus = 0;
            this.finalSoulEnergyBonus = 0;

            this.finalHasteBonus = 0.0;
            this.finalMobilityBonus = 0.0;
            this.finalCritRateBonus = 0.0;
            this.finalCritSeverityBonus = 0.0;
            this.finalArmorPenBonus = 0.0;
            this.finalSkillRecoveryBonus = 0.0;
            this.finalControlPowerBonus = 0.0;
            this.finalHpRegenBonus = 0.0;
            this.finalBlockRateBonus = 0.0;
            this.finalBlockSeverityBonus = 0.0;
            this.finalControlResistBonus = 0.0;
            this.finalExpGainBonus = 0.0;
        }
    }

    private double round3(double val) {
        return Math.round(val * 1000.0) / 1000.0;
    }
}