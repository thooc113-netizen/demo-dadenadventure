package GameStates;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import entities.SoundURL;
import font.Fonts;
import main.gamepanel;

public class IntroState extends GameState {
    private static final int PHASE_COUNT = 3;

    private final BufferedImage[] phaseImages = new BufferedImage[PHASE_COUNT];
    private final int[] voiceIds = {
        SoundURL.VOICE_INTRO_1, SoundURL.VOICE_INTRO_2, SoundURL.VOICE_INTRO_3
    };

    private final String[] actTitles = {
        "I · Màn Sương",
        "II · Kẻ Tỉnh Giấc",
        "III · Lối Mở"
    };

    private final String[] subtitles = {
        "Vùng đất ngoài kia không giết kẻ xâm nhập. Nó nuốt ký ức của họ, rồi trả lại những cái xác biết đi.",
        "Nhưng không hiểu sao, ngươi vẫn nhớ tên mình. Và ngươi vẫn nghe thấy tiếng những cột Obelisk đang gào gọi từ khắp các vùng đất.",
        "Xuống trại rèn lại thép, đánh thức ngọn lửa, và bước qua Obelisk—hãy thanh tẩy từng vùng đất trước khi màn sương xóa nốt những gì còn lại trong đầu ngươi."
    };

    private int currentPhase = 0;
    private int phaseTick = 0;
    private int endPauseTick = 0;
    private int visibleChars = 0;
    private double charProgress = 0.0;
    private double charsPerTick = 0.42;
    private boolean finishing = false;

    public IntroState(StateManager smg, gamepanel gp) {
        super(smg, gp);
        loadAssets();
    }

    private void loadAssets() {
        for (int p = 0; p < PHASE_COUNT; p++) {
            String primaryPath = String.format("/intro/phase_%02d.png", p + 1);
            String fallbackPath = String.format("/intro/phase_%02d/frame_1.png", p + 1);
            try (InputStream is = getClass().getResourceAsStream(primaryPath)) {
                if (is != null) {
                    phaseImages[p] = ImageIO.read(is);
                }
            } catch (Exception ignored) {
            }
            if (phaseImages[p] == null) {
                try (InputStream is = getClass().getResourceAsStream(fallbackPath)) {
                    if (is != null) phaseImages[p] = ImageIO.read(is);
                } catch (Exception ignored) {
                }
            }
        }
    }

    @Override
    public void enter() {
        finishing = false;
        currentPhase = 0;
        if (gp != null && gp.bgmPlayer != null) {
            gp.bgmPlayer.playLoop("/Music/intro.mp3");
        }
        startPhase(0);
    }

    private void stopCurrentVoice() {
        if (currentPhase >= 0 && currentPhase < voiceIds.length && gp != null) {
            int vid = voiceIds[currentPhase];
            if (vid >= 0 && vid < gp.clipCache.length && gp.clipCache[vid] != null) {
                gp.clipCache[vid].stop();
            }
        }
    }

    private void startPhase(int index) {
        stopCurrentVoice();
        currentPhase = index;
        phaseTick = 0;
        endPauseTick = 0;
        visibleChars = 0;
        charProgress = 0.0;
        charsPerTick = 0.42;

        if (gp != null && currentPhase < voiceIds.length) {
            int vid = voiceIds[currentPhase];
            gp.playSound(vid);
            if (vid >= 0 && vid < gp.clipCache.length && gp.clipCache[vid] != null) {
                long microsec = gp.clipCache[vid].getMicrosecondLength();
                int len = subtitles[currentPhase].length();
                if (microsec > 500_000L && len > 0) {
                    double totalTicks = (microsec / 1_000_000.0) * 60.0 * 0.88;
                    charsPerTick = Math.max(0.15, len / Math.max(1.0, totalTicks));
                }
            }
        }
    }

    private void advanceOrFinish() {
        if (finishing) return;
        if (currentPhase + 1 < PHASE_COUNT) {
            startPhase(currentPhase + 1);
        } else {
            finishIntro();
        }
    }

    private void finishIntro() {
        if (finishing) return;
        finishing = true;
        stopCurrentVoice();
        if (smg != null) {
            smg.changeStateWithTransition(smg.playstate, 35, 60);
        }
    }

    @Override
    public void update() {
        if (finishing || (smg != null && smg.isTransitioning())) return;
        phaseTick++;

        String text = subtitles[currentPhase];
        if (visibleChars < text.length()) {
            charProgress += charsPerTick;
            visibleChars = Math.min(text.length(), (int) charProgress);
        }

        boolean voiceRunning = false;
        int vid = voiceIds[currentPhase];
        if (gp != null && vid >= 0 && vid < gp.clipCache.length && gp.clipCache[vid] != null) {
            voiceRunning = gp.clipCache[vid].isRunning();
        }

        if (phaseTick > 45 && !voiceRunning && visibleChars >= text.length()) {
            endPauseTick++;
            if (endPauseTick >= 38) {
                advanceOrFinish();
            }
        }
    }

