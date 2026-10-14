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
    Entity attacker, enemy;


    public static int dmgCalFunc(Entity attacker , Entity enemy) {
        double randomSpread = 0.95 + (Math.random() * (1.05 - 0.95));
        double critmod = 1;
        int attackerbasedamage = attacker.stats.basedamage;
        int equipmentbonus = 0;
        double defmod = enemy.stats.defmod;
        double atkstatemul = attacker.currentstate.dmgmulti;
        if (attacker instanceof Playertest) {
            if (((Playertest) attacker).inventory.currentWeapon != null)
                equipmentbonus = ((Playertest) attacker).inventory.currentWeapon.finalatkBonus;
        }
        int totalbasedmg = attackerbasedamage + equipmentbonus;
        return (int) (totalbasedmg * atkstatemul * defmod * critmod * randomSpread);
    }

}
