package items;

import items.Rarity.rarity;

public class Equipment extends Item {
    
    public enum EquipType {
        WEAPON,
        HEAD, 
        CHEST,   
        BOOTS,  
        GAUNTLET, 
        RING,
        ARTIFACT;
    }

    public EquipType equipType;
    
    public int level;
    public int upgradelevel;

    public int baseatkBonus;
    public int basedefBonus;
    public int basehpBonus;
    public int atkgrowth;
    
    public int finalatkBonus;
    
    public void calculateStats() {
    atkgrowth = (int)(baseatkBonus*0.15);
    if(this.equipType == EquipType.WEAPON){
    float levelBonus = (float) (this.atkgrowth * Math.pow(this.level - 1, 1.3) * this.rarestatus.rarityMultiplier());
    int rawAtk = this.baseatkBonus + Math.round(levelBonus);
    
    float upgradeMultiplier = 1.0f + (this.upgradelevel * 0.08f);
    
    this.finalatkBonus = Math.round(rawAtk * upgradeMultiplier);
    }
}
    
    public Equipment(int id, String name, ItemType type, EquipType equipType , rarity r) {
        super(id, name, type , r);
        this.equipType = equipType;
    }
    public Equipment(Equipment item){
        super(item);
        this.level = item.level;
        this.upgradelevel = item.upgradelevel;
        this.baseatkBonus = item.baseatkBonus;
        this.basedefBonus = item.basedefBonus;
        this.basehpBonus = item.basehpBonus;
        this.equipType = item.equipType;
    }
}