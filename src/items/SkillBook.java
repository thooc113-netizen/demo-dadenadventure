package items;

import entities.Playertest;
import items.Rarity.rarity;

public class SkillBook extends Consumable {
    enum booktype{
        PASSIVESKILL,
        ACTIVESKILL
    }
    public booktype bookType;

    public SkillBook(int id, String name,booktype t ,  rarity rare2) {
        super(id, name, rare2);
        this.bookType = t;
        this.consumabletype = Consumabletype.SKILLBOOK;
    }

    // Thêm hàm khởi tạo sao chép này vào trong class SkillBook (src/items/SkillBook.java):
    public SkillBook(SkillBook other) {
        super(other.id, other.name, other.rarestatus.rare);
        this.image = other.image;
        this.description = other.description;
        this.bookType = other.bookType;
        this.consumabletype = other.consumabletype;
    }
    @Override 
    public void consume(Playertest p) {
        int pointsToGive = 1;

        switch (this.rarestatus.rare) {
            case COMMON:
                pointsToGive = 1;   
                break;
            case UNCOMMON:
                pointsToGive = 3;   
                break;
            case RARE:
                pointsToGive = 8;   
                break;
            case EPIC:
                pointsToGive = 20;
                break;
            case LEGENDARY:

                pointsToGive = 50 + (int)(Math.random() * 11); 
                break;
            case MYTHIC:
  
                pointsToGive = 150 + (int)(Math.random() * 51); 
                break;
        }


        if (this.bookType == booktype.ACTIVESKILL) {
            p.stats.activeSkillPoints += pointsToGive;
        } else if (this.bookType == booktype.PASSIVESKILL) {
            p.stats.passiveSkillPoints += pointsToGive;
        }

        p.gp.playSound(entities.SoundURL.BOOK_CONSUME);
        p.inventory.removeItem(this);
    }

    
}
