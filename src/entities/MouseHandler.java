package entities;

import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import main.gamepanel;

public class MouseHandler implements MouseListener, MouseMotionListener {

    public int mouseX, mouseY;
    public boolean mouseClicked;
    private final gamepanel gp;

    public MouseHandler(gamepanel gp) {
        this.gp = gp;
    }

    private void updateCoords(MouseEvent e) {
        int vx = (int) ((e.getX() - gp.renderOffsetX) / gp.renderScale);
        int vy = (int) ((e.getY() - gp.renderOffsetY) / gp.renderScale);
        mouseX = Math.max(0, Math.min(gp.width, vx));
        mouseY = Math.max(0, Math.min(gp.height, vy));
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        updateCoords(e);
    }

    @Override
    public void mouseDragged(MouseEvent e) {
        updateCoords(e);
    }

    @Override
    public void mousePressed(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) {
            mouseClicked = true;
            updateCoords(e);
        }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        if (e.getButton() == MouseEvent.BUTTON1) {
            mouseClicked = false;
        }
    }

    @Override public void mouseClicked(MouseEvent e) {}
    @Override public void mouseEntered(MouseEvent e) {}
    @Override public void mouseExited(MouseEvent e) {}
}
