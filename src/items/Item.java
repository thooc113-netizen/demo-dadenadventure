package items;

import java.awt.image.BufferedImage;

import items.Rarity.rarity;

public class Item {
    public int id;
    public String name;
    public String description;
    public BufferedImage image; 
    public ItemType type;
    public Rarity rarestatus;
    
    public enum ItemType {
        WEAPON, ARMOR, CONSUMABLE, MATERIAL
    }

    public Item(int id, String name, ItemType type , rarity rare2) {
        this.id = id;
        this.name = name;
        this.type = type;
        rarestatus = new Rarity(rare2);
    }
    public Item(Item item){
        this.id = item.id;
        this.name = item.name;
        this.description = item.description;
        this.image = item.image;
        this.type = item.type;
        this.rarestatus = item.rarestatus;
    } 
}