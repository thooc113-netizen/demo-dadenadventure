package items;

import java.util.function.Predicate;
import entities.Playertest;
import entities.SoundURL;
import items.Rarity.rarity;

public class Consumable extends Item {
    public Consumabletype consumabletype;
    public int count = 1;
    private Predicate<Playertest> onConsume;

    public Consumable(int id, String name, rarity rare2) {
        super(id, name, rare2);
        this.type = ItemType.CONSUMABLE;
    }

    public Consumable(int id, String name, rarity rare2, Consumabletype ctype, Predicate<Playertest> onConsume) {
        super(id, name, rare2);
        this.type = ItemType.CONSUMABLE;
        this.consumabletype = ctype;
        this.onConsume = onConsume;
    }

    public Consumable(Consumable other) {
        super(other);
        this.consumabletype = other.consumabletype;
        this.count = other.count;
        this.onConsume = other.onConsume;
    }

    public enum Consumabletype {
        POTION,
        BUFF,
        SKILLBOOK
    }

    public void consume(Playertest p) {
        consume(p, true);
    }

    public void consume(Playertest p, boolean playPotionSfx) {
        if (p == null) return;
        boolean ok = (onConsume == null) || onConsume.test(p);
        if (!ok) {
            if (p.gp != null) p.gp.playSound(SoundURL.UI_ERROR);
            return;
        }
        if (p.gp != null) {
            if (playPotionSfx && consumabletype == Consumabletype.POTION) p.gp.playSound(SoundURL.POTION_DRINK);
            else if (consumabletype == Consumabletype.BUFF) p.gp.playSound(SoundURL.STATUS_BUFF);
        }
        this.count--;
        if (this.count <= 0 && p.inventory != null) {
            p.inventory.removeItem(this);
        }
    }
}
