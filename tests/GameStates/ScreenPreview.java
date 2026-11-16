package GameStates;

import main.gamepanel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;

/** Offscreen review of real draw paths; not a substitute for native GUI playtesting. */
public final class ScreenPreview {
    public static void main(String[] args) throws Exception {
        gamepanel gp = new gamepanel(false);
        gp.setSize(1280, 720);
        run(gp, Path.of(args[0]));
    }
    public static void run(gamepanel gp, Path directory) throws Exception {
        Files.createDirectories(directory);
        if (!font.Fonts.hintBody(16).getFamily().contains("Lato")) throw new AssertionError("Bundled Lato font not loaded");
        if (!font.Fonts.body(16).getFamily().equals(font.Fonts.font1.getFamily())) throw new AssertionError("Legacy UI font is not restored");
        gp.smg.newGame();
        save(gp, gp.smg.menuState, directory.resolve("menu.png"));
        PlayState ps = (PlayState) gp.smg.playstate;
        ps.player.x = 1200;
        ps.player.y = 1159;
        ps.player.syncCollisionBox();
        ps.player.centerX = ps.player.collisionbox.x + ps.player.collisionbox.width / 2;
        ps.player.centerY = ps.player.collisionbox.y + ps.player.collisionbox.height / 2;
        ps.player.soul.update();
        gp.cameraX = 800;
        gp.cameraY = 600;
        ps.player.showCombatMessage("Not enough Soul - land sword hits to recover");
        save(gp, ps, directory.resolve("play.png"));
        save(gp, gp.smg.inventoryState, directory.resolve("inventory.png"));
        gp.smg.inventoryState.state = InventoryState.InventoryTabState.ACTIVE_SKILL;
        save(gp, gp.smg.inventoryState, directory.resolve("active-skills.png"));
        gp.smg.inventoryState.state = InventoryState.InventoryTabState.PASSIVE_SKILL;
        save(gp, gp.smg.inventoryState, directory.resolve("passive-skills.png"));
        save(gp, gp.smg.spotifyState, directory.resolve("music.png"));
        save(gp, gp.smg.blacksmithstate, directory.resolve("blacksmith.png"));
        save(gp, gp.smg.jeweryState, directory.resolve("jeweler.png"));
        save(gp, new ResultState(gp.smg, gp, true), directory.resolve("victory.png"));
        save(gp, new ResultState(gp.smg, gp, false), directory.resolve("defeat.png"));
        System.out.println("PASS: legacy UI fonts, Lato gameplay hints and 10 screen renders -> " + directory);
    }
    private static void save(gamepanel gp, GameState state, Path file) throws Exception {
        BufferedImage frame = new BufferedImage(1280, 720, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = frame.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        state.draw(g);
        g.dispose();
        ImageIO.write(frame, "png", file.toFile());
    }
}
