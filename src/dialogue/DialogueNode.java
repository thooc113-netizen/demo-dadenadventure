package dialogue;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class DialogueNode {
    public String speaker;
    public String text;
    public BufferedImage portrait;
    public DialogueNode next;
    public Runnable onFinish;
    public int voiceSfxId = -1;
    public List<Choice> choices = new ArrayList<>();

    public static class Choice {
        public String label;
        public Runnable action;

        public Choice(String label, Runnable action) {
            this.label = label;
            this.action = action;
        }
    }

    public DialogueNode(String speaker, String text, BufferedImage portrait) {
        this.speaker = speaker;
        this.text = text;
        this.portrait = portrait;
    }

    public DialogueNode then(DialogueNode nextNode) {
        this.next = nextNode;
        return nextNode;
    }

    public DialogueNode withVoice(int sfxId) {
        this.voiceSfxId = sfxId;
        return this;
    }

    public DialogueNode addChoice(String label, Runnable action) {
        this.choices.add(new Choice(label, action));
        return this;
    }
}
