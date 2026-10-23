package items;

import entities.Playertest;
import items.Rarity.rarity;

public class Consumable extends Item {
    Consumabletype consumabletype;
    
    public Consumable(int id, String name,  rarity rare2) {
        super(id, name, rare2);
        this.type = type.CONSUMABLE;
    }
    public enum Consumabletype {
        POTION,
        SKILLBOOK,
    }
    public void consume(Playertest p){
        
    }

    
    
}
