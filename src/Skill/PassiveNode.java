package Skill;

import java.awt.Color;

import entities.Playertest;

public class PassiveNode {
    public int id;
    public String name;
    public String description;
    public boolean unlocked = false;
    public Playertest p;

    public enum NodeType {
        MINOR, MAJOR , KEYSTONE
    }
    public NodeType nodetype;

    public Color themeColor;
    
    public int[] parentIds; 
    public int drawX, drawY; 
    
    public int bonusDamage = 0;
    public int bonusMaxHp = 0;
    public int bonusDefense = 0;
    public int bonusMaxEnergyShield = 0;
    public int bonusMaxSoulEnergy = 0;

    public double bonusHaste = 0.0;
    public double bonusCritRate = 0.0;
    public double bonusCritSeverity = 0.0;
    public double bonusArmorPen = 0.0;
    public double bonusBlockRate = 0.0;
    public double bonusControlResist = 0.0;
    public double bonusSkillRecovery = 0.0;
    public double bonusMobility = 0.0;
    public double bonusSoulDecayReduction = 0.0;


    public PassiveNode(Playertest p, int id, String name, String description, NodeType nodetype, int[] parentIds, int drawX, int drawY) {
        this.p = p;
        this.id = id;
        this.name = name;
        this.description = description;
        this.nodetype = nodetype;
        this.parentIds = parentIds;
        this.drawX = drawX;
        this.drawY = drawY;
        this.themeColor = Color.WHITE;
    }

    // ==========================================
    // ÁP DỤNG CHỈ SỐ VÀO TRẠNG THÁI NGƯỜI CHƠI
    // ==========================================
    public void boost() {
        if (!this.unlocked || p == null || p.stats == null) return;

        // 1. Dù là MINOR hay MAJOR đều cộng dồn chỉ số nếu có cấu hình
        p.stats.basedamage += this.bonusDamage;
        p.stats.basemaxhp += this.bonusMaxHp;
        p.stats.defense += this.bonusDefense;
        p.stats.maxenergyshield += this.bonusMaxEnergyShield;
        p.stats.maxsoulEnergy += this.bonusMaxSoulEnergy;
        
        p.stats.haste += this.bonusHaste;
        p.stats.critRate += this.bonusCritRate;
        p.stats.critSeverity += this.bonusCritSeverity;
        p.stats.armorPenPercent += this.bonusArmorPen;
        p.stats.blockRate += this.bonusBlockRate;
        p.stats.controlResist += this.bonusControlResist;
        p.stats.skillRecovery += this.bonusSkillRecovery;
        p.stats.mobility += this.bonusMobility;
        p.stats.soulDecayRate = Math.max(0.0, p.stats.soulDecayRate - this.bonusSoulDecayReduction);

        // 2. Kích hoạt cờ nội tại ẩn nếu đây là Keystone
    }
    public PassiveNode setThemeColor(Color c) { this.themeColor = c; return this; }
    public PassiveNode setBonusDamage(int val) { this.bonusDamage = val; return this; }
    public PassiveNode setBonusMaxHp(int val) { this.bonusMaxHp = val; return this; }
    public PassiveNode setBonusDefense(int val) { this.bonusDefense = val; return this; }
    public PassiveNode setBonusMaxEnergyShield(int val) { this.bonusMaxEnergyShield = val; return this; }
    public PassiveNode setBonusMaxSoulEnergy(int val) { this.bonusMaxSoulEnergy = val; return this; }
    
    public PassiveNode setBonusHaste(double val) { this.bonusHaste = val; return this; }
    public PassiveNode setBonusCritRate(double val) { this.bonusCritRate = val; return this; }
    public PassiveNode setBonusCritSeverity(double val) { this.bonusCritSeverity = val; return this; }
    public PassiveNode setBonusArmorPen(double val) { this.bonusArmorPen = val; return this; }
    public PassiveNode setBonusBlockRate(double val) { this.bonusBlockRate = val; return this; }
    public PassiveNode setBonusControlResist(double val) { this.bonusControlResist = val; return this; }
    public PassiveNode setBonusSkillRecovery(double val) { this.bonusSkillRecovery = val; return this; }
    public PassiveNode setBonusMobility(double val) { this.bonusMobility = val; return this; }
    public PassiveNode setBonusSoulDecayReduction(double val) { this.bonusSoulDecayReduction = val; return this; }
    
}