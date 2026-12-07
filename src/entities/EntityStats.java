package entities;

public class EntityStats {
    public int hp;
    public int energyshield;
    public int stamina;

    public int level = 1;
    public int exp = 0;
    public int expToNextLevel = 100;
    public int activeSkillPoints = 0;
    public int passiveSkillPoints = 0;

    public int hitrange;
    public int invinciblecounter;
    public int flashcounter;
    public int staminarecoverspeed;
    public int hpRegenTick = 0;

    public int unitBaseMaxHp = 120;
    public int unitBaseEnergyShield = 60;
    public int unitBaseStamina = 100;
    public int unitBaseDamage = 24;
    public int unitBaseDefense = 8;

    public int rawBaseMaxHp = 120;
    public int rawMaxEnergyShield = 60;
    public int rawBaseStamina = 100;
    public int rawBaseDamage = 24;
    public int rawBaseDefense = 8;
    public double rawDefMod = 1.0;

    public double rawHaste = 1.0;
    public int rawArmorPen = 0;
    public double rawCritRate = 0.05;
    public double rawCritSeverity = 1.50;
    public double rawSkillRecovery = 0.0;
    public double rawControlPower = 0.0;

    public double rawHpRegen = 0.0;
    public double rawStaminaRegen = 8.0;
    public double rawBlockRate = 0.05;
    public double rawBlockSeverity = 0.40;
    public double rawControlResist = 0.0;

    public double rawMobility = 1.0;
    public double rawExpGain = 1.0;

    public int basemaxhp = 120;
    public int maxenergyshield = 60;
    public int basestamina = 100;
    public int basedamage = 24;
    public int defense = 8;
    public double defmod = 1.0;

    public static final double MAX_HASTE = 3.50;
    public double haste = 1.0;
    public int armorPen = 0;
    public double armorPenPercent = 0.0;
    public double critRate = 0.05;
    public double critSeverity = 1.50;
    public double skillRecovery = 0.0;
    public double controlPower = 0.0;

    public double hpRegen = 0.0;
    public double staminaRegen = 8.0;
    public double staminaRegenAccum = 0.0;
    public double blockRate = 0.05;
    public double blockSeverity = 0.40;
    public double controlResist = 0.0;

    public double mobility = 1.0;
    public double expGain = 1.0;
    public double unitBaseSoulEnergy = 99999.0;
    public double rawMaxSoulEnergy = 99999.0;
    public double soulEnergy = 99999.0;
    public double maxsoulEnergy = 99999.0;
    public double soulDecayRate = 0.015;

    public void recalculatePlayerRawStats() {
        int lv = Math.max(1, this.level) - 1;

        this.rawBaseMaxHp = this.unitBaseMaxHp + (lv * 20) + (int) Math.round(3.5 * Math.pow(lv, 1.15));
        this.rawMaxEnergyShield = this.unitBaseEnergyShield + (lv * 10) + (int) Math.round(2.0 * Math.pow(lv, 1.15));
        this.rawBaseStamina = this.unitBaseStamina + (lv * 4);
        this.rawBaseDamage = this.unitBaseDamage + (lv * 3) + (int) Math.round(0.6 * Math.pow(lv, 1.15));
        this.rawBaseDefense = this.unitBaseDefense + (lv * 2) + (int) Math.round(0.4 * Math.pow(lv, 1.12));
        this.rawMaxSoulEnergy = this.unitBaseSoulEnergy + (lv * 5);
    }

