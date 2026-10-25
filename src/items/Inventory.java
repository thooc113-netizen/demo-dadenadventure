package items;

import items.Item;
import items.Equipment;
import java.util.ArrayList;

public class Inventory {
    public ArrayList<Item> items = new ArrayList<>();
    public int maxCapacity = 40; // nạp tiền thì đc lên 40
    public int coin;
    public int gem;

    public Equipment currentWeapon;
    public Equipment currentArmor;
    public Equipment currentHelmet;
    public Equipment currentShield;
    public Equipment currentGloves;
    public Equipment currentBoots;
    public Equipment currentRing;
    public Equipment currentArtifact;
    public boolean autoCollectEquip = true;
    public boolean autoCollectConsumable = true;

    public Rarity.rarity minEquipRarity = Rarity.rarity.COMMON;
    public Rarity.rarity minConsumableRarity = Rarity.rarity.COMMON;

    public boolean addItem(Item item) {
        if (items.size() < maxCapacity) {
            items.add(item);
            return true;
        }
        return false;
    }

    public void removeItem(Item item) {
        items.remove(item);
    }


    public boolean shouldAutoCollect(Item item) {
    if (item == null || items.size() >= maxCapacity) return false;

    Rarity.rarity itemRarity = (item.rarestatus != null && item.rarestatus.rare != null)
            ? item.rarestatus.rare : Rarity.rarity.COMMON;

    if (item.type == Item.ItemType.EQUIP) {
        return autoCollectEquip && itemRarity.ordinal() >= minEquipRarity.ordinal();
    }
    if (item.type == Item.ItemType.CONSUMABLE) {
        return autoCollectConsumable && itemRarity.ordinal() >= minConsumableRarity.ordinal();
    }
    return false;
}

public void cycleFilter(Item.ItemType type) {
    Rarity.rarity[] levels = Rarity.rarity.values();
    if (type == Item.ItemType.EQUIP) {
        if (!autoCollectEquip) {
            autoCollectEquip = true;
            minEquipRarity = levels[0];
        } else if (minEquipRarity.ordinal() == levels.length - 1) {
            autoCollectEquip = false;
        } else {
            minEquipRarity = levels[minEquipRarity.ordinal() + 1];
        }
    } else if (type == Item.ItemType.CONSUMABLE) {
        if (!autoCollectConsumable) {
            autoCollectConsumable = true;
            minConsumableRarity = levels[0];
        } else if (minConsumableRarity.ordinal() == levels.length - 1) {
            autoCollectConsumable = false;
        } else {
            minConsumableRarity = levels[minConsumableRarity.ordinal() + 1];
        }
    }
}
}