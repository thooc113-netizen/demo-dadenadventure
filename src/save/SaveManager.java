package save;

import GameStates.PlayState;
import Map.*;
import Skill.*;
import entities.Playertest;
import items.*;
import java.io.*;
import java.nio.file.*;

/**
 * SaveManager chịu trách nhiệm chuyển đổi qua lại giữa Game đang chạy (PlayState) và File trên ổ cứng.
 */
public class SaveManager {
    private static final Path SAVE_DIR  = Paths.get(System.getProperty("user.home"), ".daden_adventure");
    private static final Path SAVE_FILE = SAVE_DIR.resolve("save_slot1.dat");
    private static final Path TEMP_FILE = SAVE_DIR.resolve("save_slot1.tmp");

    public static boolean isLoading = false;

    public static boolean hasSave() {
        return Files.exists(SAVE_FILE);
    }

    public static boolean save(PlayState ps) {
        if (isLoading || ps == null || ps.player == null) return false;
        try {
            Files.createDirectories(SAVE_DIR);

            SaveData data = extractFromGame(ps);

            try (ObjectOutputStream oos = new ObjectOutputStream(Files.newOutputStream(TEMP_FILE))) {
                oos.writeObject(data);
            }

            try {
                Files.move(TEMP_FILE, SAVE_FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(TEMP_FILE, SAVE_FILE, StandardCopyOption.REPLACE_EXISTING);
            }
            ps.notifySaved();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean load(PlayState ps) {
        if (!hasSave() || ps == null || ps.player == null) return false;
        isLoading = true;
        try (ObjectInputStream ois = new ObjectInputStream(Files.newInputStream(SAVE_FILE))) {
            SaveData data = (SaveData) ois.readObject();

            applyToGame(ps, data);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        } finally {
            isLoading = false;
        }
    }

    private static SaveData extractFromGame(PlayState ps) {
        SaveData d = new SaveData();
        Playertest p = ps.player;

        boolean isDead = (p.stats.hp <= 0 || p.currentstate == p.deadstate);
        if (isDead) {
            TrainingGroundMap tg = new TrainingGroundMap(ps, ps.gp);
            d.currentMap = "TrainingGroundMap";
            d.respawnX = tg.spawnX;
            d.respawnY = tg.spawnY;
        } else {
            d.currentMap = (ps.currentmap != null) ? ps.currentmap.getClass().getSimpleName() : "TrainingGroundMap";
            d.respawnX = p.x;
            d.respawnY = p.y;
        }
        d.statueIntroSpoken = TrainingGroundMap.isIntroSpoken();
        d.cooperUnlocked = (p.petmng != null && p.petmng.cooperUnlocked);

        d.level = p.stats.level;
        d.exp = p.stats.exp;
        d.activeSkillPoints = p.stats.activeSkillPoints;
        d.passiveSkillPoints = p.stats.passiveSkillPoints;
        d.hp = isDead ? p.stats.basemaxhp : Math.max(1, p.stats.hp);
        d.stamina = isDead ? p.stats.basestamina : p.stats.stamina;
        d.soulEnergy = p.stats.soulEnergy;

        d.coin = p.inventory.coin;
        d.gem = p.inventory.gem;
        for (Item it : p.inventory.items) {
            if (it != null) d.bagItems.add(packItem(it));
        }

        saveEquipSlot(d, "WEAPON",   p.inventory.currentWeapon);
        saveEquipSlot(d, "ARMOR",    p.inventory.currentArmor);
        saveEquipSlot(d, "HELMET",   p.inventory.currentHelmet);
        saveEquipSlot(d, "SHIELD",   p.inventory.currentShield);
        saveEquipSlot(d, "GLOVES",   p.inventory.currentGloves);
        saveEquipSlot(d, "BOOTS",    p.inventory.currentBoots);
        saveEquipSlot(d, "RING",     p.inventory.currentRing);
        saveEquipSlot(d, "ARTIFACT", p.inventory.currentArtifact);
        if (p.inventory.quickConsumables != null) {
            for (int q = 0; q < p.inventory.quickConsumables.length; q++) {
                if (p.inventory.quickConsumables[q] != null) {
                    d.equipped.put("QUICK_" + q, packItem(p.inventory.quickConsumables[q]));
                }
            }
        }

        for (PassiveNode node : p.psmng.nodes) {
            if (node != null && node.unlocked) d.unlockedPassiveIds.add(node.id);
        }

        for (ActiveSkill sk : p.smng.skillDatabase.values()) {
            if (sk.learned) d.learnedSkillIds.add(sk.id);
            if (sk.isUnlocked) d.unlockedSkillRanks.put(sk.id, sk.rank);
        }

        d.equippedSkillSlots = new int[p.smng.equippedSlots.length];
        for (int i = 0; i < p.smng.equippedSlots.length; i++) {
            d.equippedSkillSlots[i] = (p.smng.equippedSlots[i] != null) ? p.smng.equippedSlots[i].id : -1;
        }
        return d;
    }

    private static void applyToGame(PlayState ps, SaveData d) {
        Playertest p = ps.player;

        p.inventory.items.clear();
        p.inventory.coin = d.coin;
        p.inventory.gem = d.gem;
        if (p.petmng != null) {
            p.petmng.cooperUnlocked = d.cooperUnlocked;
            if (d.cooperUnlocked) {
                p.petmng.equipPet("cooper");
            } else {
                p.petmng.unequipPet();
            }
        }
        for (SaveData.SavedItem si : d.bagItems) {
            Item item = unpackItem(si);
            if (item != null) p.inventory.items.add(item);
        }

        p.inventory.currentWeapon   = (Equipment) unpackItem(d.equipped.get("WEAPON"));
        p.inventory.currentArmor    = (Equipment) unpackItem(d.equipped.get("ARMOR"));
        p.inventory.currentHelmet   = (Equipment) unpackItem(d.equipped.get("HELMET"));
        p.inventory.currentShield   = (Equipment) unpackItem(d.equipped.get("SHIELD"));
        p.inventory.currentGloves   = (Equipment) unpackItem(d.equipped.get("GLOVES"));
        p.inventory.currentBoots    = (Equipment) unpackItem(d.equipped.get("BOOTS"));
        p.inventory.currentRing     = (Equipment) unpackItem(d.equipped.get("RING"));
        p.inventory.currentArtifact = (Equipment) unpackItem(d.equipped.get("ARTIFACT"));
        if (p.inventory.quickConsumables != null) {
            for (int q = 0; q < p.inventory.quickConsumables.length; q++) {
                Item qi = unpackItem(d.equipped.get("QUICK_" + q));
                p.inventory.quickConsumables[q] = (qi instanceof items.Consumable qc) ? qc : null;
            }
        }

        for (PassiveNode node : p.psmng.nodes) {
            if (node != null) node.unlocked = d.unlockedPassiveIds.contains(node.id);
        }
        if (p.psmng.nodes[58] != null) p.psmng.nodes[58].unlocked = true;

        for (ActiveSkill sk : p.smng.skillDatabase.values()) {
            sk.learned = true;
            sk.isUnlocked = true;
            if (d.unlockedSkillRanks != null && d.unlockedSkillRanks.containsKey(sk.id)) {
                sk.rank = Math.max(1, d.unlockedSkillRanks.get(sk.id));
            } else {
                sk.rank = 1;
            }
        }
        for (int i = 0; i < p.smng.equippedSlots.length; i++) {
            p.smng.equippedSlots[i] = null;
            if (d.equippedSkillSlots != null && i < d.equippedSkillSlots.length && d.equippedSkillSlots[i] != -1) {
                p.smng.equipToSlot(i, d.equippedSkillSlots[i]);
            }
        }

        p.stats.level = d.level;
        p.stats.exp = d.exp;
        p.stats.activeSkillPoints = d.activeSkillPoints;
        p.stats.passiveSkillPoints = d.passiveSkillPoints;
        p.psmng.applyAllPassives();
        p.smng.syncAllSkills();

        p.stats.hp = Math.max(1, Math.min(d.hp, p.stats.basemaxhp));
        p.stats.energyshield = p.stats.maxenergyshield;
        p.stats.stamina = Math.max(0, Math.min(d.stamina, p.stats.basestamina));
        p.stats.soulEnergy = Math.max(d.soulEnergy, p.stats.maxsoulEnergy);
        if (!p.SoulReleased) {
            p.Soulaccumulate = Math.max(p.Soulaccumulate, p.stats.maxsoulEnergy);
        }
        p.active = true;
        if (p.idlestate != null) {
            p.changeState(p.idlestate);
        }

        TrainingGroundMap.setIntroSpoken(true);

        Map targetMap = createMapByName(ps, d.currentMap);
        ps.changeMap(targetMap, d.respawnX, d.respawnY);
    }

    private static void saveEquipSlot(SaveData d, String key, Equipment eq) {
        if (eq != null) d.equipped.put(key, packItem(eq));
    }

    private static SaveData.SavedItem packItem(Item it) {
        SaveData.SavedItem si = new SaveData.SavedItem();
        si.itemId = it.id;
        if (it instanceof Material m) si.quantity = m.count;
        else if (it instanceof items.Consumable c) si.quantity = c.count;

        if (it instanceof Equipment eq) {
            si.isEquipment = true;
            si.level = eq.level;
            si.upgradelevel = eq.upgradelevel;
            si.infuseCount = eq.infuseCount;
            si.durability = eq.Durability;
            si.maxDurability = eq.MaxDurability;
            si.baseAtk = eq.baseatkBonus;
            si.baseDef = eq.basedefBonus;
            si.baseHp  = eq.basehpBonus;
            si.baseHaste    = eq.baseHasteBonus;
            si.baseMobility = eq.baseMobilityBonus;
            si.baseCritRate = eq.baseCritRateBonus;
            si.baseBlockRate= eq.baseBlockRateBonus;

            si.extraEnergyShield = eq.directExtraEnergyShield;
            si.extraMana         = eq.directExtraMana;
            si.extraSoulEnergy   = eq.directExtraSoulEnergy;
            si.extraCritSev      = eq.directExtraCritSeverity;
            si.extraArmorPen     = eq.directExtraArmorPen;
            si.extraSkillRec     = eq.directExtraSkillRecovery;
            si.extraCtrlPow      = eq.directExtraControlPower;
            si.extraHpRegen      = eq.directExtraHpRegen;
            si.extraStamRegen    = eq.directExtraStaminaRegen;
            si.extraBlockSev     = eq.directExtraBlockSeverity;
            si.extraCtrlRes      = eq.directExtraControlResist;
            si.extraExpGain      = eq.directExtraExpGain;

            for (int i = 0; i < Equipment.MAX_GEM_SLOTS; i++) {
                si.slotUnlocked[i] = eq.gemSlots[i].unlocked;
                si.socketedGemIds[i] = (eq.gemSlots[i].gem != null) ? eq.gemSlots[i].gem.id : -1;
            }
        }
        return si;
    }

    private static Item unpackItem(SaveData.SavedItem si) {
        if (si == null) return null;
        Item base = ItemRegistry.createItem(si.itemId, Math.max(1, si.level));
        if (base instanceof Material m) m.count = si.quantity;
        else if (base instanceof items.Consumable c) c.count = Math.max(1, si.quantity);

        if (base instanceof Equipment eq && si.isEquipment) {
            eq.upgradelevel = si.upgradelevel;
            eq.infuseCount = si.infuseCount;
            eq.Durability = si.durability;
            eq.MaxDurability = si.maxDurability;
            eq.baseatkBonus = si.baseAtk;
            eq.basedefBonus = si.baseDef;
            eq.basehpBonus  = si.baseHp;
            eq.baseHasteBonus     = si.baseHaste;
            eq.baseMobilityBonus  = si.baseMobility;
            eq.baseCritRateBonus  = si.baseCritRate;
            eq.baseBlockRateBonus = si.baseBlockRate;

            eq.directExtraEnergyShield  = si.extraEnergyShield;
            eq.directExtraMana          = si.extraMana;
            eq.directExtraSoulEnergy    = si.extraSoulEnergy;
            eq.directExtraCritSeverity  = si.extraCritSev;
            eq.directExtraArmorPen      = si.extraArmorPen;
            eq.directExtraSkillRecovery = si.extraSkillRec;
            eq.directExtraControlPower  = si.extraCtrlPow;
            eq.directExtraHpRegen       = si.extraHpRegen;
            eq.directExtraStaminaRegen  = si.extraStamRegen;
            eq.directExtraBlockSeverity = si.extraBlockSev;
            eq.directExtraControlResist = si.extraCtrlRes;
            eq.directExtraExpGain       = si.extraExpGain;

            for (int i = 0; i < Equipment.MAX_GEM_SLOTS; i++) {
                eq.gemSlots[i].unlocked = si.slotUnlocked[i];
                if (si.socketedGemIds[i] != -1) {
                    Item g = ItemRegistry.createItem(si.socketedGemIds[i], 1);
                    if (g instanceof Gem gem) eq.gemSlots[i].gem = gem;
                }
            }
            eq.calculateStats();
        }
        return base;
    }

    private static Map createMapByName(PlayState ps, String name) {
        if ("TheBotaneMap".equals(name))       return new TheBotaneMap(ps, ps.gp);
        if ("TrainingGroundMap".equals(name))  return new TrainingGroundMap(ps, ps.gp);
        if ("TrainingArenaMap".equals(name))   return new TrainingArenaMap(ps, ps.gp);
        if ("BlacksmithHomeMap".equals(name))  return new BlacksmithHomeMap(ps, ps.gp);
        if ("JewelerHomeMap".equals(name))     return new JewelerHomeMap(ps, ps.gp);
        if ("PotionHomeMap".equals(name))      return new PotionHomeMap(ps, ps.gp);
        if ("SporewoodValleyMap".equals(name)) return new SporewoodValleyMap(ps, ps.gp);
        if ("RockyPassMap".equals(name))       return new RockyPassMap(ps, ps.gp);
        if ("TheBotaneStage2Map".equals(name)) return new TheBotaneStage2Map(ps, ps.gp);
        if ("TheBotaneStage3Map".equals(name)) return new TheBotaneStage3Map(ps, ps.gp);
        if ("TheBotaneBossMap".equals(name)) return new TheBotaneBossMap(ps, ps.gp);
        if ("SunsetValleySpawnMap".equals(name)) return new SunsetValleySpawnMap(ps, ps.gp);
        if ("SunsetValleyStage2Map".equals(name)) return new SunsetValleyStage2Map(ps, ps.gp);
        if ("SunsetValleyStage3Map".equals(name)) return new SunsetValleyStage3Map(ps, ps.gp);
        if ("SunsetValleyBossMap".equals(name)) return new SunsetValleyBossMap(ps, ps.gp);
        if ("RockyPassSpawnMap".equals(name)) return new RockyPassSpawnMap(ps, ps.gp);
        if ("RockyPassStage2Map".equals(name)) return new RockyPassStage2Map(ps, ps.gp);
        if ("RockyPassStage3Map".equals(name)) return new RockyPassStage3Map(ps, ps.gp);
        if ("RockyPassBossMap".equals(name)) return new RockyPassBossMap(ps, ps.gp);
        if ("SporewoodSpawnMap".equals(name)) return new SporewoodSpawnMap(ps, ps.gp);
        if ("SporewoodStage2Map".equals(name)) return new SporewoodStage2Map(ps, ps.gp);
        if ("SporewoodStage3Map".equals(name)) return new SporewoodStage3Map(ps, ps.gp);
        if ("SporewoodBossMap".equals(name)) return new SporewoodBossMap(ps, ps.gp);
        return new SunsetValleyMap(ps, ps.gp);
    }
}
