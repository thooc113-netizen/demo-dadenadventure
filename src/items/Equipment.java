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

    public static final int MAX_GEM_SLOTS = 5;
    public static final int MAT_MAGIC_DUST = 55;
    public static final int MAT_SOUL_CORE  = 57;

    public static class GemSlot {
        public boolean unlocked = false;
        public Gem gem = null;

        public GemSlot() {}

        public GemSlot(GemSlot other) {
            if (other != null) {
                this.unlocked = other.unlocked;
                this.gem = (other.gem != null) ? new Gem(other.gem) : null;
            }
        }
    }

    public EquipType equipType;

    public int level = 1;
    public int upgradelevel = 0;
    public int infuseCount = 0;

    public int baseatkBonus;
    public int basedefBonus;
    public int basehpBonus;

    public double baseHasteBonus;
    public double baseMobilityBonus;
    public double baseCritRateBonus;
    public double baseBlockRateBonus;

    public int directExtraEnergyShield;
    public int directExtraMana;
    public int directExtraSoulEnergy;
    public double directExtraCritSeverity;
    public double directExtraArmorPen;
    public double directExtraSkillRecovery;
    public double directExtraControlPower;
    public double directExtraHpRegen;
    public double directExtraStaminaRegen;
    public double directExtraBlockSeverity;
    public double directExtraControlResist;
    public double directExtraExpGain;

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
    public double finalStaminaRegenBonus;
    public double finalBlockRateBonus;
    public double finalBlockSeverityBonus;
    public double finalControlResistBonus;
    public double finalExpGainBonus;

    public int gearScore;

    public int Durability;
    public int MaxDurability;

    public List<StatModifier> substats = new ArrayList<>();
    public GemSlot[] gemSlots = new GemSlot[MAX_GEM_SLOTS];

    public Equipment(int id, String name, EquipType equipType, rarity r) {
        super(id, name, r);
        this.equipType = equipType;
        this.type = ItemType.EQUIP;

        for (int i = 0; i < MAX_GEM_SLOTS; i++) {
            this.gemSlots[i] = new GemSlot();
        }

        if (this.rarestatus.rare == rarity.COMMON) this.MaxDurability = 50;
        else if (this.rarestatus.rare == rarity.UNCOMMON) this.MaxDurability = 100;
        else if (this.rarestatus.rare == rarity.RARE) this.MaxDurability = 200;
        else if (this.rarestatus.rare == rarity.EPIC) this.MaxDurability = 500;
        else if (this.rarestatus.rare == rarity.LEGENDARY) this.MaxDurability = 1000;
        else if (this.rarestatus.rare == rarity.MYTHIC) this.MaxDurability = 2500;
        this.Durability = MaxDurability / 2;
    }

    public Equipment(Equipment item) { this(item, true); }

    private Equipment(Equipment item, boolean reroll) {
        super(item);
        this.level = item.level;
        this.upgradelevel = item.upgradelevel;
        this.infuseCount = item.infuseCount;
        this.equipType = item.equipType;

        this.baseatkBonus = item.baseatkBonus;
        this.basedefBonus = item.basedefBonus;
        this.basehpBonus = item.basehpBonus;

        this.baseHasteBonus = item.baseHasteBonus;
        this.baseMobilityBonus = item.baseMobilityBonus;
        this.baseCritRateBonus = item.baseCritRateBonus;
        this.baseBlockRateBonus = item.baseBlockRateBonus;

        this.directExtraEnergyShield = item.directExtraEnergyShield;
        this.directExtraMana = item.directExtraMana;
        this.directExtraSoulEnergy = item.directExtraSoulEnergy;
        this.directExtraCritSeverity = item.directExtraCritSeverity;
        this.directExtraArmorPen = item.directExtraArmorPen;
        this.directExtraSkillRecovery = item.directExtraSkillRecovery;
        this.directExtraControlPower = item.directExtraControlPower;
        this.directExtraHpRegen = item.directExtraHpRegen;
        this.directExtraBlockSeverity = item.directExtraBlockSeverity;
        this.directExtraControlResist = item.directExtraControlResist;
        this.directExtraExpGain = item.directExtraExpGain;

        this.MaxDurability = item.MaxDurability;
        this.Durability = item.Durability;

        for (int i = 0; i < MAX_GEM_SLOTS; i++) {
            this.gemSlots[i] = (item.gemSlots != null && item.gemSlots[i] != null)
                    ? new GemSlot(item.gemSlots[i])
                    : new GemSlot();
        }

        if (reroll) rollSubstats();
    }

    /** Exact checkpoint copy; unlike template creation, never rerolls modifiers. */
    public Equipment copyExact() {
        Equipment copy = new Equipment(this, false);
        copy.directExtraStaminaRegen = directExtraStaminaRegen;
        copy.rarestatus = new Rarity(rarestatus.rare);
        copy.substats.clear();
        for (StatModifier modifier : substats) {
            StatModifier next = new StatModifier(null, modifier.type, copy);
            next.baseRollValue = modifier.baseRollValue;
            next.recalculate();
            copy.substats.add(next);
        }
        copy.calculateStats();
        return copy;
    }

    private int getRarityOrd(Rarity r) {
        return (r != null && r.rare != null) ? r.rare.ordinal() : 0;
    }

    private double getRarityUnlockMultiplier() {
        if (this.rarestatus == null || this.rarestatus.rare == null) return 1.0;
        return switch (this.rarestatus.rare) {
            case COMMON    -> 1.0;
            case UNCOMMON  -> 1.3;
            case RARE      -> 1.7;
            case EPIC      -> 2.2;
            case LEGENDARY -> 3.0;
            case MYTHIC    -> 4.0;
        };
    }

    public int getUnlockSlotCoinCost(int slotIndex) {
        if (slotIndex < 0 || slotIndex >= MAX_GEM_SLOTS) return 0;
        int[] baseSlotCoins = { 120, 300, 700, 1500, 3000 };
        return (int) Math.round(baseSlotCoins[slotIndex] * getRarityUnlockMultiplier());
    }

    public int getUnlockSlotMaterialId(int slotIndex) {
        return switch (slotIndex) {
            case 1 -> 53;
            case 2 -> 54;
            case 3 -> 55;
            case 4 -> 57;
            default -> -1;
        };
    }

    public int getUnlockSlotMaterialCount(int slotIndex) {
        if (slotIndex <= 0 || slotIndex >= MAX_GEM_SLOTS) return 0;
        int rarityOrd = getRarityOrd(this.rarestatus);
        return switch (slotIndex) {
            case 1 -> 3 + (rarityOrd * 2);
            case 2 -> 2 + rarityOrd;
            case 3 -> 2 + rarityOrd;
            case 4 -> 1 + (rarityOrd / 2);
            default -> 0;
        };
    }

    public boolean canUnlockGemSlot(int slotIndex, Inventory inv) {
        if (inv == null || slotIndex < 0 || slotIndex >= MAX_GEM_SLOTS) return false;
        if (gemSlots[slotIndex].unlocked) return false;
        if (slotIndex > 0 && !gemSlots[slotIndex - 1].unlocked) return false;

        if (inv.coin < getUnlockSlotCoinCost(slotIndex)) return false;

        int matId = getUnlockSlotMaterialId(slotIndex);
        int matCount = getUnlockSlotMaterialCount(slotIndex);
        if (matId != -1 && inv.getMaterialCount(matId) < matCount) return false;

        return true;
    }

    public boolean unlockGemSlot(int slotIndex, Inventory inv) {
        if (!canUnlockGemSlot(slotIndex, inv)) return false;

        inv.coin -= getUnlockSlotCoinCost(slotIndex);
        int matId = getUnlockSlotMaterialId(slotIndex);
        int matCount = getUnlockSlotMaterialCount(slotIndex);
        if (matId != -1 && matCount > 0) {
            inv.consumeMaterial(matId, matCount);
        }

        gemSlots[slotIndex].unlocked = true;
        return true;
    }

    public int getSocketDustCost(Gem gem) {
        if (gem == null) return 0;
        return 1 + getRarityOrd(gem.rarestatus);
    }

    public int getSocketCoinCost(Gem gem) {
        if (gem == null) return 0;
        return (getRarityOrd(gem.rarestatus) + 1) * 35;
    }

    public int getUnsocketDustCost(Gem gem) {
        if (gem == null) return 0;
        return 2 + getRarityOrd(gem.rarestatus) * 2;
    }

    public int getUnsocketCoinCost(Gem gem) {
        if (gem == null) return 0;
        return (getRarityOrd(gem.rarestatus) + 1) * 75;
    }

    public boolean canSocketGem(int slotIndex, Gem gem, Inventory inv) {
        if (gem == null || inv == null || slotIndex < 0 || slotIndex >= MAX_GEM_SLOTS) return false;
        if (!gemSlots[slotIndex].unlocked || gemSlots[slotIndex].gem != null) return false;
        return inv.coin >= getSocketCoinCost(gem)
                && inv.getMaterialCount(MAT_MAGIC_DUST) >= getSocketDustCost(gem);
    }

    public boolean socketGem(int slotIndex, Gem gemFromBag, Inventory inv) {
        if (!canSocketGem(slotIndex, gemFromBag, inv)) return false;

        inv.coin -= getSocketCoinCost(gemFromBag);
        inv.consumeMaterial(MAT_MAGIC_DUST, getSocketDustCost(gemFromBag));

        Gem singleGem = new Gem(gemFromBag);
        singleGem.count = 1;

        gemFromBag.count--;
        if (gemFromBag.count <= 0) {
            inv.removeItem(gemFromBag);
        }

        gemSlots[slotIndex].gem = singleGem;
        calculateStats();
        return true;
    }

    public boolean canUnsocketGem(int slotIndex, Inventory inv) {
        if (inv == null || slotIndex < 0 || slotIndex >= MAX_GEM_SLOTS) return false;
        Gem existing = gemSlots[slotIndex].gem;
        if (existing == null) return false;
        return inv.coin >= getUnsocketCoinCost(existing)
                && inv.getMaterialCount(MAT_MAGIC_DUST) >= getUnsocketDustCost(existing);
    }

    public boolean unsocketGem(int slotIndex, Inventory inv) {
        if (!canUnsocketGem(slotIndex, inv)) return false;
        Gem existing = gemSlots[slotIndex].gem;

        Gem returned = new Gem(existing);
        returned.count = 1;
        if (!inv.addItem(returned)) return false;

        inv.coin -= getUnsocketCoinCost(existing);
        inv.consumeMaterial(MAT_MAGIC_DUST, getUnsocketDustCost(existing));

        gemSlots[slotIndex].gem = null;
        calculateStats();
        return true;
    }

    public boolean isGemRarityAllowedForInfuse(Gem gem) {
        if (gem == null) return false;
        return getRarityOrd(gem.rarestatus) <= getRarityOrd(this.rarestatus);
    }

    public int getInfuseCoinCost(Gem gem) {
        if (gem == null) return 0;
        int gemTier = getRarityOrd(gem.rarestatus) + 1;
        return (int) Math.round(150 * gemTier * Math.pow(1.55, infuseCount));
    }

    public int getInfuseDustCost(Gem gem) {
        if (gem == null) return 0;
        int baseDust = 1 + getRarityOrd(gem.rarestatus);
        return (int) Math.ceil(baseDust * Math.pow(1.45, infuseCount));
    }

    public int getInfuseCoreCost(Gem gem) {
        if (gem == null) return 0;
        int gemOrd = getRarityOrd(gem.rarestatus);
        if (infuseCount < 2 && gemOrd < 4) return 0;
        return Math.max(1, infuseCount - 1 + (gemOrd / 2));
    }

    public boolean canInfuseGem(Gem gem, Inventory inv) {
        if (gem == null || inv == null) return false;
        if (!isGemRarityAllowedForInfuse(gem)) return false;
        return inv.coin >= getInfuseCoinCost(gem)
                && inv.getMaterialCount(MAT_MAGIC_DUST) >= getInfuseDustCost(gem)
                && inv.getMaterialCount(MAT_SOUL_CORE) >= getInfuseCoreCost(gem);
    }

    public boolean infuseGem(Gem gemFromBag, Inventory inv) {
        if (!canInfuseGem(gemFromBag, inv)) return false;

        inv.coin -= getInfuseCoinCost(gemFromBag);
        inv.consumeMaterial(MAT_MAGIC_DUST, getInfuseDustCost(gemFromBag));
        int coreCost = getInfuseCoreCost(gemFromBag);
        if (coreCost > 0) {
            inv.consumeMaterial(MAT_SOUL_CORE, coreCost);
        }

        addDirectStatToBase(gemFromBag.statType, gemFromBag.bonusValue);
        this.infuseCount++;

        gemFromBag.count--;
        if (gemFromBag.count <= 0) {
            inv.removeItem(gemFromBag);
        }
        return true;
    }

    public void addDirectStatToBase(StatType statType, double amount) {
        if (statType == null || amount <= 0) return;

        switch (statType) {
            case DAMAGE             -> this.baseatkBonus += (int) Math.round(amount);
            case DEFENSE            -> this.basedefBonus += (int) Math.round(amount);
            case HEALTH             -> this.basehpBonus += (int) Math.round(amount);
            case HASTE              -> this.baseHasteBonus += amount;
            case MOBILITY           -> this.baseMobilityBonus += amount;
            case CRITICAL_RATE      -> this.baseCritRateBonus += amount;
            case BLOCK_RATE         -> this.baseBlockRateBonus += amount;
            case ENERGY_SHIELD      -> this.directExtraEnergyShield += (int) Math.round(amount);
            case MANA               -> this.directExtraMana += (int) Math.round(amount);
            case SOUL_ENERGY        -> this.directExtraSoulEnergy += (int) Math.round(amount);
            case CRITICAL_SEVERITY  -> this.directExtraCritSeverity += amount;
            case ARMOR_PENETRATION  -> this.directExtraArmorPen += amount;
            case SKILL_RECOVERY     -> this.directExtraSkillRecovery += amount;
            case CONTROL_POWER      -> this.directExtraControlPower += amount;
            case HEALTH_REGEN       -> this.directExtraHpRegen += amount;
            case STAMINA_REGEN      -> this.directExtraStaminaRegen += amount;
            case BLOCK_SEVERITY     -> this.directExtraBlockSeverity += amount;
            case CONTROL_RESISTANCE -> this.directExtraControlResist += amount;
            case EXP_GAIN           -> this.directExtraExpGain += amount;
        }
        calculateStats();
    }

    public void addGemToBaseStats(Gem gem) {
        if (gem != null) {
            addDirectStatToBase(gem.statType, gem.bonusValue);
        }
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

    private int scaleFlatBase(int baseVal, double coeff, double levelCurve, double rarityMult, float upgradeMult) {
        if (baseVal <= 0) return 0;
        double levelBonus = (baseVal * coeff) * levelCurve * rarityMult;
        return Math.round((baseVal + (int) Math.round(levelBonus)) * upgradeMult);
    }

    public void calculateStats() {
        int safeLevel = Math.max(1, this.level);
        double levelCurve = Math.pow(safeLevel - 1, 1.3);
        double rarityMult = (this.rarestatus != null) ? this.rarestatus.rarityMultiplier() : 1.0;
        float upgradeMultiplier = 1.0f + (this.upgradelevel * 0.08f);

        double percentLevelFactor = 1.0 + (0.06 * Math.sqrt(safeLevel - 1));
        double percentRarityFactor = 1.0 + ((rarityMult - 1.0) * 0.25);
        double percentUpgradeFactor = 1.0 + (this.upgradelevel * 0.03);
        double percentScale = percentLevelFactor * percentRarityFactor * percentUpgradeFactor;

        int gemAtk = 0, gemDef = 0, gemHp = 0;
        int gemShield = 0, gemMana = 0, gemSoul = 0;
        double gemHaste = 0, gemMobility = 0, gemCritRate = 0, gemBlockRate = 0;
        double gemCritSev = 0, gemArmorPen = 0, gemSkillRec = 0, gemCtrlPow = 0;
        double gemHpRegen = 0, gemStaminaRegen = 0, gemBlockSev = 0, gemCtrlRes = 0, gemExp = 0;

        if (this.gemSlots != null) {
            for (GemSlot slot : this.gemSlots) {
                if (slot != null && slot.unlocked && slot.gem != null && slot.gem.statType != null) {
                    double v = slot.gem.bonusValue;
                    switch (slot.gem.statType) {
                        case DAMAGE             -> gemAtk += (int) Math.round(v);
                        case DEFENSE            -> gemDef += (int) Math.round(v);
                        case HEALTH             -> gemHp += (int) Math.round(v);
                        case ENERGY_SHIELD      -> gemShield += (int) Math.round(v);
                        case MANA               -> gemMana += (int) Math.round(v);
                        case SOUL_ENERGY        -> gemSoul += (int) Math.round(v);
                        case HEALTH_REGEN       -> gemHpRegen += v;
                        case STAMINA_REGEN      -> gemStaminaRegen += v;
                        case HASTE              -> gemHaste += v;
                        case MOBILITY           -> gemMobility += v;
                        case CRITICAL_RATE      -> gemCritRate += v;
                        case CRITICAL_SEVERITY  -> gemCritSev += v;
                        case ARMOR_PENETRATION  -> gemArmorPen += v;
                        case SKILL_RECOVERY     -> gemSkillRec += v;
                        case CONTROL_POWER      -> gemCtrlPow += v;
                        case BLOCK_RATE         -> gemBlockRate += v;
                        case BLOCK_SEVERITY     -> gemBlockSev += v;
                        case CONTROL_RESISTANCE -> gemCtrlRes += v;
                        case EXP_GAIN           -> gemExp += v;
                    }
                }
            }
        }

        this.finalatkBonus = scaleFlatBase(this.baseatkBonus + gemAtk, 0.15, levelCurve, rarityMult, upgradeMultiplier);
        this.finaldefBonus = scaleFlatBase(this.basedefBonus + gemDef, 0.15, levelCurve, rarityMult, upgradeMultiplier);
        this.finalhpBonus  = scaleFlatBase(this.basehpBonus + gemHp,   0.20, levelCurve, rarityMult, upgradeMultiplier);

        this.finalEnergyShieldBonus = scaleFlatBase(this.directExtraEnergyShield + gemShield, 0.15, levelCurve, rarityMult, upgradeMultiplier);
        this.finalManaBonus         = scaleFlatBase(this.directExtraMana + gemMana,           0.12, levelCurve, rarityMult, upgradeMultiplier);
        this.finalSoulEnergyBonus   = scaleFlatBase(this.directExtraSoulEnergy + gemSoul,     0.12, levelCurve, rarityMult, upgradeMultiplier);

        this.finalHasteBonus         = (this.baseHasteBonus + gemHaste) * percentScale;
        this.finalMobilityBonus      = (this.baseMobilityBonus + gemMobility) * percentScale;
        this.finalCritRateBonus      = (this.baseCritRateBonus + gemCritRate) * percentScale;
        this.finalBlockRateBonus     = (this.baseBlockRateBonus + gemBlockRate) * percentScale;

        this.finalCritSeverityBonus  = (this.directExtraCritSeverity + gemCritSev) * percentScale;
        this.finalArmorPenBonus      = (this.directExtraArmorPen + gemArmorPen) * percentScale;
        this.finalSkillRecoveryBonus = (this.directExtraSkillRecovery + gemSkillRec) * percentScale;
        this.finalControlPowerBonus  = (this.directExtraControlPower + gemCtrlPow) * percentScale;
        this.finalHpRegenBonus       = (this.directExtraHpRegen + gemHpRegen) * (1.0 + (safeLevel - 1) * 0.12) * rarityMult * (1.0 + upgradelevel * 0.08);
        this.finalStaminaRegenBonus  = (this.directExtraStaminaRegen + gemStaminaRegen) * (1.0 + (safeLevel - 1) * 0.12) * rarityMult * (1.0 + upgradelevel * 0.08);
        this.finalBlockSeverityBonus = (this.directExtraBlockSeverity + gemBlockSev) * percentScale;
        this.finalControlResistBonus = (this.directExtraControlResist + gemCtrlRes) * percentScale;
        this.finalExpGainBonus       = (this.directExtraExpGain + gemExp) * percentScale;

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
                this.finalStaminaRegenBonus  += mod.staminaRegen;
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
        this.finalStaminaRegenBonus  = round3(this.finalStaminaRegenBonus);

        double flatWeight = (this.finalatkBonus * 2.5)
                + (this.finaldefBonus * 2.0)
                + (this.finalhpBonus * 0.5)
                + (this.finalEnergyShieldBonus * 0.8)
                + (this.finalManaBonus * 0.4)
                + (this.finalSoulEnergyBonus * 1.2)
                + (this.finalHpRegenBonus * 3.0)
                + (this.finalStaminaRegenBonus * 2.5);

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
            this.finalStaminaRegenBonus = 0.0;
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