    public void handleKey(int keyCode) {
        if (finishing) return;
        if (keyCode == KeyEvent.VK_ESCAPE) {
            finishIntro();
            return;
        }
        if (keyCode == KeyEvent.VK_SPACE || keyCode == KeyEvent.VK_E || keyCode == KeyEvent.VK_ENTER) {
            String text = subtitles[currentPhase];
            if (visibleChars < text.length()) {
                visibleChars = text.length();
            } else {
                advanceOrFinish();
            }
        }
    }

    @Override
    public void draw(Graphics g) {
        if (gp == null) return;
        Graphics2D g2 = (Graphics2D) g;
        g2.setColor(new Color(6, 7, 12));
        g2.fillRect(0, 0, gp.width, gp.height);

        BufferedImage img = phaseImages[currentPhase];
        if (img != null) {
            Object oldInterp = g2.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);

            double zoom = 1.0 + Math.min(0.06, phaseTick * 0.00018);
            double scale = Math.max((double) gp.width / img.getWidth(), (double) gp.height / img.getHeight()) * zoom;
            int drawW = (int) Math.round(img.getWidth() * scale);
            int drawH = (int) Math.round(img.getHeight() * scale);
            int drawX = (gp.width - drawW) / 2;
            int drawY = (gp.height - drawH) / 2 - 24;
            g2.drawImage(img, drawX, drawY, drawW, drawH, null);

            if (oldInterp != null) g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
        }

        if (phaseTick < 18) {
            int alpha = (int) (255 * (1.0 - phaseTick / 18.0));
            g2.setColor(new Color(6, 7, 12, Math.max(0, Math.min(255, alpha))));
            g2.fillRect(0, 0, gp.width, gp.height);
        }

        int scrimH = 210;
        GradientPaint scrim = new GradientPaint(
        0, gp.height - scrimH, new Color(6, 7, 12, 0),
        0, gp.height - 60, new Color(6, 7, 12, 240)
        );
        Paint oldP = g2.getPaint();
        g2.setPaint(scrim);
        g2.fillRect(0, gp.height - scrimH, gp.width, scrimH);
        g2.setPaint(oldP);

        Object oldAA = g2.getRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        g2.setFont(Fonts.get(Fonts.font1, Font.BOLD, 15f));
        String act = actTitles[currentPhase];
        FontMetrics fmAct = g2.getFontMetrics();
        int actX = (gp.width - fmAct.stringWidth(act)) / 2;
        int actY = gp.height - 150;
        g2.setColor(new Color(6, 7, 12));
        g2.drawString(act, actX + 1, actY + 1);
        g2.setColor(new Color(206, 174, 110));
        g2.drawString(act, actX, actY);

        String shown = subtitles[currentPhase].substring(0, Math.min(visibleChars, subtitles[currentPhase].length()));
        g2.setFont(Fonts.get(Fonts.font1, Font.PLAIN, 18f));
        drawCenteredWrappedText(g2, shown, gp.width / 2, gp.height - 114, gp.width - 180, 28);

        g2.setFont(Fonts.get(Fonts.font1, Font.PLAIN, 13f));
        String hint = "[Space] Tiếp tục   ·   [ESC] Bỏ qua";
        FontMetrics fmHint = g2.getFontMetrics();
        g2.setColor(new Color(145, 142, 152));
        g2.drawString(hint, gp.width - fmHint.stringWidth(hint) - 32, gp.height - 22);

        if (oldAA != null) g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, oldAA);
    }

    private void drawCenteredWrappedText(Graphics2D g2, String text, int centerX, int y, int maxW, int lineH) {
        FontMetrics fm = g2.getFontMetrics();
        List<String> lines = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        for (String word : text.split(" ")) {
            String test = cur.length() == 0 ? word : cur + " " + word;
            if (fm.stringWidth(test) > maxW && cur.length() > 0) {
                lines.add(cur.toString());
                cur = new StringBuilder(word);
            } else {
                cur = new StringBuilder(test);
            }
        }
        if (cur.length() > 0) lines.add(cur.toString());
        for (int i = 0; i < lines.size(); i++) {
            String line = lines.get(i);
            int lx = centerX - fm.stringWidth(line) / 2;
            int ly = y + i * lineH;
            g2.setColor(new Color(6, 7, 12));
            g2.drawString(line, lx + 1, ly + 1);
            g2.setColor(new Color(232, 228, 218));
            g2.drawString(line, lx, ly);
        }
    }
}
