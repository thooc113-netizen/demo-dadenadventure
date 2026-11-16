package GameStates;

import entities.*;
import Skill.ActiveSkill;
import states.*;
import main.gamepanel;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

/** Behavior tests for B's combat contract, using A's real session and assets. */
public final class CombatIntegrationTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
    private static final class Fighter extends Entity {
        Fighter(gamepanel gp) {
            super(gp, 1000, 1100, 60, 80);
            BufferedImage[] frames = {new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB)};
            idlestate = new IdleState(this, frames);
            hitstate = new HitState(this, frames);
            deadstate = new DeadState(this, frames);
            changeState(idlestate);
            stats.energyshield = 0;
            stats.hp = 1000;
            syncCollisionBox();
        }
    }
    public static void run(gamepanel gp) {
        EntityStats defense = new EntityStats();
        defense.energyshield = 40;
        defense.defense = 100;
        defense.blockRate = 0;
        DamageCal.Attack attack = new DamageCal.Attack(100, 0, 2, 0, 0);
        DamageCal.HitResult overflow = DamageCal.calculate(attack, defense, () -> 0.5);
        check(overflow.shieldDamage() == 40 && overflow.hpDamage() == 30, "shield absorbs raw; armor reduces overflow");
        defense.energyshield = 150;
        check(DamageCal.calculate(attack, defense, () -> 0.5).total() == 100, "shield-only hit");
        defense.energyshield = 0;
        defense.defense = 0;
        defense.blockRate = 1;
        defense.blockSeverity = 0.5;
        DamageCal.HitResult critBlock = DamageCal.calculate(new DamageCal.Attack(100, 1, 2, 0, 0), defense, () -> 0.5);
        check(critBlock.total() == 100 && critBlock.critical() && critBlock.blocked(), "deterministic crit and block");
        check(!overflow.critical() && !overflow.blocked(), "later hits cannot mutate earlier results");

        gp.smg.newGame();
        PlayState ps = (PlayState) gp.smg.playstate;
        Playertest player = ps.player;
        Fighter enemy = new Fighter(gp);
        player.stats.energyshield = 0;
        player.stats.hp = 100;
        player.stats.basemaxhp = 100;
        Skill.KeyStone phantom = (Skill.KeyStone) player.psmng.nodes[131];
        phantom.unlocked = true;
        player.stats.hp = 80;
        phantom.damageTriggerChecker(enemy, 30);
        check(!phantom.active, "incoming passive reads remaining HP without subtracting damage twice");
        phantom.unlocked = false;
        player.stats.hp = 100;
        int durability = player.inventory.currentWeapon.Durability;
        check(player.tryChangeState(player.backdodgestate), "dodge starts");
        check(player.stats.stamina == player.stats.basestamina - 15, "dodge charged once");
        check(!Combat.strike(enemy, player, attack).accepted(), "dodge avoids damage");
        check(player.stats.hp == 100 && player.inventory.currentWeapon.Durability == durability, "avoided hit has no HP or durability effects");
        player.changeState(player.idlestate);
        check(player.dodgeInvulnerabilityTicks == 0, "leaving dodge clears its immunity");
        player.takeDamage(20, enemy, false, false);
        check(player.stats.hp == 80, "accepted damage");
        player.takeDamage(20, enemy, false, false);
        check(player.stats.hp == 80, "hurt grace blocks a second source");
        check(player.inventory.currentWeapon.Durability == durability - 1, "ignored hit does not wear gear");
        player.invinciblecounter = 0;
        player.takeDamage(5000, null, false, false);
        check(player.stats.hp == 0 && player.currentstate == player.deadstate, "lethal/environmental damage clamps HP");
        check(!player.tryChangeState(player.idlestate), "death is terminal");
        check(!player.smng.skillDatabase.get(1).tryActivate(player), "dead player cannot cast");
        double deadEnergy = player.stats.soulEnergy;
        player.soul.onAbsorbFragment(30);
        check(player.stats.soulEnergy == deadEnergy, "dead player cannot absorb Soul");

        gp.smg.newGame();
        ps = (PlayState) gp.smg.playstate;
        player = ps.player;
        player.changeState(player.idlestate);
        ActiveSkill skill = player.smng.skillDatabase.get(1);
        check(skill.isUnlocked && player.smng.equippedSlots[0] == skill, "starter skill equipped on U");
        player.stats.stamina = skill.syncedStaminaCost - 1;
        double soul = player.stats.soulEnergy;
        check(!skill.tryActivate(player) && player.stats.soulEnergy == soul && skill.cooldownTimer == 0, "insufficient stamina is atomic");
        player.stats.stamina = 100;
        player.stats.soulEnergy = 0;
        check(!skill.tryActivate(player) && player.stats.stamina == 100, "insufficient Soul is atomic");
        player.soul.restoreEnergy(30);
        check(player.stats.soulEnergy == 30, "energy can recover from zero");
        check(skill.tryActivate(player), "valid cast");
        check(player.stats.stamina == 100 - skill.syncedStaminaCost && player.stats.soulEnergy == 30 - skill.syncedSoulCost, "one resource charge per cast");
        double energyAfterCast = player.stats.soulEnergy;
        check(!skill.tryActivate(player) && player.stats.soulEnergy == energyAfterCast, "busy cast cannot restart");
        for (int i = 0; i < 150 && player.currentstate == player.darkblist; i++) player.currentstate.update();
        check(ps.projectiles.size() == 1 && player.stats.soulEnergy == energyAfterCast, "one projectile, no second Soul payment in animation");
        Projectile projectile = ps.projectiles.get(0);
        double frozenDamage = projectile.attack().damage();
        player.stats.basedamage += 500;
        player.idlestate.dmgmulti = 20;
        check(projectile.attack().damage() == frozenDamage, "projectile snapshot survives owner stat/action changes");

        player.stats.stamina = 100;
        check(player.tryChangeState(player.atkno1state), "attack starts");
        player.hitlist.add(enemy);
        int stamina = player.stats.stamina;
        check(!player.tryChangeState(player.atkno1state), "same state cannot restart");
        check(player.stats.stamina == stamina && player.hitlist.contains(enemy), "rejected transition keeps cost and hit list");
        player.stats.stamina = 0;
        player.changeState(player.atkno2state);
        check(player.currentstate == player.idlestate && player.stats.stamina == 0, "exhausted combo recovers without negative stamina");
        player.soul.update();
        check(player.stats.soulEnergy == energyAfterCast, "no passive drain");
        player.SoulReleased = false;
        check(player.tryChangeState(player.soulrelease), "Soul release starts");
        for (int i = 0; i < 30; i++) player.currentstate.update();
        check(player.SoulReleased && player.stats.soulEnergy == energyAfterCast && !ps.timestop,
                "brief Soul release preserves energy and clears time stop");
        int cooldown = skill.cooldownTimer;
        gp.smg.changeState(gp.smg.menuState);
        gp.update();
        check(skill.cooldownTimer == cooldown, "pause freezes cooldown");
        gp.smg.resume();

        // Verify actual PlayState hit-list routing across repeated collision ticks.
        gp.smg.newGame();
        ps = (PlayState) gp.smg.playstate;
        player = ps.player;
        enemy = new Fighter(gp);
        ps.enemyList.clear();
        ps.enemyList.add(enemy);
        player.changeState(player.atkno1state);
        player.currentstate.hitbox = new Rectangle(enemy.collisionbox);
        ps.update();
        int afterHit = enemy.stats.hp;
        ps.hitstopFrames = 0;
        player.currentstate.hitbox = new Rectangle(enemy.collisionbox);
        ps.update();
        check(enemy.stats.hp == afterHit && player.hitlist.contains(enemy), "one melee hit per target per attack");

        Bat bat = new Bat(gp, 1000, 500, 80, 55, 1);
        bat.takeDamage(100000, player, false, false);
        for (int i = 0; i < 300 && bat.active; i++) bat.update();
        check(!bat.active, "flying death sequence completes under terminal-state guards");
        verifyBarrage(gp);
        System.out.println("PASS: damage/shield/crit/block, dodge, grace, death, atomic cast, Soul, projectile snapshot, hit routing, flying death");
    }
    public static void verifyBarrage(gamepanel gp) {
        PlayState ps = (PlayState) gp.smg.playstate;
        Playertest player = ps.player;
        player.changeState(player.idlestate);
        player.SoulReleased = true;
        player.stats.soulEnergy = 30;
        ps.enemyList.clear();
        gp.keyHandler.soulbarret = true;
        player.soul.updateCheckUsingSkill();
        check(player.stats.soulEnergy == 30, "barrage without target spends nothing");
        Fighter target = new Fighter(gp);
        target.centerX = 1000;
        target.centerY = 1000;
        player.soul.x = 1000;
        player.soul.y = 1000;
        ps.enemyList.add(target);
        gp.keyHandler.soulbarret = true;
        player.soul.updateCheckUsingSkill();
        check(player.stats.soulEnergy == 0, "barrage charges exactly 30 Soul");
        int before = ps.particlelist.size();
        for (int i = 0; i < 20; i++) player.soul.update();
        int volley = ps.particlelist.size() - before;
        check(volley > 0 && volley <= 48, "barrage fires even when payment uses last Soul; volley is bounded");
        player.stats.soulEnergy = 30;
        for (int i = 0; i < 110; i++) player.soul.update();
        gp.keyHandler.soulbarret = true;
        player.soul.updateCheckUsingSkill();
        check(player.stats.soulEnergy == 30, "barrage cooldown blocks repeat without charging");
    }
    public static void main(String[] args) {
        gamepanel gp = new gamepanel(false);
        gp.setSize(1280, 720);
        gp.smg.newGame();
        verifyBarrage(gp);
        System.out.println("PASS: barrage no-target, last-energy cast, bounded volley and cooldown");
    }

}
