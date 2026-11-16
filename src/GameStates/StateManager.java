package GameStates;

import main.gamepanel;
import entities.Enemy;
import entities.DropItemGenerate;
import NPC.Npc;
import java.awt.Graphics;
import java.util.function.Consumer;

public class StateManager {
    public GameState currentstate, previousstate, playstate;
    public InventoryState inventoryState;
    public SpotifyState spotifyState;
    public BlackSmithState blacksmithstate;
    public MenuState menuState;
    public JeweryState jeweryState;
    private final gamepanel gp;
    private PlayerCheckpoint checkpoint;
    private Consumer<PlayState> rebuildWorld;
    private String checkpointName = "Training camp";
    private boolean started, finished;

    public StateManager(gamepanel gp) {
        this.gp = gp;
        installSession();
        spotifyState = new SpotifyState(this, gp);
        menuState = new MenuState(this, gp);
        changeState(menuState);
    }

    private PlayState installSession() {
        if (spotifyState != null) spotifyState.mp3Player.stop();
        PlayState next = new PlayState(gp, this);
        playstate = next;
        Enemy.p = next.player;
        Npc.p = next.player;
        DropItemGenerate.setCurrentMap(next.currentmap);
        return next;
    }

    private void bindPanels() {
        inventoryState = new InventoryState(this, gp, ((PlayState) playstate).player);
        blacksmithstate = new BlackSmithState(this, gp);
        jeweryState = new JeweryState(this, gp);
    }

    private void resetView() {
        gp.keyHandler.reset();
        gp.mouseHandler.mouseClicked = false;
        gp.shaketimer = gp.cameraShakeX = gp.cameraShakeY = 0;
        gp.shakehorizontally = gp.shakevertically = false;
        PlayState ps = (PlayState) playstate;
        gp.cameraX = ps.player.x - gp.width / 2 + 80;
        gp.cameraY = ps.player.y - gp.height * 8 / 10 - 50;
    }

    public boolean canResume() { return started && !finished; }
    public String getCheckpointName() { return checkpointName; }

    public void newGame() {
        installSession();
        started = true;
        finished = false;
        bindPanels();
        resetView();
        changeState(playstate);
        activateCheckpoint("Training camp", ((PlayState) playstate).player.x,
                ((PlayState) playstate).player.y, ps -> {});
    }

    public void resume() {
        if (!started) { newGame(); return; }
        if (!finished) changeState(playstate);
    }

    /** Capture player data NOW; callback builds only the world at that checkpoint.
     * Callback must use its argument, never capture old player/enemy references. */
    public void activateCheckpoint(String name, int x, int y, Consumer<PlayState> rebuild) {
        PlayState ps = (PlayState) playstate;
        if (finished || ps.player.stats.hp <= 0) return;
        if (rebuild == null) throw new IllegalArgumentException("World restorer required");
        checkpoint = new PlayerCheckpoint(ps.player, x, y);
        checkpointName = java.util.Objects.requireNonNull(name);
        rebuildWorld = rebuild;
    }

    public void retryCheckpoint() {
        if (checkpoint == null) { newGame(); return; }
        PlayerCheckpoint saved = checkpoint;
        Consumer<PlayState> world = rebuildWorld;
        PlayState next = installSession();
        saved.restore(next.player);
        world.accept(next);
        DropItemGenerate.setCurrentMap(next.currentmap);
        bindPanels();
        started = true;
        finished = false;
        resetView();
        changeState(next);
    }

    /** Death wins ties, including when a boss and player die on the same tick. */
    public void completeLevel() {
        if (finished || !started) return;
        PlayState ps = (PlayState) playstate;
        if (ps.player.stats.hp <= 0 || !ps.player.active) { lose(); return; }
        finished = true;
        changeState(new ResultState(this, gp, true));
    }

    public void lose() {
        if (finished) return;
        finished = true;
        changeState(new ResultState(this, gp, false));
    }

    public void changeState(GameState next) {
        if (next == null) throw new IllegalArgumentException("Missing state");
        previousstate = currentstate;
        currentstate = next;
        gp.keyHandler.reset();
        gp.mouseHandler.mouseClicked = false;
        next.enter();
    }

    public void update() {
        // Constructors of NPC panels access gp.smg, so bind after assignment by gamepanel.
        if (inventoryState == null) bindPanels();
        if (currentstate instanceof SpotifyState && gp.keyHandler.esc) {
            GameState back = previousstate;
            changeState(back == null ? menuState : back);
        } else if (currentstate == playstate && (gp.keyHandler.esc || gp.keyHandler.menustate)) {
            changeState(menuState);
        } else if (!(currentstate instanceof ResultState) && gp.keyHandler.sportify) {
            changeState(spotifyState);
        }
        currentstate.update();
    }

    public void draw(Graphics g) { currentstate.draw(g); }
}
