package com.gameloft.ferrarigt;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import java.util.concurrent.atomic.AtomicBoolean;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;

import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Graphics;
import javax.microedition.midlet.MIDlet;

public class MainActivity extends Activity {
    private MIDlet midlet;
    private GameView gameView;
    private boolean wasPaused = false;
    private HandlerThread renderThread;
    private Handler renderHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        hideSystemUI();

        Thread.setDefaultUncaughtExceptionHandler(new Thread.UncaughtExceptionHandler() {
            public void uncaughtException(Thread t, final Throwable e) {
                final java.io.StringWriter sw = new java.io.StringWriter();
                e.printStackTrace(new java.io.PrintWriter(sw));
                runOnUiThread(new Runnable() {
                    public void run() {
                        android.widget.ScrollView scroll = new android.widget.ScrollView(MainActivity.this);
                        android.widget.TextView tv = new android.widget.TextView(MainActivity.this);
                        tv.setText("CRASH:\n" + sw.toString());
                        tv.setTextColor(Color.WHITE);
                        tv.setBackgroundColor(Color.BLACK);
                        tv.setPadding(24, 24, 24, 24);
                        tv.setTextSize(12f);
                        scroll.addView(tv);
                        setContentView(scroll);
                    }
                });
            }
        });

        MIDlet.sActivity = this;
        renderThread = new HandlerThread("J2MERender");
        renderThread.start();
        renderHandler = new Handler(renderThread.getLooper());

        gameView = new GameView(this);
        setContentView(gameView);

        javax.microedition.lcdui.Canvas.setRepaintCallback(new Runnable() {
            public void run() { gameView.requestAsyncRender(); }
        });
        javax.microedition.lcdui.Canvas.setServiceRepaintsCallback(new Runnable() {
            public void run() { gameView.renderFrameSync(); }
        });
        Display.setOnDisplayChange(new Runnable() {
            public void run() { gameView.requestAsyncRender(); }
        });

        try {
            Class<?> cls = Class.forName("GloftFEGT");
            midlet = (MIDlet) cls.getDeclaredConstructor().newInstance();
            new Thread(new Runnable() {
                public void run() { midlet.doStartApp(); }
            }, "MIDletMain").start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        hideSystemUI();
        if (wasPaused && midlet != null) {
            wasPaused = false;
            new Thread(new Runnable() {
                public void run() { midlet.doStartApp(); }
            }).start();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        wasPaused = true;
        if (midlet != null) {
            midlet.doPauseApp();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (midlet != null) {
            midlet.doDestroyApp(true);
        }
        if (renderThread != null) {
            renderThread.quitSafely();
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemUI();
    }

    private void hideSystemUI() {
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            | View.SYSTEM_UI_FLAG_FULLSCREEN
        );
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        int j2meKey = mapKey(keyCode);
        if (j2meKey != 0) {
            Displayable d = Display.getDisplay(midlet).getCurrent();
            if (d instanceof javax.microedition.lcdui.Canvas) {
                ((javax.microedition.lcdui.Canvas) d).doKeyPressed(j2meKey);
                return true;
            }
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public boolean onKeyUp(int keyCode, KeyEvent event) {
        int j2meKey = mapKey(keyCode);
        if (j2meKey != 0) {
            Displayable d = Display.getDisplay(midlet).getCurrent();
            if (d instanceof javax.microedition.lcdui.Canvas) {
                ((javax.microedition.lcdui.Canvas) d).doKeyReleased(j2meKey);
                return true;
            }
        }
        return super.onKeyUp(keyCode, event);
    }

    private int mapKey(int keyCode) {
        switch (keyCode) {
            case KeyEvent.KEYCODE_DPAD_UP: return -1;
            case KeyEvent.KEYCODE_DPAD_DOWN: return -2;
            case KeyEvent.KEYCODE_DPAD_LEFT: return -3;
            case KeyEvent.KEYCODE_DPAD_RIGHT: return -4;
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER: return -5;
            case KeyEvent.KEYCODE_MENU: return -6;
            case KeyEvent.KEYCODE_BACK: return -7;
            case KeyEvent.KEYCODE_0: return 48;
            case KeyEvent.KEYCODE_1: return 49;
            case KeyEvent.KEYCODE_2: return 50;
            case KeyEvent.KEYCODE_3: return 51;
            case KeyEvent.KEYCODE_4: return 52;
            case KeyEvent.KEYCODE_5: return 53;
            case KeyEvent.KEYCODE_6: return 54;
            case KeyEvent.KEYCODE_7: return 55;
            case KeyEvent.KEYCODE_8: return 56;
            case KeyEvent.KEYCODE_9: return 57;
            default: return 0;
        }
    }

    private class GameView extends View {
        private final Bitmap offscreen = Bitmap.createBitmap(
            javax.microedition.lcdui.Canvas.VIRTUAL_WIDTH,
            javax.microedition.lcdui.Canvas.VIRTUAL_HEIGHT,
            Bitmap.Config.ARGB_8888);
        private final Canvas offCanvas = new Canvas(offscreen);
        private final Graphics j2meGraphics = new Graphics(offCanvas);

        public GameView(Context context) {
            super(context);
        }

        private final Object renderLock = new Object();
        private final AtomicBoolean renderPending = new AtomicBoolean(false);
        private final Runnable asyncRenderTask = new Runnable() {
            public void run() {
                renderPending.set(false);
                renderFrameSync();
            }
        };

        public void requestAsyncRender() {
            if (renderHandler != null && renderPending.compareAndSet(false, true)) {
                renderHandler.post(asyncRenderTask);
            }
        }

        public void renderFrameSync() {
            Displayable d = Display.getDisplay(midlet).getCurrent();
            synchronized (renderLock) {
                if (d instanceof javax.microedition.lcdui.Canvas) {
                    offCanvas.save();
                    ((javax.microedition.lcdui.Canvas) d).doPaint(j2meGraphics);
                    offCanvas.restoreToCount(1);
                } else {
                    offCanvas.drawColor(Color.BLACK);
                }
            }
            postInvalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            Rect src = new Rect(0, 0,
                javax.microedition.lcdui.Canvas.VIRTUAL_WIDTH,
                640);
            Rect dst = new Rect(0, 0, getWidth(), getHeight());
            synchronized (renderLock) {
                canvas.drawBitmap(offscreen, src, dst, null);
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            Displayable d = Display.getDisplay(midlet).getCurrent();
            if (!(d instanceof javax.microedition.lcdui.Canvas)) return true;
            javax.microedition.lcdui.Canvas jc = (javax.microedition.lcdui.Canvas) d;

            int action = event.getActionMasked();
            float x = event.getX();
            float y = event.getY();
            int vx = (int) (x * javax.microedition.lcdui.Canvas.VIRTUAL_WIDTH / Math.max(1, getWidth()));
            int vy = (int) (y * 640f / Math.max(1, getHeight()));

            if (action == MotionEvent.ACTION_DOWN) {
                jc.doPointerPressed(vx, vy);
            } else if (action == MotionEvent.ACTION_MOVE) {
                jc.doPointerDragged(vx, vy);
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                jc.doPointerReleased(vx, vy);
            }
            return true;
        }
    }
}
