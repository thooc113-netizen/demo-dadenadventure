package Skill;

import entities.Playertest;
import java.util.HashMap;

public class ActiveSkillManager {
    Playertest player;

    // TỪ ĐIỂN KỸ NĂNG: Chứa toàn bộ skill trong game (cả khóa lẫn mở)
    public HashMap<Integer, ActiveSkill> skillDatabase = new HashMap<>();

    // 3 Ô PHÍM TẮT: U, I, O
    public ActiveSkill[] equippedSlots = new ActiveSkill[3];

    public ActiveSkillManager(Playertest player) {
        this.player = player;
        initAllSkills();
    }

    private void initAllSkills() {
        skillDatabase.put(1, new DarkBlister(player));
        skillDatabase.put(2, new NecroBall(player));
    }

    public boolean unlockOrUpgradeSkill(int skillId) {
        ActiveSkill skill = skillDatabase.get(skillId);
        if (skill == null || player == null) return false;

        int cost = skill.getRequiredSkillPoints();

        // Trường hợp 1: Kỹ năng đang khóa -> Mở khóa (Unlock)
        if (!skill.isUnlocked) {
            if (player.stats.activeSkillPoints < cost) return false;

            player.stats.activeSkillPoints -= cost;
            skill.isUnlocked = true;
            skill.rank = 1;
            skill.syncSkillToState(player);

            // Tự động gắn vào ô trống đầu tiên nếu chưa có
            for (int i = 0; i < equippedSlots.length; i++) {
                if (equippedSlots[i] == null) {
                    equippedSlots[i] = skill;
                    break;
                }
            }
            return true;
        }

        // Trường hợp 2: Kỹ năng đã mở khóa -> Nâng cấp (Upgrade Rank)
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
            // Gỡ khỏi ô cũ nếu skill này đang nằm ở ô khác
            for (int i = 0; i < equippedSlots.length; i++) {
                if (equippedSlots[i] == skill) {
                    equippedSlots[i] = null;
                }
            }
            equippedSlots[slotIndex] = skill;
        }
    }

    public void update() {
        for (ActiveSkill skill : skillDatabase.values()) {
            skill.update();
        }
        if(player.gp.keyHandler.Skillno1){
            if(equippedSlots[0] != null)
            equippedSlots[0].activate(player);
        }
        if(player.gp.keyHandler.Skillno2){
            if(equippedSlots[1] != null)
            equippedSlots[1].activate(player);
        }
        if(player.gp.keyHandler.Skillno3){
            if(equippedSlots[2] != null)
            equippedSlots[2].activate(player);
        }
    }
}