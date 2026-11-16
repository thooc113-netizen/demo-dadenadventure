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
    // --- NHÓM CHỈ SỐ TẤN CÔNG[cite: 1] ---
    public float damage; // Sát thương cơ bản[cite: 1]
    public float haste; // Tốc đánh[cite: 1]
    public float armorPen; // Xuyên giáp[cite: 1]
    public float critRate; // Tỷ lệ Bạo kích[cite: 1]
    public float critSeverity; // Sát thương Bạo kích[cite: 1]
    public float skillRecovery; // Giảm thời gian hồi chiêu[cite: 1]
    public float controlPower; // Thời gian gây khống chế[cite: 1]

    // --- NHÓM CHỈ SỐ PHÒNG THỦ[cite: 1] ---
    public float hp; // Máu hiện tại[cite: 1]
    public float maxHp; // Máu tối đa[cite: 1]
    public float energyShield; // Lá chắn năng lượng hiện tại[cite: 1]
    public float maxEnergyShield; // Lá chắn năng lượng tối đa[cite: 1]
    public float hpRegen; // Tốc độ hồi máu[cite: 1]
    public float defense; // Giáp phòng thủ[cite: 1]
    public float blockRate; // Tỷ lệ đỡ đòn[cite: 1]
    public float blockSeverity; // Mức độ giảm sát thương khi đỡ đòn[cite: 1]
    public float controlResist; // Kháng hiệu ứng khống chế[cite: 1]

    // --- NHÓM CHỈ SỐ ĐẶC BIỆT & ĐỘC QUYỀN[cite: 1] ---
    public float mana; // Năng lượng / Thể lực (Stamina) hiện tại[cite: 1]
    public float maxMana; // Năng lượng / Thể lực tối đa[cite: 1]
    public float staminaRegen; // Tốc độ hồi Thể lực
    public float mobility; // Tốc độ di chuyển[cite: 1]
    public float expGain; // Tỷ lệ nhận thêm điểm EXP[cite: 1]
    public float soulEnergy; // Ánh sáng sinh tồn hiện tại[cite: 1]
    public float maxSoulEnergy; // Ánh sáng sinh tồn tối đa[cite: 1]

    public enum StatType {
    DAMAGE,               // Sát thương cơ bản[cite: 1]
    HASTE,                // Tốc đánh[cite: 1]
    ARMOR_PENETRATION,    // Xuyên giáp[cite: 1]
    CRITICAL_RATE,        // Tỷ lệ Bạo kích (Chí mạng)[cite: 1]
    CRITICAL_SEVERITY,    // Sát thương Bạo kích[cite: 1]
    SKILL_RECOVERY,       // Giảm thời gian hồi chiêu[cite: 1]
    CONTROL_POWER,        // Kéo dài thời gian gây khống chế lên địch[cite: 1]

    // --- NHÓM CHỈ SỐ PHÒNG THỦ[cite: 1] ---
    HEALTH,               // Máu tối đa[cite: 1]
    ENERGY_SHIELD,        // Lá chắn năng lượng (hấp thụ sát thương trước HP)[cite: 1]
    HEALTH_REGEN,         // Tốc độ hồi máu[cite: 1]
    DEFENSE,              // Giáp phòng thủ[cite: 1]
    BLOCK_RATE,           // Tỷ lệ đỡ đòn[cite: 1]
    BLOCK_SEVERITY,       // Mức độ giảm sát thương khi đỡ đòn[cite: 1]
    CONTROL_RESISTANCE,   // Kháng hiệu ứng khống chế[cite: 1]

    // --- NHÓM CHỈ SỐ ĐẶC BIỆT[cite: 1] ---
    MANA,                 // Năng lượng / Thể lực (Stamina)[cite: 1]
    STAMINA_REGEN,        // Tốc độ hồi Thể lực
    MOBILITY,             // Tốc độ di chuyển[cite: 1]
    EXP_GAIN,             // Tỷ lệ nhận thêm điểm Kinh nghiệm[cite: 1]
    SOUL_ENERGY           // Ánh sáng sinh tồn (Chỉ số độc quyền)[cite: 1]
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
