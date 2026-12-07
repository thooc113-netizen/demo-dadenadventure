package Skill;
import java.awt.image.BufferedImage;
import java.io.InputStream;

import javax.imageio.ImageIO;

import entities.Entity;
import entities.GetImageClass;
import entities.Playertest;

public abstract class KeyStone extends PassiveNode {
    public static GetImageClass imageloader = new GetImageClass();
    public int cooldowntime = 0;
    public int activetime = 0;
    public boolean active = false;
    public int activeduration;
    public int cooldownduration;
    public BufferedImage icon;
    protected void loadIconById(int id) {
        String file = switch (id) {
            case 20  -> "01_Arcane_Spellweaver.png";
            case 36  -> "02_Blood_Frenzy.png";
            case 58  -> "03_Emergency_Aegis.png";
            case 86  -> "04_Crimson_Executioner.png";
            case 87  -> "05_Tempest_Rhythm.png";
            case 114 -> "06_Soul_Overdrive.png";
            case 120 -> "07_Abyssal_Soul_Pact.png";
            case 131 -> "08_Phantom_Step.png";
            case 139 -> "09_Ironclad_Retribution.png";
            default  -> null;
        };
        if (file == null) return;
        try (InputStream is = getClass().getResourceAsStream("/Inventory/Keystone_Icons/" + file)) {
            if (is != null) this.icon = ImageIO.read(is);
        } catch (Exception ignored) {}
    }

    public KeyStone(Playertest p, int id, String name, String description, int[] parentIds, int drawX, int drawY, int activeTicks, int cooldownTicks) {
        super(p, id, name, description, NodeType.KEYSTONE, parentIds, drawX, drawY);
        this.activeduration = activeTicks;
        this.cooldownduration = cooldownTicks;
        loadIconById(id);
    }

    public boolean canTrigger() {
        return this.unlocked && !this.active && this.cooldowntime <= 0 && p != null && p.stats != null;
    }

    public void trigger() {
        if (!canTrigger()) return;
        this.active = true;
        this.activetime = this.activeduration;

        this.cooldowntime = cooldownduration;

        onActivate();
        if (p != null && p.stats != null) {
            p.stats.updatePlayerStats(p);
        }
    }

    public void updateKeyStone() {
        if (!this.unlocked || p == null || p.stats == null) return;

        if (this.activetime > 0) {
            this.active = true;
            this.activetime--;
            onActiveTick();

            if (this.activetime == 0) {
                this.active = false;
                onDeactivate();
                if (p != null && p.gp != null) {
                    p.gp.playSound(entities.SoundURL.KEYSTONE_EXPIRE);
                }
                p.stats.updatePlayerStats(p);
            }
        } else {
            this.active = false;
            if (this.cooldowntime > 0) {
                this.cooldowntime--;
            }
        }

        if (canTrigger() && checkTriggerCondition()) {
            trigger();
        }
        if(active) whileTriggeringUpdate();
    }
    public void whileTriggeringUpdate(){
    }

    @Override
    public void boost() {
        if (!this.unlocked || p == null || p.stats == null || !this.active) return;
        super.boost();
        applyActiveBoost();
    }

    protected boolean checkTriggerCondition() { return false; }
    protected void onActivate() {}
    protected void onActiveTick() {}
    protected void onDeactivate() {}
    protected void applyActiveBoost() {}

    public void onHitEnemy(Entity target, int damageDealt, boolean isCrit) {}
    public void damageTriggerChecker(Entity attacker, int incomingDmg) {}
}
