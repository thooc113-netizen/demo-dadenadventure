package entities;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import main.gamepanel;

public class KeyHandler implements KeyListener {
    public boolean jump;
    protected boolean moveleft;
    protected boolean moveright;
    protected boolean run;
    protected boolean airslam;
    protected boolean dash;
    protected boolean backdodge;
    protected boolean atk;
    
    public boolean inventory;
    public boolean Skillno1;
    public boolean Skillno2;
    public boolean Skillno3;
    public boolean sportify;
    public boolean esc;
    public boolean wannaturnsoulon;
    public boolean soulbarret;
    public boolean interact;
    public boolean menustate;   
    
    public gamepanel gp;

    public KeyHandler(gamepanel gp) {
        this.gp = gp;
    }

    private final java.util.Queue<KeyEvent> pending = new java.util.concurrent.ConcurrentLinkedQueue<>();
    private final java.util.Set<Integer> held = java.util.concurrent.ConcurrentHashMap.newKeySet();

    @Override public void keyPressed(KeyEvent e) {
        if (held.add(e.getKeyCode())) pending.add(e);
    }
    @Override public void keyReleased(KeyEvent e) {
        held.remove(e.getKeyCode());
        pending.add(e);
    }
    public void processPending() {
        java.util.Set<Integer> pressedThisTick = new java.util.HashSet<>();
        KeyEvent event;
        while ((event = pending.peek()) != null) {
            // Preserve even a very short tap for at least one gameplay update.
            if (event.getID() == KeyEvent.KEY_RELEASED && pressedThisTick.contains(event.getKeyCode())) break;
            pending.poll();
            if (event.getID() == KeyEvent.KEY_PRESSED) {
                pressedThisTick.add(event.getKeyCode());
                applyPressed(event);
            } else applyReleased(event);
        }
    }
    public void reset() {
        pending.clear();
        jump = moveleft = moveright = run = airslam = dash = backdodge = atk = false;
        inventory = Skillno1 = Skillno2 = Skillno3 = sportify = esc = false;
        wannaturnsoulon = soulbarret = interact = menustate = false;
    }
    public void focusLost() {
        held.clear();
        reset();
    }

    private void applyPressed(KeyEvent e) {
        int n = e.getKeyCode();
        int code = e.getKeyCode();
        char keyChar = e.getKeyChar();
        
        if (gp.smg.currentstate instanceof GameStates.ResultState result) {
            result.handleKey(code);
            return;
        }
        if (gp.smg.currentstate instanceof GameStates.MenuState) {
            ((GameStates.MenuState) gp.smg.currentstate).handleKey(code);
            return;
        }

        if (gp.smg.currentstate instanceof GameStates.SpotifyState) {
            GameStates.SpotifyState spotify = (GameStates.SpotifyState) gp.smg.currentstate;
            spotify.handleTyping(code, keyChar);
            if(code == KeyEvent.VK_SPACE) spotify.mp3Player.stop();
            if (code != KeyEvent.VK_ESCAPE)
                return;
        }
        
        if (n == KeyEvent.VK_SPACE) jump = true;
        if (n == KeyEvent.VK_S) menustate = true;
        if (n == KeyEvent.VK_A) moveleft = true;
        if (n == KeyEvent.VK_D) moveright = true;
        if (n == KeyEvent.VK_SHIFT) run = true;
        if (n == KeyEvent.VK_N) airslam = true;
        if (n == KeyEvent.VK_CONTROL) dash = true;
        if (n == KeyEvent.VK_Q) backdodge = true;
        if (n == KeyEvent.VK_J) atk = true;
        if (n == KeyEvent.VK_B) inventory = true;
        if (n == KeyEvent.VK_U) Skillno1 = true;
        if (n == KeyEvent.VK_M) sportify = true;
        if (n == KeyEvent.VK_ESCAPE) esc = true;
        if (n == KeyEvent.VK_I) Skillno2 = true;
        if (n == KeyEvent.VK_O) Skillno3 = true;
        if (n == KeyEvent.VK_R) wannaturnsoulon = true;
        if (n == KeyEvent.VK_1) soulbarret = true;
        if (n == KeyEvent.VK_E) interact = true;
    }

    private void applyReleased(KeyEvent e) {
        int n = e.getKeyCode();
        
        if (n == KeyEvent.VK_SPACE) jump = false;
        if (n == KeyEvent.VK_S) menustate = false; 
        if (n == KeyEvent.VK_A) moveleft = false;
        if (n == KeyEvent.VK_D) moveright = false;
        if (n == KeyEvent.VK_SHIFT) run = false;
        if (n == KeyEvent.VK_N) airslam = false;
        if (n == KeyEvent.VK_CONTROL) dash = false;
        if (n == KeyEvent.VK_Q) backdodge = false;
        if (n == KeyEvent.VK_J) atk = false;
        if (n == KeyEvent.VK_B) inventory = false;
        if (n == KeyEvent.VK_U) Skillno1 = false;
        if (n == KeyEvent.VK_M) sportify = false;
        if (n == KeyEvent.VK_ESCAPE) esc = false;
        if (n == KeyEvent.VK_I) Skillno2 = false;
        if (n == KeyEvent.VK_O) Skillno3 = false;
        if (n == KeyEvent.VK_R) wannaturnsoulon = false;
        if (n == KeyEvent.VK_1) soulbarret = false;
        if (n == KeyEvent.VK_E) interact = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }
}