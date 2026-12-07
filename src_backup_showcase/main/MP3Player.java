package main;

import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.player.JavaSoundAudioDevice;
import javazoom.jl.player.Player;
import java.io.BufferedInputStream;
import java.io.FileInputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.SourceDataLine;

/**
 * MP3Player: Phát nhạc nền .mp3 từ thư mục res/ (qua getResourceAsStream)
 * Hỗ trợ lặp vô tận (loop), chỉnh âm lượng real-time và giảm âm lượng khi tung chiêu tối thượng.
 */
public class MP3Player {
    private Player player;
    private Thread playerThread;
    private volatile VolumeAudioDevice currentAudioDevice;

    private volatile boolean stopped = false;
    private volatile long sessionId = 0;
    private String currentTrackPath = null;
    private volatile int volumePercent = 70;

    private volatile int savedVolumeBeforeDuck = -1;
    private volatile int duckCount = 0;
    private volatile long duckToken = 0;

    public synchronized void setVolume(int percent) {
        int clamped = Math.max(0, Math.min(100, percent));
        this.volumePercent = clamped;
        if (duckCount == 0 && currentAudioDevice != null) {
            currentAudioDevice.setVolumePercent(clamped);
        }
    }

    public int getVolume() {
        return volumePercent;
    }

    /**
     * Giảm dần âm lượng nhạc nền về 0 bằng vòng for và lưu lại giá trị ban đầu vào biến tạm.
     */
    public synchronized void duckToZero(int durationMs) {
        if (duckCount == 0) {
            savedVolumeBeforeDuck = this.volumePercent;
        }
        duckCount++;
        final long myToken = ++duckToken;
        final VolumeAudioDevice dev = this.currentAudioDevice;
        if (dev == null) return;

        final int startVol = dev.getVolumePercent();
        Thread t = new Thread(() -> {
            int steps = 15;
            int sleepMs = Math.max(10, durationMs / steps);
            for (int i = steps - 1; i >= 0; i--) {
                if (myToken != duckToken) return;
                int v = Math.round(startVol * ((float) i / steps));
                dev.setVolumePercent(v);
                try {
                    Thread.sleep(sleepMs);
                } catch (InterruptedException e) {
                    return;
                }
            }
        }, "BGM-DuckDown");
        t.setDaemon(true);
        t.start();
    }

    /**
     * Tăng dần âm lượng từ 0 về lại giá trị ban đầu đã lưu trong savedVolumeBeforeDuck.
     */
    public synchronized void restoreFromDuck(int durationMs) {
        if (duckCount > 0) {
            duckCount--;
        }
        if (duckCount > 0 || savedVolumeBeforeDuck < 0) return;

        final int targetVol = this.volumePercent;
        savedVolumeBeforeDuck = -1;
        final long myToken = ++duckToken;
        final VolumeAudioDevice dev = this.currentAudioDevice;
        if (dev == null) return;

        final int startVol = dev.getVolumePercent();
        Thread t = new Thread(() -> {
            int steps = 20;
            int sleepMs = Math.max(10, durationMs / steps);
            for (int i = 1; i <= steps; i++) {
                if (myToken != duckToken) return;
                int v = startVol + Math.round((targetVol - startVol) * ((float) i / steps));
                dev.setVolumePercent(v);
                try {
                    Thread.sleep(sleepMs);
                } catch (InterruptedException e) {
                    return;
                }
            }
        }, "BGM-DuckUp");
        t.setDaemon(true);
        t.start();
    }

    public synchronized void playLoop(String resourcePath) {
        if (resourcePath == null || resourcePath.isEmpty()) return;

        if (resourcePath.equals(currentTrackPath) && !stopped && playerThread != null && playerThread.isAlive()) {
            return;
        }

        stop();
        final long mySession = ++sessionId;
        currentTrackPath = resourcePath;
        stopped = false;

        playerThread = new Thread(() -> {
            while (!stopped && mySession == sessionId) {
                try (InputStream raw = MP3Player.class.getResourceAsStream(resourcePath)) {
                    if (raw == null) {
                        System.err.println("[BGM] Không tìm thấy file nhạc trong res: " + resourcePath);
                        break;
                    }
                    BufferedInputStream bis = new BufferedInputStream(raw);
                    int initialVol = (duckCount > 0) ? 0 : volumePercent;
                    VolumeAudioDevice device = new VolumeAudioDevice(initialVol);
                    synchronized (MP3Player.this) {
                        if (stopped || mySession != sessionId) break;
                        currentAudioDevice = device;
                        player = new Player(bis, device);
                    }
                    player.play();
                } catch (Exception e) {
                    if (!stopped && mySession != sessionId) {
                        System.err.println("[BGM] Lỗi phát nhạc (" + resourcePath + "): " + e.getMessage());
                    }
                    break;
                }
            }
        }, "BGM-Player");
        playerThread.setDaemon(true);
        playerThread.start();
    }

    public synchronized void play(String filePath) {
        stop();
        final long mySession = ++sessionId;
        currentTrackPath = filePath;
        stopped = false;

        playerThread = new Thread(() -> {
            try (BufferedInputStream bis = new BufferedInputStream(new FileInputStream(filePath))) {
                int initialVol = (duckCount > 0) ? 0 : volumePercent;
                VolumeAudioDevice device = new VolumeAudioDevice(initialVol);
                synchronized (MP3Player.this) {
                    if (stopped || mySession != sessionId) return;
                    currentAudioDevice = device;
                    player = new Player(bis, device);
                }
                player.play();
            } catch (Exception e) {
                if (!stopped && mySession == sessionId) {
                    System.out.println("Lỗi phát nhạc: " + e.getMessage());
                }
            }
        }, "BGM-Player-File");
        playerThread.setDaemon(true);
        playerThread.start();
    }

    public synchronized void stop() {
        stopped = true;
        sessionId++;
        duckToken++;
        duckCount = 0;
        savedVolumeBeforeDuck = -1;
        currentTrackPath = null;
        currentAudioDevice = null;
        if (player != null) {
            player.close();
            player = null;
        }
        if (playerThread != null) {
            playerThread.interrupt();
            playerThread = null;
        }
    }

    private static class VolumeAudioDevice extends JavaSoundAudioDevice {
        private volatile int percent;
        private volatile boolean gainApplied = false;

        VolumeAudioDevice(int percent) {
            this.percent = Math.max(0, Math.min(100, percent));
        }

        public void setVolumePercent(int percent) {
            this.percent = Math.max(0, Math.min(100, percent));
            applyGain();
        }

        public int getVolumePercent() {
            return percent;
        }

        @Override
        protected void createSource() throws JavaLayerException {
            super.createSource();
            gainApplied = false;
            applyGain();
        }

        @Override
        protected void writeImpl(short[] samples, int offs, int len) throws JavaLayerException {
            super.writeImpl(samples, offs, len);
            if (!gainApplied) {
                applyGain();
            }
        }

        public void applyGain() {
            try {
                Field f = JavaSoundAudioDevice.class.getDeclaredField("source");
                f.setAccessible(true);
                SourceDataLine line = (SourceDataLine) f.get(this);
                if (line != null && line.isOpen() && line.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                    FloatControl gain = (FloatControl) line.getControl(FloatControl.Type.MASTER_GAIN);
                    float dB = (percent <= 0)
                    ? gain.getMinimum()
                    : Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), (float) (20.0 * Math.log10(percent / 100.0))));
                    gain.setValue(dB);
                    gainApplied = true;
                }
            } catch (Exception ignored) {
            }
        }
    }
}
