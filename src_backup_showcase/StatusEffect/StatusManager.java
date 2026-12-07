package StatusEffect;

import java.awt.Graphics;

import entities.Entity;
import entities.GetImageClass;

public class StatusManager {
    public Entity owner;
    public int reactionCooldown = 0;

    public StunStatus stun;
    public NatureStatus nature;
    public PoisonStatus poison;
    public BurnStatus burn;
    public FrozenStatus frozen;
    public HealStatus heal;
    public ShieldStatus shield;
    public BuffStatus buff;
    public CurseStatus curse;
    public JudgmentStatus judgment;
    public CharmStatus charm;
    public SleepStatus sleep;
    public DebuffStatus debuff;

    public StatusEffect[] allStatuses;

    public StatusManager(Entity owner) {
        this.owner = owner;
        loadStatus();
    }

    /**
     * Khởi tạo toàn bộ 13 trạng thái cho owner và nạp ảnh static từ GetImageClass.
     */
    public void loadStatus() {
        GetImageClass loader = new GetImageClass();

        stun = new StunStatus(owner);
        stun.frames = loader.loadStatusStun();

        nature = new NatureStatus(owner);
        nature.frames = loader.loadStatusNature();

        poison = new PoisonStatus(owner);
        poison.frames = loader.loadStatusPoison();

        burn = new BurnStatus(owner);
        burn.frames = loader.loadStatusBurn();

        frozen = new FrozenStatus(owner);
        frozen.frames = loader.loadStatusFrozen();

        heal = new HealStatus(owner);
        heal.frames = loader.loadStatusHeal();

        shield = new ShieldStatus(owner);
        shield.frames = loader.loadStatusShield();

        buff = new BuffStatus(owner);
        buff.frames = loader.loadStatusBuff();

        curse = new CurseStatus(owner);
        curse.frames = loader.loadStatusCurse();

        judgment = new JudgmentStatus(owner);
        judgment.frames = loader.loadStatusJudgment();

        charm = new CharmStatus(owner);
        charm.frames = loader.loadStatusCharm();

        sleep = new SleepStatus(owner);
        sleep.frames = loader.loadStatusSleep();

        debuff = new DebuffStatus(owner);
        debuff.frames = loader.loadStatusDebuff();

        allStatuses = new StatusEffect[] {
            stun, nature, poison, burn, frozen, heal, shield, buff, curse, judgment, charm, sleep, debuff
        };
    }

    public void trigger(StatusEffect effect) {
        if (effect == null) return;
        if (effect.owner == null) {
            effect.owner = this.owner;
        }
        effect.trigger(this.owner);
        StatusReaction.onStatusApplied(this, effect, effect.source);
    }

    public void trigger(StatusEffect effect, int durationTicks) {
        if (effect == null) return;
        effect.activate(null, this.owner, durationTicks);
        StatusReaction.onStatusApplied(this, effect, effect.source);
    }

    public void trigger(StatusEffect effect, Entity source, int durationTicks) {
        if (effect == null) return;
        effect.activate(source, this.owner, durationTicks);
        StatusReaction.onStatusApplied(this, effect, source);
    }

    public void reapplyActiveStatModifiers() {
        if (allStatuses == null) return;
        for (StatusEffect se : allStatuses) {
            if (se != null && se.active) {
                se.reapplyStatModifiers();
            }
        }
    }

    public void update() {
        if (reactionCooldown > 0) {
            reactionCooldown--;
        }
        if (allStatuses == null) return;
        for (StatusEffect se : allStatuses) {
            if (se != null && se.active) {
                se.update();
            }
        }
    }

    public void draw(Graphics g) {
        if (g == null || allStatuses == null) return;
        for (StatusEffect se : allStatuses) {
            if (se != null && se.active) {
                se.draw(g);
            }
        }
    }

    public void clearAll() {
        if (allStatuses == null) return;
        for (StatusEffect se : allStatuses) {
            if (se != null && se.active) {
                se.deactivate();
            }
        }
    }
}
