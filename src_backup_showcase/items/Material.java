package items;

import items.Rarity.rarity;

public class Material extends Item {
    public int count = 1;
    public int maxStack = 999;
    public enum materialtype{
        CRAFTING , GEM
    }

    public Material(int id, String name, rarity r, String description) {
        super(id, name, r);
        this.type = ItemType.MATERIAL;
        this.description = description;
    }

    public Material(Material other) {
        super(other);
        this.count = other.count;
        this.maxStack = other.maxStack;
    }
}
