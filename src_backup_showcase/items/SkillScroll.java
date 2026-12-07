package items;

import entities.Playertest;
import items.Rarity.rarity;

public class SkillScroll extends Consumable {
    public int targetSkillId;
    public int priceCoin;
    public int priceGem;

    public SkillScroll(int id, String name, rarity rare, int targetSkillId, int priceCoin, int priceGem) {
        super(id, name, rare);
        this.targetSkillId = targetSkillId;
        this.priceCoin = priceCoin;
        this.priceGem = priceGem;
        this.consumabletype = Consumabletype.SKILLBOOK;
    }

    public SkillScroll(SkillScroll other) {
        super(other.id, other.name, other.rarestatus.rare);
        this.image = other.image;
        this.description = other.description;
        this.targetSkillId = other.targetSkillId;
        this.priceCoin = other.priceCoin;
        this.priceGem = other.priceGem;
        this.consumabletype = other.consumabletype;
    }

    @Override
    public void consume(Playertest p) {
        if (p == null || p.smng == null) return;
        boolean newlyLearned = p.smng.learnSkill(targetSkillId);
        if (newlyLearned) {
            p.gp.playSound(entities.SoundURL.BOOK_CONSUME);
            p.inventory.removeItem(this);
        } else {
            p.gp.playSound(entities.SoundURL.UI_ERROR);
        }
    }
}
