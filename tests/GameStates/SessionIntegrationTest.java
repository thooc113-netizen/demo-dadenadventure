package GameStates;

import main.gamepanel;
import entities.*;
import items.Equipment;
import items.ItemRegistry;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;

/** Run with -Djava.awt.headless=true; no audio device or test dependency needed. */
public final class SessionIntegrationTest {
    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    private static void key(gamepanel gp, int code) {
        gp.keyHandler.keyPressed(new KeyEvent(gp, KeyEvent.KEY_PRESSED, 0, 0, code, KeyEvent.CHAR_UNDEFINED));
        gp.keyHandler.keyReleased(new KeyEvent(gp, KeyEvent.KEY_RELEASED, 0, 0, code, KeyEvent.CHAR_UNDEFINED));
        gp.update();
    }
    public static void main(String[] args) throws Exception {
        System.clearProperty("daden.debugLoadout");
        gamepanel gp = new gamepanel(false);
        gp.setSize(1280, 720);
        StateManager sm = gp.smg;
        gp.update();
        check(sm.currentstate == sm.menuState && !sm.canResume(), "initial menu");
        key(gp, KeyEvent.VK_ENTER);
        check(sm.currentstate == sm.playstate && sm.canResume(), "PLAY starts session");
        PlayState ps = (PlayState) sm.playstate;
        check(ps.player.stats.hp == ps.player.stats.basemaxhp, "full HP");
        check(ps.player.inventory.coin == 0 && ps.player.inventory.currentWeapon.level == 1, "normal loadout");
        Playertest original = ps.player;
        key(gp, KeyEvent.VK_ESCAPE);
        check(sm.currentstate == sm.menuState, "pause");
        key(gp, KeyEvent.VK_ESCAPE);
        check(((PlayState) sm.playstate).player == original && sm.currentstate == ps, "resume keeps session");

        Equipment gear = (Equipment) ItemRegistry.createItem(9, 3);
        gear.upgradelevel = 2;
        gear.directExtraStaminaRegen = 1.25;
        gear.calculateStats();
        float roll = gear.substats.isEmpty() ? 0 : gear.substats.get(0).baseRollValue;
        ps.player.inventory.currentWeapon = gear;
        ps.player.inventory.coin = 77;
        ps.player.stats.activeSkillPoints = 5;
        ps.player.smng.unlockOrUpgradeSkill(1);
        ps.player.stats.updatePlayerStats(ps.player);
        ps.player.stats.hp = ps.player.stats.basemaxhp;
        int damage = ps.player.stats.basedamage;
        ps.player.stats.basedamage += 500; // Simulate a temporary combat buff.
        sm.activateCheckpoint("Before encounter", 800, 1120, fresh -> {
            fresh.enemyList.clear();
            Rat target = new Rat(gp, 2000, 800, 200, 200, 1);
            fresh.enemyList.add(target);
            fresh.setCompletionTargets("Checkpoint encounter", java.util.List.of(target));
        });
        for (int i = 0; i < 3; i++) {
            ps = (PlayState) sm.playstate;
            ps.player.inventory.coin = 999;
            ps.player.inventory.currentWeapon.upgradelevel = 10;
            ps.timestop = true;
            ps.hitstopFrames = 12;
            ps.player.stats.hp = 0;
            gp.update();
            check(sm.currentstate instanceof ResultState r && !r.isVictory(), "death overrides timestop");
            key(gp, KeyEvent.VK_ENTER);
            ps = (PlayState) sm.playstate;
            check(ps.player != original && ps.player.soul.owner == ps.player, "fresh player and soul");
            check(Enemy.p == ps.player && NPC.Npc.p == ps.player, "enemy/NPC reference");
            check(ps.player.inventory.coin == 77 && ps.player.inventory.currentWeapon.upgradelevel == 2, "rollback loot/upgrade");
            check(ps.player.inventory.currentWeapon.directExtraStaminaRegen == 1.25, "exact gear copy");
            check(ps.player.inventory.currentWeapon.substats.isEmpty() || ps.player.inventory.currentWeapon.substats.get(0).baseRollValue == roll, "no reroll");
            check(ps.player.stats.basedamage == damage && ps.player.smng.equippedSlots[0].isUnlocked, "permanent stats and skills restored without temporary buff");
            check(ps.player.x == 800 && !ps.timestop && ps.projectiles.isEmpty() && ps.hitstopFrames == 0, "runtime reset");
            for (GameState panel : new GameState[]{sm.inventoryState, sm.blacksmithstate, sm.jeweryState}) {
                var field = panel.getClass().getDeclaredField("player");
                field.setAccessible(true);
                check(field.get(panel) == ps.player, "panel uses new player");
            }
            sm.changeState(sm.blacksmithstate);
            key(gp, KeyEvent.VK_ESCAPE);
            check(sm.currentstate == ps, "NPC close after retry");
            sm.changeState(sm.inventoryState);
            key(gp, KeyEvent.VK_B);
            check(sm.currentstate == ps, "inventory close after retry");
        }
        ps.enemyList.add(new Currency(gp, 1000, 800, 16, 14, Currency.currencytype.gold));
        ps.enemyList.get(0).active = false;
        gp.update();
        check(sm.currentstate instanceof ResultState r && r.isVictory(), "loot does not block victory");
        BufferedImage canvas = new BufferedImage(1280, 720, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = canvas.createGraphics();
        sm.draw(g);
        g.dispose();
        key(gp, KeyEvent.VK_ENTER);
        ps = (PlayState) sm.playstate;
        check(ps.player.inventory.coin == 0 && ps.player.x == 400, "new game clears checkpoint progression");
        ps.player.stats.hp = 0;
        sm.completeLevel();
        check(sm.currentstate instanceof ResultState r && !r.isVictory(), "death wins tie");
        CombatIntegrationTest.run(gp);
        String previews = System.getProperty("daden.previewDir");
        if (previews != null) ScreenPreview.run(gp, java.nio.file.Path.of(previews));
        sm.spotifyState.mp3Player.stop();
        System.out.println("PASS: session, checkpoint x3, exact gear, references, input, outcome, render");
    }
}