    public void updatePlayerStats(Playertest p) {
        recalculatePlayerRawStats();

        this.basemaxhp = this.rawBaseMaxHp;
        this.maxenergyshield = this.rawMaxEnergyShield;
        this.basestamina = this.rawBaseStamina;
        this.basedamage = this.rawBaseDamage;
        this.defense = this.rawBaseDefense;
        this.defmod = this.rawDefMod;

        this.haste = this.rawHaste;
        this.armorPen = this.rawArmorPen;
        this.armorPenPercent = 0.0;
        this.critRate = this.rawCritRate;
        this.critSeverity = this.rawCritSeverity;
        this.skillRecovery = this.rawSkillRecovery;
        this.controlPower = this.rawControlPower;

        this.hpRegen = this.rawHpRegen;
        this.staminaRegen = this.rawStaminaRegen;
        this.blockRate = this.rawBlockRate;
        this.blockSeverity = this.rawBlockSeverity;
        this.controlResist = this.rawControlResist;

        this.mobility = this.rawMobility;
        this.expGain = this.rawExpGain;
        this.maxsoulEnergy = this.rawMaxSoulEnergy;

        if (p != null && p.inventory != null) {
            items.Equipment[] equippedItems = {
                p.inventory.currentWeapon,
                p.inventory.currentArmor,
                p.inventory.currentHelmet,
                p.inventory.currentShield,
                p.inventory.currentGloves,
                p.inventory.currentBoots,
                p.inventory.currentRing,
                p.inventory.currentArtifact
            };

            for (items.Equipment eq : equippedItems) {
                if (eq != null) {
                    eq.calculateStats();

                    this.basedamage += eq.finalatkBonus;
                    this.defense += eq.finaldefBonus;
                    this.basemaxhp += eq.finalhpBonus;
                    this.maxenergyshield += eq.finalEnergyShieldBonus;
                    this.basestamina += eq.finalManaBonus;
                    this.hpRegen += eq.finalHpRegenBonus;
                    this.staminaRegen += eq.finalStaminaRegenBonus;

                    this.haste += eq.finalHasteBonus;
                    this.mobility += eq.finalMobilityBonus;
                    this.critRate += eq.finalCritRateBonus;
                    this.critSeverity += eq.finalCritSeverityBonus;
                    this.armorPenPercent += eq.finalArmorPenBonus;
                    this.skillRecovery += eq.finalSkillRecoveryBonus;
                    this.controlPower += eq.finalControlPowerBonus;
                    this.blockRate += eq.finalBlockRateBonus;
                    this.blockSeverity += eq.finalBlockSeverityBonus;
                    this.controlResist += eq.finalControlResistBonus;
                    this.expGain += eq.finalExpGainBonus;
                    this.maxsoulEnergy += eq.finalSoulEnergyBonus;
                }
            }
            if (p != null && p.psmng != null) {
                p.psmng.applyAllPassives();
            }
        }

        this.hpRegen = Math.max(0.0, this.hpRegen) + (this.basemaxhp * 0.01);

        double bonusCrit = Math.max(0.0, this.critRate - 0.05);
        this.critRate = 0.05 + 0.80 * (bonusCrit / (bonusCrit + 0.55));

        double bonusBlockRate = Math.max(0.0, this.blockRate - 0.05);
        this.blockRate = 0.05 + 0.60 * (bonusBlockRate / (bonusBlockRate + 0.45));

        double bonusBlockSev = Math.max(0.0, this.blockSeverity - 0.40);
        this.blockSeverity = 0.40 + 0.25 * (bonusBlockSev / (bonusBlockSev + 0.35));

        double rawPen = Math.max(0.0, this.armorPenPercent);
        this.armorPenPercent = 0.75 * (rawPen / (rawPen + 0.45));

        double rawCd = Math.max(0.0, this.skillRecovery);
        this.skillRecovery = 0.60 * (rawCd / (rawCd + 0.45));

        this.haste = Math.min(MAX_HASTE, this.haste);
        this.controlResist = Math.min(0.75, this.controlResist);
        this.mobility = Math.min(2.00, this.mobility);

        if (p != null && p.statusmng != null) {
            p.statusmng.reapplyActiveStatModifiers();
        }

        if (this.hp > this.basemaxhp)
        this.hp = this.basemaxhp;
        if (this.energyshield > this.maxenergyshield)
        this.energyshield = this.maxenergyshield;
        if (this.stamina > this.basestamina)
        this.stamina = this.basestamina;
        if (this.soulEnergy > this.maxsoulEnergy)
        this.soulEnergy = this.maxsoulEnergy;
    }

