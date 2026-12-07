package items;

import items.Item;
import items.Equipment;
import java.util.ArrayList;

public class Inventory {
    public ArrayList<Item> items = new ArrayList<>();
    public int maxCapacity = 40;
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
    public Consumable[] quickConsumables = new Consumable[3];
    public boolean autoCollectEquip = true;
    public boolean autoCollectConsumable = true;
    public boolean autoCollectMaterial = true;

    public Rarity.rarity minEquipRarity = Rarity.rarity.COMMON;
    public Rarity.rarity minConsumableRarity = Rarity.rarity.COMMON;
    public Rarity.rarity minMaterialRarity = Rarity.rarity.COMMON;

    public boolean addItem(Item item) {
        if (item == null)
        return false;
        if (item instanceof Material incomingMat) {
            for (Item existing : items) {
                if (existing instanceof Material mat && mat.id == incomingMat.id) {
                    mat.count = Math.min(mat.maxStack, mat.count + incomingMat.count);
                    return true;
                }
            }
        }
        if (item instanceof Consumable incomingCons && incomingCons.consumabletype != Consumable.Consumabletype.SKILLBOOK) {
            for (int q = 0; q < quickConsumables.length; q++) {
                Consumable qc = quickConsumables[q];
                if (qc != null && qc.id == incomingCons.id && qc.count < 99) {
                    qc.count = Math.min(99, qc.count + incomingCons.count);
                    return true;
                }
            }
            for (Item existing : items) {
                if (existing instanceof Consumable cons && cons.id == incomingCons.id) {
                    cons.count = Math.min(99, cons.count + incomingCons.count);
                    return true;
                }
            }
        }
        if (getCountByType(item.type) < maxCapacity) {
            items.add(item);
            return true;
        }
        return false;
    }

    public int getCountByType(Item.ItemType type) {
        int c = 0;
        for (Item it : items) {
            if (it != null && it.type == type) c++;
        }
        return c;
    }

    public boolean hasSpaceFor(Item item) {
        if (item == null) return false;
        if (item instanceof Material incomingMat) {
            for (Item existing : items) {
                if (existing instanceof Material mat && mat.id == incomingMat.id && mat.count < mat.maxStack) {
                    return true;
                }
            }
        }
        if (item instanceof Consumable incomingCons && incomingCons.consumabletype != Consumable.Consumabletype.SKILLBOOK) {
            for (int q = 0; q < quickConsumables.length; q++) {
                Consumable qc = quickConsumables[q];
                if (qc != null && qc.id == incomingCons.id && qc.count < 99) {
                    return true;
                }
            }
            for (Item existing : items) {
                if (existing instanceof Consumable cons && cons.id == incomingCons.id && cons.count < 99) {
                    return true;
                }
            }
        }
        return getCountByType(item.type) < maxCapacity;
    }

    public void removeItem(Item item) {
        items.remove(item);
        if (item != null && quickConsumables != null) {
            for (int q = 0; q < quickConsumables.length; q++) {
                if (quickConsumables[q] == item) {
                    quickConsumables[q] = null;
                }
            }
        }
    }

    public boolean shouldAutoCollect(Item item) {
        if (item == null || !hasSpaceFor(item))
        return false;

        Rarity.rarity itemRarity = (item.rarestatus != null && item.rarestatus.rare != null)
        ? item.rarestatus.rare
        : Rarity.rarity.COMMON;

        if (item.type == Item.ItemType.EQUIP) {
            return autoCollectEquip && itemRarity.ordinal() >= minEquipRarity.ordinal();
        }
        if (item.type == Item.ItemType.CONSUMABLE) {
            return autoCollectConsumable && itemRarity.ordinal() >= minConsumableRarity.ordinal();
        }
        if (item.type == Item.ItemType.MATERIAL) {
            return autoCollectMaterial && itemRarity.ordinal() >= minMaterialRarity.ordinal();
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
        } else if (type == Item.ItemType.MATERIAL) {
            if (!autoCollectMaterial) {
                autoCollectMaterial = true;
                minMaterialRarity = levels[0];
            } else if (minMaterialRarity.ordinal() == levels.length - 1) {
                autoCollectMaterial = false;
            } else {
                minMaterialRarity = levels[minMaterialRarity.ordinal() + 1];
            }
        }
    }

    public int getMaterialCount(int materialId) {
        int total = 0;
        for (Item it : items) {
            if (it != null && it.id == materialId) {
                total += (it instanceof Material mat) ? mat.count : 1;
            }
        }
        return total;
    }

    public boolean consumeMaterial(int materialId, int amount) {
        if (getMaterialCount(materialId) < amount)
        return false;
        int remaining = amount;
        for (int i = items.size() - 1; i >= 0 && remaining > 0; i--) {
            Item it = items.get(i);
            if (it != null && it.id == materialId) {
                if (it instanceof Material mat) {
                    int take = Math.min(mat.count, remaining);
                    mat.count -= take;
                    remaining -= take;
                    if (mat.count <= 0)
                    items.remove(i);
                } else {
                    remaining--;
                    items.remove(i);
                }
            }
        }
        return true;
    }
}
