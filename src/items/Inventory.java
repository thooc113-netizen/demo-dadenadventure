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
}