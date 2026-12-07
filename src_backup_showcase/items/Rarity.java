package items;

public class Rarity {
    public enum rarity{
        COMMON , UNCOMMON , RARE , EPIC , LEGENDARY , MYTHIC
    }
    public rarity rare;
    public double rarityMultiplier(){
        if(rare == rarity.COMMON) return 1.1;
        if(rare == rarity.UNCOMMON) return 1.5;
        if(rare == rarity.RARE) return 2.0;
        if(rare == rarity.EPIC) return 2.5;
        if(rare == rarity.LEGENDARY) return 3.5;
        if(rare == rarity.MYTHIC) return 5.0;
        return 1;
    }
    public Rarity(rarity r){
        this.rare = r;
    }
}
