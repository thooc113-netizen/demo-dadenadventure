package Skill;

import entities.Playertest;
import java.util.HashMap;

public class ActiveSkillManager {
    Playertest player;
    public HashMap<Integer, ActiveSkill> skillDatabase = new HashMap<>();
    public ActiveSkill[] equippedSlots = new ActiveSkill[3];

    public ActiveSkillManager(Playertest player) {
        this.player = player;
        initAllSkills();
        syncAllSkills();
    }

    private void initAllSkills() {
        skillDatabase.put(1, new DarkBlister(player));
        skillDatabase.put(2, new NecroBall(player));
    }

    public void syncAllSkills() {
        for (ActiveSkill skill : skillDatabase.values()) {
            if (skill != null) {
                skill.syncSkillToState(player);
            }
        }
    }

    public boolean unlockOrUpgradeSkill(int skillId) {
        ActiveSkill skill = skillDatabase.get(skillId);
        if (skill == null || player == null) return false;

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
        if (skill != null && skill.isUnlocked && slotIndex >= 0 && slotIndex < 3) {
            for (int i = 0; i < equippedSlots.length; i++) {
                if (equippedSlots[i] == skill) {
                    equippedSlots[i] = null;
                }
            }
            equippedSlots[slotIndex] = skill;
            skill.syncSkillToState(player);
        }
    }

    public void update() {
        for (ActiveSkill skill : skillDatabase.values()) {
            skill.update();
        }
        boolean[] requested = {player.gp.keyHandler.Skillno1, player.gp.keyHandler.Skillno2, player.gp.keyHandler.Skillno3};
        player.gp.keyHandler.Skillno1 = player.gp.keyHandler.Skillno2 = player.gp.keyHandler.Skillno3 = false;
        for (int i = 0; i < requested.length; i++) {
            if (!requested[i]) continue;
            if (equippedSlots[i] == null) player.showCombatMessage("No skill equipped in this slot");
            else equippedSlots[i].activate(player);
        }
    }
}
