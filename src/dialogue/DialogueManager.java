package dialogue;

import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import entities.SoundURL;
import main.gamepanel;

public class DialogueManager {
    private final gamepanel gp;
    private final DialogueBox box = new DialogueBox();

    private DialogueNode currentNode;
    private int visibleChars = 0;
    private double charProgress = 0.0;
    private double charsPerTick = 0.5;
    private int selectedChoice = 0;
    private int currentVoiceId = -1;
    private boolean bgmDucked = false;
    private int savedBgmVolume = -1;

    public DialogueManager(gamepanel gp) {
        this.gp = gp;
    }

    public boolean isActive() {
        return currentNode != null;
    }

    private void stopCurrentVoice() {
        if (currentVoiceId >= 0 && gp != null && currentVoiceId < gp.clipCache.length && gp.clipCache[currentVoiceId] != null) {
            gp.clipCache[currentVoiceId].stop();
        }
        currentVoiceId = -1;
    }

    private void duckBgmForDialogue() {
        if (gp != null && gp.bgmPlayer != null && !bgmDucked) {
            bgmDucked = true;
            savedBgmVolume = gp.bgmPlayer.getVolume();
            int ducked = Math.max(0, (int) Math.round(savedBgmVolume * 0.28));
            gp.bgmPlayer.setVolume(ducked);
        }
    }

    private void restoreBgmAfterDialogue() {
        if (gp != null && gp.bgmPlayer != null && bgmDucked) {
            bgmDucked = false;
            if (savedBgmVolume >= 0) {
                gp.bgmPlayer.setVolume(savedBgmVolume);
                savedBgmVolume = -1;
            }
        }
    }

    public void startDialogue(DialogueNode startNode) {
        stopCurrentVoice();
        this.currentNode = startNode;
        this.visibleChars = 0;
        this.charProgress = 0.0;
        this.selectedChoice = 0;
        this.charsPerTick = 0.5;

        if (gp != null && gp.keyHandler != null) {
            gp.keyHandler.moveleft = false;
            gp.keyHandler.moveright = false;
            gp.keyHandler.jump = false;
            gp.keyHandler.run = false;
        }

        if (startNode != null && startNode.voiceSfxId >= 0 && gp != null) {
            currentVoiceId = startNode.voiceSfxId;
            duckBgmForDialogue();
            gp.playSound(currentVoiceId);

            if (currentVoiceId < gp.clipCache.length && gp.clipCache[currentVoiceId] != null && startNode.text != null) {
                long microsec = gp.clipCache[currentVoiceId].getMicrosecondLength();
                int len = startNode.text.length();
                if (microsec > 500_000L && len > 0) {
                    double totalTicks = (microsec / 1_000_000.0) * 60.0 * 0.88;
                    this.charsPerTick = Math.max(0.12, len / Math.max(1.0, totalTicks));
                }
            }
        }
    }

    public void close() {
        stopCurrentVoice();
        restoreBgmAfterDialogue();
        this.currentNode = null;
    }

    public void update() {
        if (currentNode == null || currentNode.text == null) return;
        int fullLen = currentNode.text.length();
        if (visibleChars < fullLen) {
            int prev = visibleChars;
            charProgress += charsPerTick;
            visibleChars = Math.min(fullLen, (int) charProgress);
            if (visibleChars > prev && visibleChars % 4 == 1 && gp != null && currentNode.voiceSfxId < 0) {
                gp.playSound(SoundURL.UI_CLICK);
            }
        }
    }

    public void handleKey(int keyCode) {
        if (currentNode == null) return;
        int fullLen = currentNode.text != null ? currentNode.text.length() : 0;

        if (keyCode == KeyEvent.VK_E || keyCode == KeyEvent.VK_ENTER || keyCode == KeyEvent.VK_SPACE) {
            if (visibleChars < fullLen) {
                visibleChars = fullLen;
                return;
            }
            if (!currentNode.choices.isEmpty()) {
                DialogueNode.Choice chosen = currentNode.choices.get(selectedChoice);
                close();
                if (chosen.action != null) chosen.action.run();
            } else {
                DialogueNode finished = currentNode;
                DialogueNode next = currentNode.next;
                if (next != null) {
                    startDialogue(next);
                } else {
                    close();
                }
                if (finished.onFinish != null) finished.onFinish.run();
            }
            return;
        }

        if (visibleChars >= fullLen && !currentNode.choices.isEmpty()) {
            int size = currentNode.choices.size();
            if (keyCode == KeyEvent.VK_W || keyCode == KeyEvent.VK_UP) {
                selectedChoice = (selectedChoice - 1 + size) % size;
                if (gp != null) gp.playSound(SoundURL.UI_CLICK);
            } else if (keyCode == KeyEvent.VK_S || keyCode == KeyEvent.VK_DOWN) {
                selectedChoice = (selectedChoice + 1) % size;
                if (gp != null) gp.playSound(SoundURL.UI_CLICK);
            }
        }
    }

    public void draw(Graphics2D g2) {
        if (currentNode != null) {
            box.draw(g2, gp, currentNode, visibleChars, selectedChoice);
        }
    }
}
