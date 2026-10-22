package entities;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.lang.foreign.PaddingLayout;
import java.util.HashSet;

import GameStates.PlayState;
import main.*;
import states.*;
import tiles.TileManager;

public class EntityStats {
    // Các chỉ số gốc hiện có
    public int energyshield;
    public int maxenergyshield;
    public int level = 1;
    public int hitrange;
    public int basedamage;
    public int basemaxhp;
    public int hp;
    public int stamina;
    public int basestamina;
    public int invinciblecounter;
    public int flashcounter;
    public int staminarecoverspeed; // higher means slower
    public double defmod = 1.0;     // hệ số nhận sát thương cơ bản (0.0 -> 1.0)

    // Chỉ số Ngày 2: Nhóm Tấn Công (Offensive Stats)
    public double haste = 0.0;           // Tốc đánh cộng thêm (0.15 = +15% tốc đánh)
    public int armorPen = 0;             // Xuyên giáp phẳng
    public double critRate = 0.05;       // Tỷ lệ bạo kích mặc định 5% (0.0 -> 1.0)
    public double critSeverity = 1.50;   // Sát thương bạo kích mặc định 150%
    public double skillRecovery = 0.0;   // Giảm thời gian hồi chiêu (0.20 = -20% CD)
    public double controlPower = 0.0;    // Tăng thời gian gây hiệu ứng khống chế

    // Chỉ số Ngày 2: Nhóm Phòng Thủ (Defensive Stats)
    public int defense = 10;             // Giáp vật lý cơ bản
    public double hpRegen = 0.0;         // Máu hồi mỗi giây
    public int hpRegenTick = 0;          // Bộ đếm frame hồi máu (60 frames = 1 giây)
    public double blockRate = 0.05;      // Tỷ lệ đỡ đòn mặc định 5% (0.0 -> 1.0)
    public double blockSeverity = 0.40;  // Giảm 40% sát thương khi đỡ đòn thành công
    public double controlResist = 0.0;   // Kháng thời gian bị khống chế

    // Chỉ số Ngày 2: Nhóm Đặc Biệt (Utility Stats)
    public double mobility = 1.0;        // Hệ số tốc độ di chuyển (1.0 = 100%)
    public double expGain = 1.0;         // Hệ số nhận kinh nghiệm (1.0 = 100%)


    public void updateRegen() {
        if (hp > 0 && hp < basemaxhp && hpRegen > 0) {
            hpRegenTick++;
            if (hpRegenTick >= 60) {
                hp = Math.min(basemaxhp, hp + (int) Math.ceil(hpRegen));
                hpRegenTick = 0;
            }
        }
    }
}
