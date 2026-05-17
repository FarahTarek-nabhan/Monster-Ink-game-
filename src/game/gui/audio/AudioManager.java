package game.gui.audio;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;
import java.net.URL;

/**
 * AudioManager — singleton
 * Theme : Monsters Inc. Opening loops forever during gameplay.
 * Win   : Triumphant reprise (same track, jump to bright section, 1.45x speed, full volume).
 */
public class AudioManager {

    private static AudioManager instance;
    public static AudioManager get() {
        if (instance == null) instance = new AudioManager();
        return instance;
    }

    private MediaPlayer themePlayer;
    private MediaPlayer winPlayer;
    private double volume = 0.45;

    private AudioManager() { initTheme(); }

    private void initTheme() {
        try {
            URL url = getClass().getResource("/assests/monsters_inc_theme.mp3");
            if (url == null) { System.err.println("[Audio] theme MP3 not found"); return; }
            themePlayer = new MediaPlayer(new Media(url.toExternalForm()));
            themePlayer.setVolume(volume);
            themePlayer.setCycleCount(MediaPlayer.INDEFINITE);
            themePlayer.setOnError(() -> System.err.println("[Audio] " + themePlayer.getError()));
        } catch (Exception e) { System.err.println("[Audio] init failed: " + e.getMessage()); }
    }

    public void playTheme() {
        if (themePlayer == null) return;
        if (themePlayer.getStatus() == MediaPlayer.Status.PLAYING) return;
        themePlayer.play();
    }

    public void pauseTheme() {
        if (themePlayer != null && themePlayer.getStatus() == MediaPlayer.Status.PLAYING)
            themePlayer.pause();
    }

    public void stopTheme() {
        if (themePlayer != null) themePlayer.stop();
    }

    public void playWin() {
        if (themePlayer != null) fadeOut(themePlayer, 1400, () -> themePlayer.stop());
        try {
            URL url = getClass().getResource("/assests/monsters_inc_theme.mp3");
            if (url == null) return;
            winPlayer = new MediaPlayer(new Media(url.toExternalForm()));
            winPlayer.setVolume(0.0);
            winPlayer.setRate(1.45);
            winPlayer.setCycleCount(1);
            winPlayer.setStartTime(Duration.seconds(8));
            winPlayer.setStopTime(Duration.seconds(38));
            winPlayer.setOnReady(() -> { winPlayer.play(); fadeIn(winPlayer, 900, 0.9); });
        } catch (Exception e) { System.err.println("[Audio] win failed: " + e.getMessage()); }
    }

    public void setVolume(double v) {
        volume = Math.max(0, Math.min(1, v));
        if (themePlayer != null) themePlayer.setVolume(volume);
    }

    public double getVolume() { return volume; }

    public void dispose() {
        if (themePlayer != null) { themePlayer.stop(); themePlayer.dispose(); }
        if (winPlayer != null)   { winPlayer.stop();   winPlayer.dispose(); }
    }

    private void fadeOut(MediaPlayer p, int ms, Runnable done) {
        double start = p.getVolume(); int steps = 30;
        new Thread(() -> {
            for (int i = 0; i < steps; i++) {
                final double v = start - (start / steps) * i;
                javafx.application.Platform.runLater(() -> p.setVolume(Math.max(0, v)));
                try { Thread.sleep(ms / steps); } catch (InterruptedException ignored) {}
            }
            javafx.application.Platform.runLater(() -> { p.setVolume(0); if (done != null) done.run(); });
        }, "fade-out").start();
    }

    private void fadeIn(MediaPlayer p, int ms, double target) {
        p.setVolume(0); int steps = 30;
        new Thread(() -> {
            for (int i = 0; i <= steps; i++) {
                final double v = (target / steps) * i;
                javafx.application.Platform.runLater(() -> p.setVolume(Math.min(target, v)));
                try { Thread.sleep(ms / steps); } catch (InterruptedException ignored) {}
            }
        }, "fade-in").start();
    }
}