    public void updateEquipmentStats(Playertest p) {
        updatePlayerStats(p);
    }

    public void updateStats(Playertest p) {
        updatePlayerStats(p);
    }

    public void initMonsterStats(int level, int lv1Hp, int lv1Damage, int lv1Defense, double defMod) {
        this.level = Math.max(1, level);
        this.unitBaseMaxHp = lv1Hp;
        this.unitBaseDamage = lv1Damage;
        this.unitBaseDefense = lv1Defense;
        this.unitBaseEnergyShield = 0;
        this.rawDefMod = defMod;

        recalculateMonsterStats();

        this.hp = this.basemaxhp;
        this.energyshield = this.maxenergyshield;
    }

    public void recalculateMonsterStats() {
        int lv = Math.max(1, this.level) - 1;

        double hpMult = 1.0 + (0.28 * lv) + (0.10 * Math.pow(lv, 1.35));
        this.rawBaseMaxHp = (int) Math.round(this.unitBaseMaxHp * hpMult);

        double dmgMult = 1.0 + (0.18 * lv) + (0.06 * Math.pow(lv, 1.25));
        this.rawBaseDamage = (int) Math.round(this.unitBaseDamage * dmgMult);

        this.rawBaseDefense = (int) Math.round(this.unitBaseDefense + (4.5 * lv) + (0.9 * Math.pow(lv, 1.18)));

        this.rawMaxEnergyShield = (this.unitBaseEnergyShield > 0)
        ? (int) Math.round(this.unitBaseEnergyShield * hpMult)
        : 0;

        double subGrowth = Math.sqrt(lv);
        this.rawHaste = Math.min(1.40, 1.00 + 0.025 * subGrowth);
        this.rawCritRate = Math.min(0.25, 0.05 + 0.015 * subGrowth);
        this.rawCritSeverity = Math.min(2.00, 1.50 + 0.030 * subGrowth);
        this.rawBlockRate = Math.min(0.25, 0.03 + 0.015 * subGrowth);
        this.rawControlResist = Math.min(0.50, 0.03 * subGrowth);
        this.rawArmorPen = (int) Math.round(lv * 0.8);

        this.basemaxhp = this.rawBaseMaxHp;
        this.maxenergyshield = this.rawMaxEnergyShield;
        this.basedamage = this.rawBaseDamage;
        this.defense = this.rawBaseDefense;
        this.defmod = this.rawDefMod;

        this.haste = this.rawHaste;
        this.armorPen = this.rawArmorPen;
        this.armorPenPercent = 0.0;
        this.critRate = this.rawCritRate;
        this.critSeverity = this.rawCritSeverity;
        this.blockRate = this.rawBlockRate;
        this.blockSeverity = this.rawBlockSeverity;
        this.controlResist = this.rawControlResist;
        this.mobility = this.rawMobility;
    }

    public int calculateNextLevelExp(int currentLevel) {
        return (int) Math.round(100 * Math.pow(currentLevel, 1.6));
    }

    public boolean gainExp(int rawAmount, Playertest p) {
        int finalExp = (int) Math.round(rawAmount * this.expGain);
        this.exp += finalExp;

        boolean leveledUp = false;

        while (this.exp >= this.expToNextLevel) {
            this.exp -= this.expToNextLevel;
            this.level++;
            this.expToNextLevel = calculateNextLevelExp(this.level);

            this.activeSkillPoints += 1;
            this.passiveSkillPoints += 2;
            leveledUp = true;
        }

        if (leveledUp && p != null) {
            updatePlayerStats(p);
            this.hp = this.basemaxhp;
            this.energyshield = this.maxenergyshield;
            this.stamina = this.basestamina;
        }

        return leveledUp;
    }

    public void updateRegen() {
        if (hp > 0 && hp < basemaxhp && hpRegen > 0) {
            hpRegenTick++;
            if (hpRegenTick >= 60) {
                hp = Math.min(basemaxhp, hp + (int) Math.ceil(hpRegen));
                hpRegenTick = 0;
            }
        }
    }
}
