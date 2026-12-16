package javax.microedition.midlet;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;

public abstract class MIDlet {
    public static Activity sActivity;

    protected MIDlet() {}

    protected abstract void startApp();
    protected abstract void pauseApp();
    protected abstract void destroyApp(boolean unconditional);

    public final void doStartApp() { startApp(); }
    public final void doPauseApp() { pauseApp(); }
    public final void doDestroyApp(boolean u) { destroyApp(u); }

    public final void notifyDestroyed() {
        if (sActivity != null) {
            sActivity.finish();
        }
    }

    public final void notifyPaused() {}

    public final String getAppProperty(String key) {
        if ("MIDlet-Name".equals(key)) return "Ferrari GT";
        if ("MIDlet-Version".equals(key)) return "1.0.3";
        if ("MIDlet-Vendor".equals(key)) return "Gameloft SA";
        return null;
    }

    public final boolean platformRequest(String url) {
        if (sActivity != null && url != null && (url.startsWith("http://") || url.startsWith("https://"))) {
            try {
                sActivity.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            } catch (Exception ignored) {}
        }
        return false;
    }
}
