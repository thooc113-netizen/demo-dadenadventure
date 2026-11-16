package entities;

import GameStates.PlayState;

/** One accepted hit -> apply damage -> notify passives -> show feedback. */
public final class Combat {
    private Combat() {}

    public static DamageCal.HitResult strike(Entity attacker, Entity target, DamageCal.Attack attack) {
        if (attacker == null || !attacker.isAlive() || target == null || target == attacker
                || !target.canReceiveDamage() || target instanceof DropItem) return DamageCal.HitResult.NONE;
        DamageCal.HitResult hit = DamageCal.calculate(attack, target.stats, Math::random);
        if (!hit.accepted()) return hit;
        target.takeDamage(hit.total(), attacker, true, true);
        if (attacker instanceof Playertest player && player.isAlive())
            player.psmng.notifyOnHitEnemy(target, hit.total(), hit.critical());
        if (attacker.gp != null && attacker.gp.smg.currentstate instanceof PlayState ps) {
            ps.dmgtext.add(new DamageText(target.x, target.y - 100, hit.total(), hit.critical(), hit.blocked(), attacker.gp));
            if (hit.critical()) attacker.gp.playSound(SoundURL.CRIT_HIT);
            if (hit.blocked()) attacker.gp.playSound(SoundURL.SHIELD_BLOCK);
            if (attacker instanceof Playertest) ps.triggerHitstop(hit.critical() ? 3 : 2, hit.critical());
        }
        return hit;
    }
}
