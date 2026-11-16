package entities;

public class EntityStats implements Cloneable {
    /** All fields are primitive values; no runtime object references are copied. */
    public EntityStats copy() {
        try { return (EntityStats) super.clone(); }
        catch (CloneNotSupportedException ex) { throw new AssertionError(ex); }
    }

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

    // 2. SEED STATS (Chỉ số gốc ở Level 1 của bản thể - Không bị ghi đè khi lên
    // cấp)
    public int unitBaseMaxHp = 100;
    public int unitBaseEnergyShield = 100;
    public int unitBaseStamina = 100;
    public int unitBaseDamage = 25;
    public int unitBaseDefense = 10;

    // 3. RAW STATS (Chỉ số bản thân sau khi tính Level, CHƯA cộng trang bị)
    public int rawBaseMaxHp = 100;
    public int rawMaxEnergyShield = 100;
    public int rawBaseStamina = 100;
    public int rawBaseDamage = 25;
    public int rawBaseDefense = 10;
    public double rawDefMod = 1.0;

    public double rawHaste = 1.0;
    public int rawArmorPen = 0;
    public double rawCritRate = 0.05;
    public double rawCritSeverity = 1.50;
    public double rawSkillRecovery = 0.0;
    public double rawControlPower = 0.0;

    public double rawHpRegen = 0.0;
    public double rawStaminaRegen = 6.0;
    public double rawBlockRate = 0.05;
    public double rawBlockSeverity = 0.40;
    public double rawControlResist = 0.0;

    public double rawMobility = 1.0;
    public double rawExpGain = 1.0;

    // 4. FINAL COMBAT STATS (Chỉ số thực chiến cuối cùng dùng trong DamageCal &
    // State)
    public int basemaxhp = 100;
    public int maxenergyshield = 100;
    public int basestamina = 100;
    public int basedamage = 25;
    public int defense = 10;
    public double defmod = 1.0;

    // Offensive Stats
    public double haste = 1.0; // Hệ số tốc độ hành động (1.0 = 100%)
    public int armorPen = 0; // Xuyên giáp phẳng
    public double armorPenPercent = 0.0; // Xuyên giáp theo % (nhận từ Equipment)
    public double critRate = 0.05;
    public double critSeverity = 1.50;
    public double skillRecovery = 0.0;
    public double controlPower = 0.0;

    // Defensive Stats
    public double hpRegen = 0.0;
    public double staminaRegen = 6.0;
    public double staminaRegenAccum = 0.0;
    public double blockRate = 0.05;
    public double blockSeverity = 0.40;
    public double controlResist = 0.0;

    // Utility Stats
    public double mobility = 1.0;
    public double expGain = 1.0;
    public double unitBaseSoulEnergy = 100.0;
    public double rawMaxSoulEnergy = 100.0;
    public double soulEnergy = 100.0;
    public double maxsoulEnergy = 100.0;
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
        // Bước 1: Tính lại Raw Stats theo Level hiện tại
        recalculatePlayerRawStats();

        // Bước 2: Gán giá trị khởi đầu từ Raw Stats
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

        // Bước 3: Cộng toàn bộ chỉ số từ 8 ô Trang bị (nếu có)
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
                    // Chỉ số phẳng (Flat bonuses)
                    this.basedamage += eq.finalatkBonus;
                    this.defense += eq.finaldefBonus;
                    this.basemaxhp += eq.finalhpBonus;
                    this.maxenergyshield += eq.finalEnergyShieldBonus;
                    this.basestamina += eq.finalManaBonus;
                    this.hpRegen += eq.finalHpRegenBonus;
                    this.staminaRegen += eq.finalStaminaRegenBonus;

                    // Chỉ số phần trăm (Percentage bonuses)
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

        // Bước 4: Hồi máu mặc định 1% Max HP/giây (giống Darkrise) & Lợi suất giảm dần (Diminishing Returns)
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

        this.haste = Math.min(2.50, this.haste);
        this.controlResist = Math.min(0.75, this.controlResist);
        this.mobility = Math.min(2.00, this.mobility);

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

        // Đổ đầy máu khi quái vừa spawn
        this.hp = this.basemaxhp;
        this.energyshield = this.maxenergyshield;
    }

    public void recalculateMonsterStats() {
        int lv = Math.max(1, this.level) - 1;

        // 1. HP tăng theo hàm mũ 1.30 (khớp với đường cong vũ khí (lv)^1.3 của người
        // chơi)
        double hpMult = 1.0 + (0.22 * lv) + (0.08 * Math.pow(lv, 1.30));
        this.rawBaseMaxHp = (int) Math.round(this.unitBaseMaxHp * hpMult);

        // 2. Sát thương tăng theo hàm mũ 1.22 (cân bằng với Máu + Lá chắn + Giáp của
        // người chơi)
        double dmgMult = 1.0 + (0.16 * lv) + (0.05 * Math.pow(lv, 1.22));
        this.rawBaseDamage = (int) Math.round(this.unitBaseDamage * dmgMult);

        // 3. Giáp tăng theo hàm mũ 1.15 + tuyến tính
        this.rawBaseDefense = (int) Math.round(this.unitBaseDefense + (2.5 * lv) + (0.6 * Math.pow(lv, 1.15)));

        // 4. Lá chắn năng lượng (nếu quái tinh anh / boss có unitBaseEnergyShield > 0)
        this.rawMaxEnergyShield = (this.unitBaseEnergyShield > 0)
                ? (int) Math.round(this.unitBaseEnergyShield * hpMult)
                : 0;

        // 5. Bù đắp chỉ số phụ tự nhiên theo cấp cho quái (do quái không có Substats từ
        // đồ)
        double subGrowth = Math.sqrt(lv);
        this.rawHaste = Math.min(1.40, 1.00 + 0.025 * subGrowth); // Tối đa +40% tốc đánh ở cấp cao
        this.rawCritRate = Math.min(0.25, 0.05 + 0.015 * subGrowth); // Tối đa 25% chí mạng
        this.rawCritSeverity = Math.min(2.00, 1.50 + 0.030 * subGrowth); // Tối đa 200% sát thương chí mạng
        this.rawBlockRate = Math.min(0.25, 0.03 + 0.015 * subGrowth); // Tối đa 25% đỡ đòn
        this.rawControlResist = Math.min(0.50, 0.03 * subGrowth); // Kháng khống chế tự nhiên
        this.rawArmorPen = (int) Math.round(lv * 0.8); // Xuyên giáp phẳng theo cấp

        // 6. Áp thẳng từ Raw sang Final Combat Stats cho quái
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

    // =========================================================================
    // PHẦN C: KINH NGHIỆM & HỒI PHỤC (EXP & REGEN)
    // =========================================================================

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

        // Chỉ gọi updatePlayerStats 1 lần duy nhất sau khi tính xong số cấp tăng thêm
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