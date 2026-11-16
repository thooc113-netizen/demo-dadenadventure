package GameStates;

import main.gamepanel;
import java.awt.*;
import java.awt.event.KeyEvent;

/** A frozen world with explicit retry/new-game/menu actions. */
public final class ResultState extends GameState {
    private final boolean won;
    private final Rectangle primary = new Rectangle(430, 350, 420, 60);
    private final Rectangle menu = new Rectangle(430, 430, 420, 60);

    ResultState(StateManager smg, gamepanel gp, boolean won) {
        super(smg, gp);
        this.won = won;
    }
    public boolean isVictory() { return won; }
    public void handleKey(int code) {
        if (code == KeyEvent.VK_ENTER) activate();
        else if (code == KeyEvent.VK_ESCAPE) smg.changeState(smg.menuState);
    }
    private void activate() {
        if (won) smg.newGame(); else smg.retryCheckpoint();
    }
    @Override public void update() {
        if (!gp.mouseHandler.mouseClicked) return;
        gp.mouseHandler.mouseClicked = false;
        Point point = new Point(gp.mouseHandler.mouseX, gp.mouseHandler.mouseY);
        if (primary.contains(point)) activate();
        else if (menu.contains(point)) smg.changeState(smg.menuState);
    }
    @Override public void draw(Graphics g) {
        smg.playstate.draw(g);
        g.setColor(new Color(8, 12, 24, 225));
        g.fillRect(0, 0, gp.width, gp.height);
        g.setFont(new Font("SansSerif", Font.BOLD, 42));
        g.setColor(won ? new Color(235, 205, 100) : new Color(240, 140, 140));
        centered(g, won ? "VICTORY" : "DEFEATED", 240);
        g.setFont(new Font("SansSerif", Font.PLAIN, 19));
        g.setColor(Color.WHITE);
        centered(g, won ? "Your objective is complete." : "Checkpoint: " + smg.getCheckpointName(), 295);
        button(g, primary, won ? "ENTER - NEW GAME" : "ENTER - RETRY CHECKPOINT");
        button(g, menu, "ESC - MAIN MENU");
    }
    private void button(Graphics g, Rectangle bounds, String label) {
        g.setColor(new Color(45, 55, 75));
        g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        g.setColor(Color.WHITE);
        centered(g, label, bounds.y + 38);
    }
    private void centered(Graphics g, String text, int y) {
        g.drawString(text, (gp.width - g.getFontMetrics().stringWidth(text)) / 2, y);
    }
}
