package entities;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import main.gamepanel;

public class KeyHandler implements KeyListener {
    public boolean jump;
    public boolean moveleft;
    public boolean moveright;
    public boolean run;
    public boolean airslam;
    public boolean dash;
    public boolean backdodge;
    protected boolean atk;

    public boolean inventory;
    public boolean Skillno1;
    public boolean Skillno2;
    public boolean Skillno3;
    public boolean Skillno4;
    public boolean Skillno5;
    public boolean Skillno6;
    public boolean Skillno7;
    public boolean Skillno8;
    public boolean esc;
    public boolean wannaturnsoulon;
    public boolean soulbarret;
    public boolean interact;
    public boolean menustate;
    public boolean quickSlot1;
    public boolean quickSlot2;
    public boolean quickSlot3;

    public gamepanel gp;

    public KeyHandler(gamepanel gp) {
        this.gp = gp;
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int n = e.getKeyCode();
        if (n == KeyEvent.VK_F11) {
            main.initiator.toggleFullscreen();
            return;
        }

        if (gp.smg.currentstate instanceof GameStates.MenuState) {
            ((GameStates.MenuState) gp.smg.currentstate).handleKey(n);
            return;
        }

        if (gp.smg.currentstate instanceof GameStates.IntroState intro) {
            intro.handleKey(n);
            return;
        }

        if (gp.smg.currentstate instanceof GameStates.PlayState ps && ps.dialogueManager != null && ps.dialogueManager.isActive()) {
            ps.dialogueManager.handleKey(n);
            return;
        }

        if (n == KeyEvent.VK_SPACE) jump = true;
        if (n == KeyEvent.VK_ESCAPE) menustate = true;
        if (n == KeyEvent.VK_A) moveleft = true;
        if (n == KeyEvent.VK_D) moveright = true;
        if (n == KeyEvent.VK_SHIFT) run = true;
        if (n == KeyEvent.VK_N) airslam = true;
        if (n == KeyEvent.VK_CONTROL) dash = true;
        if (n == KeyEvent.VK_Q) backdodge = true;
        if (n == KeyEvent.VK_B) inventory = true;
        if (n == KeyEvent.VK_1) Skillno1 = true;
        if (n == KeyEvent.VK_ESCAPE) esc = true;
        if (n == KeyEvent.VK_2) Skillno2 = true;
        if (n == KeyEvent.VK_3) Skillno3 = true;
        if (n == KeyEvent.VK_4) Skillno4 = true;
        if (n == KeyEvent.VK_5) Skillno5 = true;
        if (n == KeyEvent.VK_6) Skillno6 = true;
        if (n == KeyEvent.VK_R) { Skillno7 = true; wannaturnsoulon = true; }
        if (n == KeyEvent.VK_E) { Skillno8 = true; interact = true; }
        if (n == KeyEvent.VK_Z) quickSlot1 = true;
        if (n == KeyEvent.VK_X) quickSlot2 = true;
        if (n == KeyEvent.VK_C) quickSlot3 = true;
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int n = e.getKeyCode();

        if (n == KeyEvent.VK_SPACE) jump = false;
        if (n == KeyEvent.VK_S) menustate = false;
        if (n == KeyEvent.VK_A) moveleft = false;
        if (n == KeyEvent.VK_D) moveright = false;
        if (n == KeyEvent.VK_SHIFT) run = false;
        if (n == KeyEvent.VK_N) airslam = false;
        if (n == KeyEvent.VK_CONTROL) dash = false;
        if (n == KeyEvent.VK_Q) backdodge = false;
        // VK_J removed
        if (n == KeyEvent.VK_B) inventory = false;
        if (n == KeyEvent.VK_1) Skillno1 = false;
        if (n == KeyEvent.VK_ESCAPE) esc = false;
        if (n == KeyEvent.VK_2) Skillno2 = false;
        if (n == KeyEvent.VK_3) Skillno3 = false;
        if (n == KeyEvent.VK_4) Skillno4 = false;
        if (n == KeyEvent.VK_5) Skillno5 = false;
        if (n == KeyEvent.VK_6) Skillno6 = false;
        if (n == KeyEvent.VK_R) { Skillno7 = false; wannaturnsoulon = false; }
        if (n == KeyEvent.VK_E) { Skillno8 = false; interact = false; }
        if (n == KeyEvent.VK_Z) quickSlot1 = false;
        if (n == KeyEvent.VK_X) quickSlot2 = false;
        if (n == KeyEvent.VK_C) quickSlot3 = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }

    public void resetAllKeys() {
        jump = moveleft = moveright = run = airslam = dash = backdodge = atk = false;
        Skillno1 = Skillno2 = Skillno3 = Skillno4 = Skillno5 = Skillno6 = Skillno7 = Skillno8 = false;
        esc = interact = quickSlot1 = quickSlot2 = quickSlot3 = false;
    }

}
