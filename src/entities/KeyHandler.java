package entities;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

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
    @Override
    public void keyPressed(KeyEvent e) {
        int n = e.getKeyCode();
        if (n == KeyEvent.VK_SPACE) jump = true;
        if (n == KeyEvent.VK_A) moveleft = true;
        if (n == KeyEvent.VK_D) moveright = true;
        if (n == KeyEvent.VK_SHIFT) run = true;
        if (n == KeyEvent.VK_N )  airslam = true;
        if (n == KeyEvent.VK_CONTROL) dash = true;
        if (n == KeyEvent.VK_Q) backdodge = true;
        if (n == KeyEvent.VK_J) atk = true;
        if (n == KeyEvent.VK_I) inventory = true;
        if (n == KeyEvent.VK_U) Skillno1 = true;
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int n = e.getKeyCode();
        if (n == KeyEvent.VK_SPACE) jump = false;
        if (n == KeyEvent.VK_A) moveleft = false;
        if (n == KeyEvent.VK_D) moveright = false;
        if (n == KeyEvent.VK_SHIFT) run = false;
        if (n == KeyEvent.VK_N)  airslam = false;
        if (n == KeyEvent.VK_CONTROL) dash = false;
        if (n == KeyEvent.VK_Q) backdodge  = false;
        if (n == KeyEvent.VK_J) atk = false;
        if (n == KeyEvent.VK_I) inventory = false;
        if (n == KeyEvent.VK_U) Skillno1 = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {
    }
}