package entities;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import javax.imageio.ImageIO;

import items.Equipment;
import items.Item;
import main.gamepanel;
import main.*;
import states.*;

public class StatModifier {
    public StatType type;
    Playertest p;
    Equipment e;
    public float baseRollValue;

    public float damage;
    public float haste;
    public float armorPen;
    public float critRate;
    public float critSeverity;
    public float skillRecovery;
    public float controlPower;

    public float hp;
    public float maxHp;
    public float energyShield;
    public float maxEnergyShield;
    public float hpRegen;
    public float defense;
    public float blockRate;
    public float blockSeverity;
    public float controlResist;

    public float mana;
    public float maxMana;
    public float staminaRegen;
    public float mobility;
    public float expGain;
    public float soulEnergy;
    public float maxSoulEnergy;

    public enum StatType {
        DAMAGE,
        HASTE,
        ARMOR_PENETRATION,
        CRITICAL_RATE,
        CRITICAL_SEVERITY,
        SKILL_RECOVERY,
        CONTROL_POWER,

        HEALTH,
        ENERGY_SHIELD,
        HEALTH_REGEN,
        DEFENSE,
        BLOCK_RATE,
        BLOCK_SEVERITY,
        CONTROL_RESISTANCE,

        MANA,
        STAMINA_REGEN,
        MOBILITY,
        EXP_GAIN,
        SOUL_ENERGY
    }
    public StatModifier(Playertest p , StatType t , Equipment e){
        this.type  = t;
        this.p = p;
        this.e = e;
    }
    public void RandomSubstats() {
        if (this.type == null) return;

        switch (this.type) {
            case DAMAGE:            this.baseRollValue = randRange(2f, 6f); break;
            case HASTE:             this.baseRollValue = randRange(0.02f, 0.06f); break;
            case ARMOR_PENETRATION: this.baseRollValue = randRange(0.03f, 0.08f); break;
            case CRITICAL_RATE:     this.baseRollValue = randRange(0.02f, 0.05f); break;
            case CRITICAL_SEVERITY: this.baseRollValue = randRange(0.08f, 0.20f); break;
            case SKILL_RECOVERY:    this.baseRollValue = randRange(0.03f, 0.08f); break;
            case CONTROL_POWER:     this.baseRollValue = randRange(0.04f, 0.10f); break;

            case HEALTH:             this.baseRollValue = randRange(15f, 40f); break;
            case ENERGY_SHIELD:      this.baseRollValue = randRange(10f, 30f); break;
            case HEALTH_REGEN:       this.baseRollValue = randRange(1.0f, 3.5f); break;
            case DEFENSE:            this.baseRollValue = randRange(2f, 5f); break;
            case BLOCK_RATE:         this.baseRollValue = randRange(0.02f, 0.06f); break;
            case BLOCK_SEVERITY:     this.baseRollValue = randRange(0.05f, 0.12f); break;
            case CONTROL_RESISTANCE: this.baseRollValue = randRange(0.04f, 0.10f); break;

            case MANA:        this.baseRollValue = randRange(10f, 25f); break;
            case STAMINA_REGEN: this.baseRollValue = randRange(1.0f, 3.5f); break;
            case MOBILITY:    this.baseRollValue = randRange(0.02f, 0.06f); break;
            case EXP_GAIN:    this.baseRollValue = randRange(0.03f, 0.10f); break;
            case SOUL_ENERGY: this.baseRollValue = randRange(5f, 15f); break;
        }

        recalculate();
    }

    public void recalculate() {
        if (this.type == null) return;

        int safeLevel = (this.e != null) ? Math.max(1, this.e.level) : 1;
        int upgradeLvl = (this.e != null) ? Math.max(0, this.e.upgradelevel) : 0;
        float rarityMult = (this.e != null && this.e.rarestatus != null)
        ? (float) this.e.rarestatus.rarityMultiplier() : 1.0f;

        float flatScale = (1.0f + (safeLevel - 1) * 0.12f) * rarityMult * (1.0f + upgradeLvl * 0.08f);
        float percentScale = (1.0f + 0.06f * (float) Math.sqrt(safeLevel - 1))
        * (1.0f + (rarityMult - 1.0f) * 0.25f)
        * (1.0f + upgradeLvl * 0.03f);

        switch (this.type) {
            case DAMAGE:
            this.damage = Math.round(this.baseRollValue * flatScale);
            break;
            case HASTE:
            this.haste = round3(this.baseRollValue * percentScale);
            break;
            case ARMOR_PENETRATION:
            this.armorPen = round3(this.baseRollValue * percentScale);
            break;
            case CRITICAL_RATE:
            this.critRate = round3(this.baseRollValue * percentScale);
            break;
            case CRITICAL_SEVERITY:
            this.critSeverity = round3(this.baseRollValue * percentScale);
            break;
            case SKILL_RECOVERY:
            this.skillRecovery = round3(this.baseRollValue * percentScale);
            break;
            case CONTROL_POWER:
            this.controlPower = round3(this.baseRollValue * percentScale);
            break;

            case HEALTH:
            this.maxHp = Math.round(this.baseRollValue * flatScale);
            break;
            case ENERGY_SHIELD:
            this.maxEnergyShield = Math.round(this.baseRollValue * flatScale);
            break;
            case HEALTH_REGEN:
            this.hpRegen = round3(this.baseRollValue * flatScale);
            break;
            case DEFENSE:
            this.defense = Math.round(this.baseRollValue * flatScale);
            break;
            case BLOCK_RATE:
            this.blockRate = round3(this.baseRollValue * percentScale);
            break;
            case BLOCK_SEVERITY:
            this.blockSeverity = round3(this.baseRollValue * percentScale);
            break;
            case CONTROL_RESISTANCE:
            this.controlResist = round3(this.baseRollValue * percentScale);
            break;

            case MANA:
            this.maxMana = Math.round(this.baseRollValue * flatScale);
            break;
            case STAMINA_REGEN:
            this.staminaRegen = round3(this.baseRollValue * flatScale);
            break;
            case MOBILITY:
            this.mobility = round3(this.baseRollValue * percentScale);
            break;
            case EXP_GAIN:
            this.expGain = round3(this.baseRollValue * percentScale);
            break;
            case SOUL_ENERGY:
            this.maxSoulEnergy = Math.round(this.baseRollValue * flatScale);
            break;
        }
    }

    private float randRange(float min, float max) {
        return min + (float) Math.random() * (max - min);
    }

    private float round3(float val) {
        return Math.round(val * 1000.0f) / 1000.0f;
    }
}
