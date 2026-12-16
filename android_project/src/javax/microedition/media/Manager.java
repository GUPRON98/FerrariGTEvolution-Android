package javax.microedition.media;

import android.media.MediaPlayer;
import java.io.*;
import javax.microedition.media.control.VolumeControl;
import javax.microedition.midlet.MIDlet;

public final class Manager {
    public static final String TONE_DEVICE_LOCATOR = "device://tone";

    private Manager() {}

    public static Player createPlayer(InputStream stream, String type) throws IOException {
        return new AndroidPlayer(stream, type);
    }

    public static Player createPlayer(String locator) throws IOException {
        return new AndroidPlayer(null, null);
    }

    public static void playTone(int note, int duration, int volume) {}

    private static class AndroidPlayer implements Player, VolumeControl {
        private MediaPlayer mp;
        private int state = UNREALIZED;
        private int loopCount = 1;
        private int level = 100;
        private boolean muted = false;
        private File tempFile;
        private final String contentType;

        AndroidPlayer(InputStream is, String type) {
            this.contentType = type;
            if (is != null && MIDlet.sActivity != null) {
                try {
                    String ext = ".bin";
                    if (type != null) {
                        if (type.contains("midi")) ext = ".mid";
                        else if (type.contains("wav")) ext = ".wav";
                        else if (type.contains("amr")) ext = ".amr";
                        else if (type.contains("mpeg") || type.contains("mp3")) ext = ".mp3";
                    }
                    tempFile = File.createTempFile("j2me_snd_", ext, MIDlet.sActivity.getCacheDir());
                    try (FileOutputStream fos = new FileOutputStream(tempFile)) {
                        byte[] buf = new byte[4096];
                        int r;
                        while ((r = is.read(buf)) != -1) fos.write(buf, 0, r);
                    }
                    mp = new MediaPlayer();
                    mp.setDataSource(tempFile.getAbsolutePath());
                    mp.prepare();
                    state = PREFETCHED;
                } catch (Exception e) {
                    if (mp != null) { try { mp.release(); } catch (Exception ignored) {} mp = null; }
                }
            }
        }

        public void realize() { if (state < REALIZED) state = REALIZED; }
        public void prefetch() { if (state < PREFETCHED) state = PREFETCHED; }

        public void start() {
            if (mp != null) {
                try {
                    mp.setLooping(loopCount == -1 || loopCount > 1);
                    mp.start();
                    state = STARTED;
                } catch (Exception ignored) {}
            }
        }

        public void stop() {
            if (mp != null && state == STARTED) {
                try { mp.pause(); mp.seekTo(0); state = PREFETCHED; } catch (Exception ignored) {}
            }
        }

        public void deallocate() { stop(); }

        public void close() {
            if (mp != null) {
                try { mp.release(); } catch (Exception ignored) {}
                mp = null;
            }
            if (tempFile != null) tempFile.delete();
            state = CLOSED;
        }

        public void setLoopCount(int count) { this.loopCount = count; }
        public long setMediaTime(long now) {
            if (mp != null) try { mp.seekTo((int) (now / 1000)); } catch (Exception ignored) {}
            return now;
        }
        public long getMediaTime() { return mp != null ? mp.getCurrentPosition() * 1000L : 0L; }
        public int getState() { return state; }
        public long getDuration() { return mp != null ? mp.getDuration() * 1000L : TIME_UNKNOWN; }
        public String getContentType() { return contentType; }

        public Control getControl(String controlType) {
            if (controlType != null && controlType.endsWith("VolumeControl")) return this;
            return null;
        }
        public Control[] getControls() { return new Control[]{this}; }

        public int setLevel(int level) {
            this.level = Math.max(0, Math.min(100, level));
            updateVol();
            return this.level;
        }
        public int getLevel() { return level; }
        public void setMute(boolean mute) { this.muted = mute; updateVol(); }
        public boolean isMuted() { return muted; }

        private void updateVol() {
            if (mp != null) {
                float v = muted ? 0f : (level / 100f);
                try { mp.setVolume(v, v); } catch (Exception ignored) {}
            }
        }
    }
}
