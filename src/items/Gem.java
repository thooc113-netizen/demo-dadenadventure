package items;

import entities.StatModifier.StatType;
import items.Rarity.rarity;

public class Gem extends Material {

    public StatType statType;
    public double bonusValue;

    public Gem(int id, String name, StatType statType, rarity r) {
        super(id, name, r, "");
        this.statType = statType;
        this.bonusValue = calculateBalancedBonus(statType, r);
        this.description = buildDescription();
    }

    public Gem(Gem other) {
        super(other);
        this.statType = other.statType;
        this.bonusValue = other.bonusValue;
        this.description = other.description;
    }

    public static double calculateBalancedBonus(StatType type, rarity r) {
        if (type == null || r == null) return 0.0;
        int idx = r.ordinal();

        return switch (type) {
            case DAMAGE            -> new double[]{ 2, 4, 7, 11, 16, 24 }[idx];
            case DEFENSE           -> new double[]{ 2, 4, 6, 10, 15, 22 }[idx];
            case HEALTH            -> new double[]{ 12, 22, 38, 60, 95, 140 }[idx];
            case ENERGY_SHIELD     -> new double[]{ 10, 18, 30, 48, 75, 110 }[idx];
            case MANA              -> new double[]{ 6, 10, 16, 24, 35, 50 }[idx];
            case SOUL_ENERGY       -> new double[]{ 4, 8, 12, 18, 26, 38 }[idx];
            case HEALTH_REGEN      -> new double[]{ 0.5, 1.0, 1.8, 2.8, 4.2, 6.0 }[idx];
            case STAMINA_REGEN     -> new double[]{ 0.5, 1.0, 1.8, 2.8, 4.2, 6.0 }[idx];

            case CRITICAL_RATE     -> new double[]{ 0.008, 0.014, 0.022, 0.032, 0.045, 0.060 }[idx];
            case CRITICAL_SEVERITY -> new double[]{ 0.025, 0.045, 0.070, 0.100, 0.140, 0.190 }[idx];
            case HASTE             -> new double[]{ 0.010, 0.018, 0.028, 0.040, 0.055, 0.075 }[idx];
            case ARMOR_PENETRATION -> new double[]{ 0.010, 0.018, 0.028, 0.040, 0.055, 0.075 }[idx];
            case SKILL_RECOVERY    -> new double[]{ 0.010, 0.018, 0.028, 0.040, 0.055, 0.075 }[idx];
            case BLOCK_RATE        -> new double[]{ 0.010, 0.018, 0.028, 0.040, 0.055, 0.075 }[idx];
            case BLOCK_SEVERITY    -> new double[]{ 0.015, 0.025, 0.040, 0.060, 0.085, 0.115 }[idx];
            case MOBILITY          -> new double[]{ 0.010, 0.018, 0.026, 0.036, 0.048, 0.065 }[idx];
            case CONTROL_POWER     -> new double[]{ 0.015, 0.025, 0.040, 0.055, 0.075, 0.100 }[idx];
            case CONTROL_RESISTANCE-> new double[]{ 0.015, 0.025, 0.040, 0.055, 0.075, 0.100 }[idx];
            case EXP_GAIN          -> new double[]{ 0.020, 0.035, 0.055, 0.080, 0.110, 0.150 }[idx];
        };
    }

    public boolean isPercentStat() {
        if (statType == null) return false;
        return switch (statType) {
            case DAMAGE, DEFENSE, HEALTH, ENERGY_SHIELD, MANA, SOUL_ENERGY, HEALTH_REGEN, STAMINA_REGEN -> false;
            default -> true;
        };
    }

    public String getFormattedBonus() {
        if (statType == null) return "";
        if (statType == StatType.HEALTH_REGEN) {
            return String.format("+%.1f HP Regen/s", bonusValue);
        }
        if (statType == StatType.STAMINA_REGEN) {
            return String.format("+%.1f Stamina Regen/s", bonusValue);
        }
        if (isPercentStat()) {
            return String.format("+%.1f%% %s", bonusValue * 100.0, formatStatName(statType));
        }
        return String.format("+%d %s", Math.round(bonusValue), formatStatName(statType));
    }

    private String buildDescription() {
        String rName = (rarestatus != null && rarestatus.rare != null) ? rarestatus.rare.name() : "COMMON";
        return "[" + rName + " Gem] " + getFormattedBonus();
    }

    private static String formatStatName(StatType t) {
        return switch (t) {
            case DAMAGE -> "ATK";
            case DEFENSE -> "DEF";
            case HEALTH -> "Max HP";
            case ENERGY_SHIELD -> "Energy Shield";
            case MANA -> "Max Stamina";
            case SOUL_ENERGY -> "Soul Energy";
            case HEALTH_REGEN -> "HP Regen";
            case STAMINA_REGEN -> "Stamina Regen";
            case CRITICAL_RATE -> "Crit Rate";
            case CRITICAL_SEVERITY -> "Crit DMG";
            case HASTE -> "Haste";
            case ARMOR_PENETRATION -> "Armor Pen";
            case SKILL_RECOVERY -> "Cooldown";
            case BLOCK_RATE -> "Block Rate";
            case BLOCK_SEVERITY -> "Block Power";
            case MOBILITY -> "Mobility";
            case CONTROL_POWER -> "CC Power";
            case CONTROL_RESISTANCE -> "CC Resist";
            case EXP_GAIN -> "EXP Gain";
        };
    }
}