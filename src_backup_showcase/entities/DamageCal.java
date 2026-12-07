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

public class DamageCal {
    public static boolean lastHitCrit = false;
    public static boolean lastHitBlocked = false;
    public static String lastReaction = null;

    public static int dmgCalFunc(Entity attacker, Entity enemy) {
        lastHitCrit = false;
        lastHitBlocked = false;
        lastReaction = null;

        if (attacker == null || enemy == null)
        return 0;

        double randomSpread = 0.95 + (Math.random() * 0.10);

        int attackerBaseDamage = attacker.stats.basedamage;
        double rawDamage = attackerBaseDamage * attacker.currentstate.dmgmulti;

        double critMultiplier = 1.0;
        if (Math.random() < attacker.stats.critRate) {
            lastHitCrit = true;
            critMultiplier = attacker.stats.critSeverity;
        }

        double unmitigatedDamage = rawDamage * critMultiplier * randomSpread;

        int reducedByPercent = (int) Math.round(enemy.stats.defense * (1.0 - attacker.stats.armorPenPercent));
        int effectiveDefense = Math.max(0, reducedByPercent - attacker.stats.armorPen);

        double armorMultiplier = (100.0 / (100.0 + effectiveDefense)) * enemy.stats.defmod;
        double mitigatedDamage = unmitigatedDamage * armorMultiplier;

        if (Math.random() < enemy.stats.blockRate) {
            lastHitBlocked = true;
            double blockReduction = Math.min(0.65, Math.max(0.0, enemy.stats.blockSeverity));
            mitigatedDamage *= (1.0 - blockReduction);
        }

        if (enemy.statusmng != null) {
            if (enemy.statusmng.frozen != null && enemy.statusmng.frozen.active
            && attacker.currentstate != null && attacker.currentstate.dmgmulti >= 1.3) {
                mitigatedDamage *= 1.60;
                unmitigatedDamage *= 1.60;
                lastReaction = StatusEffect.StatusReaction.REACTION_SHATTER;
            } else if ((enemy.statusmng.sleep != null && enemy.statusmng.sleep.active)
            || (enemy.statusmng.charm != null && enemy.statusmng.charm.active)) {
                mitigatedDamage *= 2.00;
                unmitigatedDamage *= 2.00;
                lastReaction = StatusEffect.StatusReaction.REACTION_NIGHTMARE;
            }
        }

        if (enemy.stats.energyshield > 0) {
            int shieldDmg = Math.max(1, (int) Math.round(unmitigatedDamage));
            if (shieldDmg <= enemy.stats.energyshield) {
                return shieldDmg;
            }
            double overflowRatio = (unmitigatedDamage - enemy.stats.energyshield) / Math.max(1.0, unmitigatedDamage);
            int hpDmg = Math.max(1, (int) Math.round(mitigatedDamage * overflowRatio));
            return enemy.stats.energyshield + hpDmg;
        }

        int finalDamage = (int) Math.round(mitigatedDamage);
        return Math.max(1, finalDamage);
    }
}
