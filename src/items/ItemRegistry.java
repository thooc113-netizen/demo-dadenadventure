package items;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;

import javax.imageio.ImageIO;

import items.Equipment.EquipType;
import items.Item.ItemType;
import items.Rarity.rarity;

public class ItemRegistry {
    private static HashMap<Integer, Item> itemTemplates = new HashMap<>();

    public static void loadData() {
        Equipment ironsword = new Equipment(2 , "IronSword" , ItemType.EQUIP , EquipType.WEAPON , rarity.UNCOMMON  );
        Equipment woodensword = new Equipment(1, "WoodenSword", ItemType.EQUIP, EquipType.WEAPON, rarity.COMMON);
        woodensword.baseatkBonus = 5;
        ironsword.baseatkBonus = 8;
        try {

            ironsword.image = ImageIO.read(ItemRegistry.class.getResourceAsStream("/SwordImage/IronSword.png"));
            woodensword.image = ImageIO.read(ItemRegistry.class.getResourceAsStream("/SwordImage/Shark_Anchor.png"));

        } catch (IOException e) {
            e.printStackTrace();
        }
        registry(1, woodensword);
        registry(2 , ironsword);
    }

    public static void registry(int id, Item i) {
        itemTemplates.put(id, i);
    }

    public static Item createItem(int id, int level) {
        Item mold = itemTemplates.get(id);
        if (mold != null) {
            if (mold instanceof Equipment) {
                Equipment item = new Equipment((Equipment) mold);
                item.level = level;
                item.calculateStats();
                return item;
            } else
                return new Item(mold);
        }
        return null;
    }
}