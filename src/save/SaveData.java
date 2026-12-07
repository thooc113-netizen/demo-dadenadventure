package save;

import java.io.Serializable;
import java.util.*;

/**
 * SaveData đóng vai trò là "hộp chứa dữ liệu thuần" (chỉ gồm số, chữ, danh sách).
 * Tuyệt đối KHÔNG bỏ BufferedImage, gamepanel hay Clip âm thanh vào đây.
 */
public class SaveData implements Serializable {
    private static final long serialVersionUID = 1L;

    public String currentMap = "SunsetValleyMap";
    public int respawnX = 400;
    public int respawnY = 1120;

    public int level = 1;
    public int exp = 0;
    public int activeSkillPoints = 0;
    public int passiveSkillPoints = 0;
    public int hp = 120;
    public int stamina = 100;
    public double soulEnergy = 100.0;

    public int coin = 0;
    public int gem = 0;

    public List<SavedItem> bagItems = new ArrayList<>();

    public Map<String, SavedItem> equipped = new HashMap<>();

    public List<Integer> unlockedPassiveIds = new ArrayList<>();

    public List<Integer> learnedSkillIds = new ArrayList<>();

    public Map<Integer, Integer> unlockedSkillRanks = new HashMap<>();

    public int[] equippedSkillSlots = { -1, -1, -1, -1, -1, -1, -1, -1 };

    public boolean statueIntroSpoken = false;
    public boolean cooperUnlocked = false;

    /**
     * SavedItem: đại diện cho 1 món đồ dưới dạng dữ liệu thuần (thay cho Item/Equipment).
     * Cần có "implements Serializable" giống SaveData để ghi xuống file được.
     */
    public static class SavedItem implements Serializable {
        private static final long serialVersionUID = 1L;

        public int itemId;
        public int quantity = 1;
        public boolean isEquipment;

        public int level = 1;
        public int upgradelevel = 0;
        public int infuseCount = 0;
        public int durability = 100;
        public int maxDurability = 100;

        public int baseAtk, baseDef, baseHp;
        public double baseHaste, baseMobility, baseCritRate, baseBlockRate;
        public int extraEnergyShield, extraMana, extraSoulEnergy;
        public double extraCritSev, extraArmorPen, extraSkillRec, extraCtrlPow;
        public double extraHpRegen, extraStamRegen, extraBlockSev, extraCtrlRes, extraExpGain;

        public boolean[] slotUnlocked = new boolean[5];
        public int[] socketedGemIds = { -1, -1, -1, -1, -1 };
    }
}
