package javax.microedition.lcdui;

import javax.microedition.midlet.MIDlet;
import android.os.Vibrator;
import android.content.Context;

public class Display {
    private static Display sInstance;
    private Displayable current;
    private static Runnable onDisplayChange;

    private Display() {}

    public static Display getDisplay(MIDlet m) {
        if (sInstance == null) sInstance = new Display();
        return sInstance;
    }

    public static void setOnDisplayChange(Runnable r) {
        onDisplayChange = r;
    }

    public void setCurrent(Displayable nextDisplayable) {
        if (current instanceof Canvas) {
            ((Canvas) current).doHideNotify();
        }
        current = nextDisplayable;
        if (current instanceof Canvas) {
            ((Canvas) current).doShowNotify();
        }
        if (onDisplayChange != null) {
            onDisplayChange.run();
        }
    }

    public Displayable getCurrent() {
        return current;
    }

    public boolean vibrate(int duration) {
        try {
            if (MIDlet.sActivity != null && duration > 0) {
                Vibrator v = (Vibrator) MIDlet.sActivity.getSystemService(Context.VIBRATOR_SERVICE);
                if (v != null) v.vibrate(duration);
                return true;
            }
        } catch (Exception ignored) {}
        return false;
    }

    public boolean flashBacklight(int duration) { return false; }
    public int numColors() { return 65536; }
    public boolean isColor() { return true; }
}
