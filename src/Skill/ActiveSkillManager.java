package Skill;

import entities.Playertest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class ActiveSkillManager {
    Playertest player;
    public LinkedHashMap<Integer, ActiveSkill> skillDatabase = new LinkedHashMap<>();
    public ActiveSkill[] equippedSlots = new ActiveSkill[8];

    public ActiveSkillManager(Playertest player) {
        this.player = player;
        initAllSkills();
        syncAllSkills();
    }

    private void initAllSkills() {
        skillDatabase.put(5, new SoulReleaseSkill(player));
        skillDatabase.put(6, new SoulBarretSkill(player));
        skillDatabase.put(1, new DarkBlister(player));
        skillDatabase.put(2, new NecroBall(player));
        skillDatabase.put(3, new EtherealWhip(player));
        skillDatabase.put(4, new EnumaElish(player));
        skillDatabase.put(7, new ThunderBoltSkill(player));
        skillDatabase.put(8, new IceLanceSkill(player));
        skillDatabase.put(9, new FireFistSkill(player));
        skillDatabase.put(10, new VineWhipSkill(player));

        int slotIdx = 0;
        for (ActiveSkill skill : skillDatabase.values()) {
            if (skill != null) {
                skill.learned = true;
                skill.isUnlocked = true;
                if (skill.rank < 1) skill.rank = 1;
                if (slotIdx < equippedSlots.length && equippedSlots[slotIdx] == null) {
                    equippedSlots[slotIdx] = skill;
                    slotIdx++;
                }
            }
        }
    }

    public List<ActiveSkill> getSkillsByCategory(SkillCategory category) {
        List<ActiveSkill> list = new ArrayList<>();
        for (ActiveSkill skill : skillDatabase.values()) {
            if (skill != null && skill.category == category) {
                list.add(skill);
            }
        }
        return list;
    }

    public List<ActiveSkill> getLearnedSkillsByCategory(SkillCategory category) {
        List<ActiveSkill> list = new ArrayList<>();
        for (ActiveSkill skill : skillDatabase.values()) {
            if (skill != null && skill.learned && skill.category == category) {
                list.add(skill);
            }
        }
        return list;
    }

    public boolean learnSkill(int skillId) {
        ActiveSkill skill = skillDatabase.get(skillId);
        if (skill == null || skill.learned) return false;
        skill.learned = true;
        return true;
    }

    public void syncAllSkills() {
        for (ActiveSkill skill : skillDatabase.values()) {
            if (skill != null) {
                skill.syncSkillToState(player);
            }
        }
    }

    public boolean isSoulReleaseUnlocked() {
        ActiveSkill sr = skillDatabase.get(5);
        return sr != null && sr.isUnlocked;
    }

    public boolean unlockOrUpgradeSkill(int skillId) {
        if (skillId != 5 && !isSoulReleaseUnlocked()) return false;
        ActiveSkill skill = skillDatabase.get(skillId);
        if (skill == null || player == null || !skill.learned) return false;

        int cost = skill.getRequiredSkillPoints();

        if (!skill.isUnlocked) {
            if (player.stats.activeSkillPoints < cost) return false;

            player.stats.activeSkillPoints -= cost;
            skill.isUnlocked = true;
            skill.rank = 1;
            skill.syncSkillToState(player);

            for (int i = 0; i < equippedSlots.length; i++) {
                if (equippedSlots[i] == null) {
                    equippedSlots[i] = skill;
                    break;
                }
            }
            return true;
        }

        if (skill.rank < skill.maxRank) {
            if (player.stats.activeSkillPoints < cost) return false;

            player.stats.activeSkillPoints -= cost;
            skill.rank++;
            skill.syncSkillToState(player);
            return true;
        }

        return false;
    }

    public void equipToSlot(int slotIndex, int skillId) {
        ActiveSkill skill = skillDatabase.get(skillId);
        if (skill != null && skill.isUnlocked && slotIndex >= 0 && slotIndex < equippedSlots.length) {
            for (int i = 0; i < equippedSlots.length; i++) {
                if (equippedSlots[i] == skill) {
                    equippedSlots[i] = null;
                }
            }
            equippedSlots[slotIndex] = skill;
            skill.syncSkillToState(player);
        }
    }

    public boolean isSlotKeyPressed(int slotIndex) {
        if (player == null || player.gp == null || player.gp.keyHandler == null) return false;
        return switch (slotIndex) {
            case 0 -> player.gp.keyHandler.Skillno1;
            case 1 -> player.gp.keyHandler.Skillno2;
            case 2 -> player.gp.keyHandler.Skillno3;
            case 3 -> player.gp.keyHandler.Skillno4;
            case 4 -> player.gp.keyHandler.Skillno5;
            case 5 -> player.gp.keyHandler.Skillno6;
            case 6 -> player.gp.keyHandler.Skillno7;
            case 7 -> player.gp.keyHandler.Skillno8;
            default -> false;
        };
    }

    public void clearSlotKey(int slotIndex) {
        if (player == null || player.gp == null || player.gp.keyHandler == null) return;
        switch (slotIndex) {
            case 0 -> player.gp.keyHandler.Skillno1 = false;
            case 1 -> player.gp.keyHandler.Skillno2 = false;
            case 2 -> player.gp.keyHandler.Skillno3 = false;
            case 3 -> player.gp.keyHandler.Skillno4 = false;
            case 4 -> player.gp.keyHandler.Skillno5 = false;
            case 5 -> player.gp.keyHandler.Skillno6 = false;
            case 6 -> player.gp.keyHandler.Skillno7 = false;
            case 7 -> player.gp.keyHandler.Skillno8 = false;
        }
    }

    public void update() {
        for (ActiveSkill skill : skillDatabase.values()) {
            skill.update();
        }
        if (player.gp.keyHandler.Skillno1 && equippedSlots[0] != null) equippedSlots[0].activate(player);
        if (player.gp.keyHandler.Skillno2 && equippedSlots[1] != null) equippedSlots[1].activate(player);
        if (player.gp.keyHandler.Skillno3 && equippedSlots[2] != null) equippedSlots[2].activate(player);
        if (player.gp.keyHandler.Skillno4 && equippedSlots[3] != null) equippedSlots[3].activate(player);
        if (player.gp.keyHandler.Skillno5 && equippedSlots[4] != null) equippedSlots[4].activate(player);
        if (player.gp.keyHandler.Skillno6 && equippedSlots[5] != null) equippedSlots[5].activate(player);
        if (player.gp.keyHandler.Skillno7 && equippedSlots[6] != null) equippedSlots[6].activate(player);
        if (player.gp.keyHandler.Skillno8 && equippedSlots[7] != null) equippedSlots[7].activate(player);
    }
}
