package GameStates;

import entities.EntityStats;
import entities.Playertest;
import items.*;
import Skill.ActiveSkill;
import java.util.HashMap;
import java.util.IdentityHashMap;

/** Private, reusable RAM snapshot. Runtime entities and graphics are rebuilt. */
final class PlayerCheckpoint {
    private final EntityStats stats;
    private final Inventory inventory;
    private final int x, y;
    private final boolean released;
    private final double accumulated;
    private final boolean[] passives;
    private final HashMap<Integer, int[]> skills = new HashMap<>();
    private final int[] slots = new int[3];

    PlayerCheckpoint(Playertest player, int x, int y) {
        this.x = x;
        this.y = y;
        stats = player.stats.copy();
        inventory = copyInventory(player.inventory);
        released = player.SoulReleased;
        accumulated = player.Soulaccumulate;
        passives = new boolean[player.psmng.nodes.length];
        for (int i = 0; i < passives.length; i++)
            passives[i] = player.psmng.nodes[i] != null && player.psmng.nodes[i].unlocked;
        for (ActiveSkill skill : player.smng.skillDatabase.values())
            skills.put(skill.id, new int[]{skill.rank, skill.isUnlocked ? 1 : 0});
        for (int i = 0; i < slots.length; i++)
            slots[i] = player.smng.equippedSlots[i] == null ? -1 : player.smng.equippedSlots[i].id;
    }

    void restore(Playertest player) {
        player.inventory = copyInventory(inventory);
        player.stats = stats.copy();
        for (int i = 0; i < passives.length; i++)
            if (player.psmng.nodes[i] != null) player.psmng.nodes[i].unlocked = passives[i];
        for (ActiveSkill skill : player.smng.skillDatabase.values()) {
            int[] saved = skills.get(skill.id);
            if (saved != null) { skill.rank = saved[0]; skill.isUnlocked = saved[1] == 1; }
            skill.cooldownTimer = 0;
        }
        for (int i = 0; i < slots.length; i++)
            player.smng.equippedSlots[i] = player.smng.skillDatabase.get(slots[i]);
        // Active keystone effects belong to the old runtime, not permanent progression.
        player.stats.soulDecayRate = new EntityStats().soulDecayRate;
        player.stats.updatePlayerStats(player);
        player.stats.flashcounter = player.stats.invinciblecounter = player.stats.hpRegenTick = 0;
        player.smng.syncAllSkills();
        player.SoulReleased = released;
        player.Soulaccumulate = accumulated;
        player.x = x;
        player.y = y;
        player.syncCollisionBox();
        player.centerX = player.collisionbox.x + player.collisionbox.width / 2;
        player.centerY = player.collisionbox.y + player.collisionbox.height / 2;
        player.changeState(player.fallstate);
    }

    private static Inventory copyInventory(Inventory source) {
        Inventory target = new Inventory();
        IdentityHashMap<Item, Item> copies = new IdentityHashMap<>();
        target.maxCapacity = source.maxCapacity;
        target.coin = source.coin;
        target.gem = source.gem;
        target.autoCollectEquip = source.autoCollectEquip;
        target.autoCollectConsumable = source.autoCollectConsumable;
        target.minEquipRarity = source.minEquipRarity;
        target.minConsumableRarity = source.minConsumableRarity;
        for (Item item : source.items) target.items.add(copy(item, copies));
        target.currentWeapon = (Equipment) copy(source.currentWeapon, copies);
        target.currentArmor = (Equipment) copy(source.currentArmor, copies);
        target.currentHelmet = (Equipment) copy(source.currentHelmet, copies);
        target.currentShield = (Equipment) copy(source.currentShield, copies);
        target.currentGloves = (Equipment) copy(source.currentGloves, copies);
        target.currentBoots = (Equipment) copy(source.currentBoots, copies);
        target.currentRing = (Equipment) copy(source.currentRing, copies);
        target.currentArtifact = (Equipment) copy(source.currentArtifact, copies);
        return target;
    }

    private static Item copy(Item source, IdentityHashMap<Item, Item> copies) {
        if (source == null) return null;
        return copies.computeIfAbsent(source, item -> {
            Item result;
            if (item instanceof Equipment eq) result = eq.copyExact();
            else if (item instanceof Gem gem) result = new Gem(gem);
            else if (item instanceof Material mat) result = new Material(mat);
            else if (item instanceof SkillBook book) result = new SkillBook(book);
            else if (item.getClass() == Item.class) result = new Item(item);
            else throw new IllegalArgumentException("Add checkpoint copier for " + item.getClass());
            result.rarestatus = new Rarity(item.rarestatus.rare);
            return result;
        });
    }
}
