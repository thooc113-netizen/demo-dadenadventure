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

    public static int dmgCalFunc(Entity attacker, Entity enemy) {
        lastHitCrit = false;
        lastHitBlocked = false;

        if (attacker == null || enemy == null)
            return 0;

        double randomSpread = 0.95 + (Math.random() * 0.10);

        int attackerBaseDamage = attacker.stats.basedamage;
        double rawDamage = (attackerBaseDamage) * attacker.currentstate.dmgmulti;

        int reducedByPercent = (int) Math.round(enemy.stats.defense * (1.0 - attacker.stats.armorPenPercent));
        int effectiveDefense = Math.max(0, reducedByPercent - attacker.stats.armorPen);

        double armorMultiplier = (100.0 / (100.0 + effectiveDefense)) * enemy.stats.defmod;
        double mitigatedDamage = rawDamage * armorMultiplier;

        if (Math.random() < attacker.stats.critRate) {
            lastHitCrit = true;
            mitigatedDamage *= attacker.stats.critSeverity;
        }

        if (Math.random() < enemy.stats.blockRate) {
            lastHitBlocked = true;
            double blockReduction = Math.min(0.85, Math.max(0.0, enemy.stats.blockSeverity));
            mitigatedDamage *= (1.0 - blockReduction);
        }

        int finalDamage = (int) Math.round(mitigatedDamage * randomSpread);
        
        return Math.max(1, finalDamage);
    }
}