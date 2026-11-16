package entities;

import java.util.function.DoubleSupplier;

/** Pure calculation: no HP changes or shared result flags in the new combat path. */
public final class DamageCal {
    private DamageCal() {}
    public record Attack(double damage, double critRate, double critSeverity, double armorPenPercent, int armorPen) {
        public static Attack capture(Entity source, double multiplier) {
            EntityStats s = source.stats;
            return new Attack(Math.max(0, s.basedamage * multiplier), s.critRate, s.critSeverity, s.armorPenPercent, s.armorPen);
        }
        public Attack scaled(double multiplier) {
            return new Attack(damage * Math.max(0, multiplier), critRate, critSeverity, armorPenPercent, armorPen);
        }
    }
    public record HitResult(int shieldDamage, int hpDamage, boolean critical, boolean blocked) {
        public static final HitResult NONE = new HitResult(0, 0, false, false);
        public int total() { return shieldDamage + hpDamage; }
        public boolean accepted() { return total() > 0; }
    }
    public static HitResult calculate(Attack attack, EntityStats defender, DoubleSupplier random) {
        if (attack.damage() <= 0) return HitResult.NONE;
        double spread = 0.95 + random.getAsDouble() * 0.10;
        boolean crit = random.getAsDouble() < Math.clamp(attack.critRate(), 0, 1);
        double raw = attack.damage() * spread * (crit ? Math.max(1, attack.critSeverity()) : 1);
        int defense = Math.max(0, (int) Math.round(defender.defense * (1 - Math.clamp(attack.armorPenPercent(), 0, 1))) - Math.max(0, attack.armorPen()));
        double mitigation = 100.0 / (100 + defense) * Math.max(0, defender.defmod);
        boolean blocked = random.getAsDouble() < Math.clamp(defender.blockRate, 0, 1);
        if (blocked) mitigation *= 1 - Math.clamp(defender.blockSeverity, 0, 0.65);
        // Existing policy: shield absorbs raw damage; armor and block reduce HP overflow.
        int shield = Math.min(Math.max(0, defender.energyshield), Math.max(1, (int) Math.round(raw)));
        double overflow = Math.max(0, raw - Math.max(0, defender.energyshield));
        int hp = overflow > 0 ? Math.max(1, (int) Math.round(overflow * mitigation)) : 0;
        return new HitResult(shield, hp, crit, blocked && hp > 0);
    }
    /** Compatibility for external/older callers; gameplay uses immutable HitResult. */
    @Deprecated public static boolean lastHitCrit, lastHitBlocked;
    @Deprecated public static int dmgCalFunc(Entity attacker, Entity target) {
        HitResult hit = attacker == null || target == null ? HitResult.NONE
                : calculate(Attack.capture(attacker, attacker.currentstate == null ? 1 : attacker.currentstate.dmgmulti), target.stats, Math::random);
        lastHitCrit = hit.critical(); lastHitBlocked = hit.blocked();
        return hit.total();
    }
}
