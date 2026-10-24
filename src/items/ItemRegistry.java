package items;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;
import javax.imageio.ImageIO;

import items.Equipment.EquipType;
import items.Item.ItemType;
import items.Rarity.rarity;
import items.SkillBook.booktype;

public class ItemRegistry {
    private static HashMap<Integer, Item> itemTemplates = new HashMap<>();

    public static void loadData() {
        // weapon
        Equipment woodensword = new Equipment(1, "AAAASWORDUSER", EquipType.WEAPON, rarity.COMMON);
        woodensword.baseatkBonus = 5;
        woodensword.baseCritRateBonus = 0.1;
        
        Equipment ironsword = new Equipment(2, "IronSword", EquipType.WEAPON, rarity.UNCOMMON);
        ironsword.baseatkBonus = 8;
        
        try {
            ironsword.image = ImageIO.read(ItemRegistry.class.getResourceAsStream("/SwordImage/IronSword.png"));
            woodensword.image = ImageIO.read(ItemRegistry.class.getResourceAsStream("/SwordImage/Shark_Anchor.png"));
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        registry(1, woodensword);
        registry(2, ironsword);

        // active skillbook
        SkillBook activeCommon    = new SkillBook(11, "Bí Kíp Tân Binh", booktype.ACTIVESKILL, rarity.COMMON);
        SkillBook activeUncommon  = new SkillBook(12, "Bí Kíp Chiến Binh", booktype.ACTIVESKILL, rarity.UNCOMMON);
        SkillBook activeRare      = new SkillBook(13, "Điển Tích Chiến Đấu", booktype.ACTIVESKILL, rarity.RARE);
        SkillBook activeEpic      = new SkillBook(14, "Điển Tích Anh Hùng", booktype.ACTIVESKILL, rarity.EPIC);
        SkillBook activeLegendary = new SkillBook(15, "Thánh Thư Chiến Tranh", booktype.ACTIVESKILL, rarity.LEGENDARY);
        SkillBook activeMythic    = new SkillBook(16, "Cấm Thư Hủy Diệt", booktype.ACTIVESKILL, rarity.MYTHIC);

        // passive skillbook
        SkillBook passiveCommon    = new SkillBook(21, "Sổ Tay Thể Lực", booktype.PASSIVESKILL, rarity.COMMON);
        SkillBook passiveUncommon  = new SkillBook(22, "Sổ Tay Kháng Cự", booktype.PASSIVESKILL, rarity.UNCOMMON);
        SkillBook passiveRare      = new SkillBook(23, "Bản Thảo Nội Tiềm", booktype.PASSIVESKILL, rarity.RARE);
        SkillBook passiveEpic      = new SkillBook(24, "Bản Thảo Hộ Vệ", booktype.PASSIVESKILL, rarity.EPIC);
        SkillBook passiveLegendary = new SkillBook(25, "Thánh Thư Khải Huyền", booktype.PASSIVESKILL, rarity.LEGENDARY);
        SkillBook passiveMythic    = new SkillBook(26, "Cấm Thư Sáng Thế", booktype.PASSIVESKILL, rarity.MYTHIC);

        
        try {
        
            activeCommon.image    = ImageIO.read(ItemRegistry.class.getResourceAsStream("/Items/Books/Active_Common.png"));
            activeUncommon.image  = ImageIO.read(ItemRegistry.class.getResourceAsStream("/Items/Books/Active_Uncommon.png"));
            activeRare.image      = ImageIO.read(ItemRegistry.class.getResourceAsStream("/Items/Books/Active_Rare.png"));
            activeEpic.image      = ImageIO.read(ItemRegistry.class.getResourceAsStream("/Items/Books/Active_Epic.png"));
            activeLegendary.image = ImageIO.read(ItemRegistry.class.getResourceAsStream("/Items/Books/Active_Legendary.png"));
            activeMythic.image    = ImageIO.read(ItemRegistry.class.getResourceAsStream("/Items/Books/Active_Mythic.png"));

            passiveCommon.image    = ImageIO.read(ItemRegistry.class.getResourceAsStream("/Items/Books/Passive_Common.png"));
            passiveUncommon.image  = ImageIO.read(ItemRegistry.class.getResourceAsStream("/Items/Books/Passive_Uncommon.png"));
            passiveRare.image      = ImageIO.read(ItemRegistry.class.getResourceAsStream("/Items/Books/Passive_Rare.png"));
            passiveEpic.image      = ImageIO.read(ItemRegistry.class.getResourceAsStream("/Items/Books/Passive_Epic.png"));
            passiveLegendary.image = ImageIO.read(ItemRegistry.class.getResourceAsStream("/Items/Books/Passive_Legendary.png"));
            passiveMythic.image    = ImageIO.read(ItemRegistry.class.getResourceAsStream("/Items/Books/Passive_Mythic.png"));
            
        } catch (Exception e) {
            e.printStackTrace();
        }
        registry(11, activeCommon);
        registry(12, activeUncommon);
        registry(13, activeRare);
        registry(14, activeEpic);
        registry(15, activeLegendary);
        registry(16, activeMythic);
        registry(21, passiveCommon);
        registry(22, passiveUncommon);
        registry(23, passiveRare);
        registry(24, passiveEpic);
        registry(25, passiveLegendary);
        registry(26, passiveMythic);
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