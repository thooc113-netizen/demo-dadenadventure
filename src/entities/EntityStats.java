package entities;

public class EntityStats {
    // status stats 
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
    public int staminarecoverspeed; // higher means slower
    public int hpRegenTick = 0; 
    // raw stats 
    public int rawBaseMaxHp = 100;
    public int rawMaxEnergyShield = 100;
    public int rawBaseStamina = 100;
    public int rawBaseDamage = 25;
    public int rawBaseDefense = 10;
    public double rawDefMod = 1.0;

    public double rawHaste = 0.0;
    public int rawArmorPen = 0;
    public double rawCritRate = 0.05;
    public double rawCritSeverity = 1.50;
    public double rawSkillRecovery = 0.0;
    public double rawControlPower = 0.0;

    public double rawHpRegen = 0.0;
    public double rawBlockRate = 0.05;
    public double rawBlockSeverity = 0.40;
    public double rawControlResist = 0.0;

    public double rawMobility = 1.0;
    public double rawExpGain = 1.0;
    

    // stats after item buff
    public int basemaxhp = 100;
    public int maxenergyshield = 100;
    public int basestamina = 100;
    public int basedamage = 25;
    public int defense = 10;             
    public double defmod = 1.0;          

    //  (Offensive Stats)
    public double haste = 0.0;           
    public int armorPen = 0;             // Xuyên giáp phẳng
    public double critRate = 0.05;       // Tỷ lệ bạo kích mặc định 5% (0.0 -> 1.0)
    public double critSeverity = 1.50;   // Sát thương bạo kích mặc định 150%
    public double skillRecovery = 0.0;   // Giảm thời gian hồi chiêu (0.20 = -20% CD)
    public double controlPower = 0.0;    // Tăng thời gian gây hiệu ứng khống chế

    // (Defensive Stats)
    public double hpRegen = 0.0;         // Máu hồi mỗi giây
    public double blockRate = 0.05;      // Tỷ lệ đỡ đòn mặc định 5% (0.0 -> 1.0)
    public double blockSeverity = 0.40;  // Giảm 40% sát thương khi đỡ đòn thành công
    public double controlResist = 0.0;   // Kháng thời gian bị khống chế

    //(Utility Stats)
    public double mobility = 1.0;        // Hệ số tốc độ di chuyển (1.0 = 100%)
    public double expGain = 1.0;         // Hệ số nhận kinh nghiệm (1.0 = 100%)


    public int calculateNextLevelExp(int currentLevel) {
        return (int) Math.round(100 * Math.pow(currentLevel, 1.6));
    }

    public boolean gainExp(int rawAmount , Playertest p) {
        int finalExp = (int) Math.round(rawAmount * this.expGain);
        this.exp += finalExp;

        boolean leveledUp = false;

        while (this.exp >= this.expToNextLevel) {
            this.exp -= this.expToNextLevel;
            this.level++;
            this.expToNextLevel = calculateNextLevelExp(this.level);

            this.activeSkillPoints += 1;
            this.passiveSkillPoints += 2;

            this.rawBaseMaxHp += 20;
            this.rawMaxEnergyShield += 10;
            this.rawBaseStamina += 5;
            this.rawBaseDamage += 3;
            this.rawBaseDefense += 2;

            leveledUp = true;
            System.out.println("LEVEL UP! Đạt cấp độ: " + this.level);
        }

        // Nếu có lên cấp, tính toán lại tổng chỉ số và hồi đầy máu/khiên/thể lực hiện tại
        if (leveledUp && p != null) {
            updateEquipmentStats(p);
            this.hp = this.basemaxhp;
            this.energyshield = this.maxenergyshield;
            this.stamina = this.basestamina;
        }

        return leveledUp;
    }

    public void updateEquipmentStats(Playertest p) {
        this.basemaxhp       = this.rawBaseMaxHp;
        this.maxenergyshield = this.rawMaxEnergyShield;
        this.basestamina     = this.rawBaseStamina;
        this.basedamage      = this.rawBaseDamage;
        this.defense         = this.rawBaseDefense;
        this.defmod          = this.rawDefMod;

        this.haste           = this.rawHaste;
        this.armorPen        = this.rawArmorPen;
        this.critRate        = this.rawCritRate;
        this.critSeverity    = this.rawCritSeverity;
        this.skillRecovery   = this.rawSkillRecovery;
        this.controlPower    = this.rawControlPower;

        this.hpRegen         = this.rawHpRegen;
        this.blockRate       = this.rawBlockRate;
        this.blockSeverity   = this.rawBlockSeverity;
        this.controlResist   = this.rawControlResist;

        this.mobility        = this.rawMobility;
        this.expGain         = this.rawExpGain;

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
                    this.basedamage += eq.finalatkBonus;
                    this.defense   += eq.finaldefBonus;
                    this.basemaxhp += eq.finalhpBonus;
                }
            }
        }

        this.haste = Math.min(2.5, this.haste);
        this.critRate = Math.min(1.0, this.critRate);
        this.blockRate = Math.min(0.75, this.blockRate);
        this.mobility = Math.min(2.0, this.mobility);

        if (this.hp > this.basemaxhp) this.hp = this.basemaxhp;
        if (this.energyshield > this.maxenergyshield) this.energyshield = this.maxenergyshield;
        if (this.stamina > this.basestamina) this.stamina = this.basestamina;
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