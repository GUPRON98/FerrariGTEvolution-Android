package com.gameloft.ferrarigt;

import android.app.Activity;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Rect;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.HandlerThread;
import android.util.Log;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.Toast;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Graphics;
import javax.microedition.midlet.MIDlet;

public class MainActivity extends Activity {
    // The 480x800 game buffer reserves its bottom 160 pixels for the legacy keypad.
    private static final int PLAYFIELD_HEIGHT = 640;
    private static final int ACTIVE_RACE = 95;
    private static final int[] RACE_WIN_KEYS = {
        javax.microedition.lcdui.Canvas.KEY_NUM1,
        javax.microedition.lcdui.Canvas.KEY_NUM3,
        javax.microedition.lcdui.Canvas.KEY_NUM7,
        javax.microedition.lcdui.Canvas.KEY_NUM9,
        javax.microedition.lcdui.Canvas.KEY_STAR,
    };
    private static final int CHEAT_KEY_HOLD_MS = 160;
    private MIDlet midlet;
    private GameView gameView;
    private boolean wasPaused = false;
    private HandlerThread renderThread;
    private Handler renderHandler;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams window = getWindow().getAttributes();
            window.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            getWindow().setAttributes(window);
        }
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
        FrameLayout content = new FrameLayout(this);
        content.setBackgroundColor(Color.BLACK);
        FrameLayout.LayoutParams gameParams = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT);
        content.addView(gameView, gameParams);

        Button cheatButton = new Button(this);
        cheatButton.setText("Cheat");
        cheatButton.setFocusable(false);
        cheatButton.setContentDescription("Cheat: menangkan balapan");
        cheatButton.setOnClickListener(view -> winRace());
        FrameLayout.LayoutParams cheatParams = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT, dp(48), Gravity.TOP | Gravity.RIGHT);
        cheatParams.setMargins(dp(8), dp(4), dp(8), 0);
        content.addView(cheatButton, cheatParams);
        setContentView(content);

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
        gameView.releaseTouch();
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

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void winRace() {
        Displayable current = Display.getDisplay(midlet).getCurrent();
        if (current == null || !"h".equals(current.getClass().getName())) {
            return;
        }
        try {
            Field raceState = null;
            for (Field field : current.getClass().getDeclaredFields()) {
                if (field.getName().equals("O") && field.getType() == int.class) {
                    raceState = field;
                    break;
                }
            }
            if (raceState == null) {
                throw new NoSuchFieldException("Race state");
            }
            raceState.setAccessible(true);
            if (raceState.getInt(null) != ACTIVE_RACE) {
                Toast.makeText(this, "Cheat Menang tersedia saat balapan.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!gameView.sendingCheat) {
                gameView.releaseTouch();
                gameView.sendingCheat = true;
                sendRaceWinKey((javax.microedition.lcdui.Canvas) current, 0);
            }
        } catch (ReflectiveOperationException e) {
            Log.e("FerrariGT", "Cannot access race cheat", e);
            Toast.makeText(this, "Cheat tidak tersedia.", Toast.LENGTH_SHORT).show();
        }
    }

    private void sendRaceWinKey(javax.microedition.lcdui.Canvas canvas, int index) {
        if (index == RACE_WIN_KEYS.length || wasPaused || isFinishing() || isDestroyed()) {
            gameView.sendingCheat = false;
            return;
        }
        int key = RACE_WIN_KEYS[index];
        canvas.doKeyPressed(key);
        gameView.postDelayed(() -> {
            canvas.doKeyReleased(key);
            gameView.postDelayed(() -> sendRaceWinKey(canvas, index + 1), 50);
        }, CHEAT_KEY_HOLD_MS);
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
        private final Rect playfield = new Rect(0, 0, offscreen.getWidth(), PLAYFIELD_HEIGHT);
        private final Rect viewport = new Rect();
        private boolean sendingCheat;
        private int touchId = MotionEvent.INVALID_POINTER_ID;
        private int touchX;
        private int touchY;
        private javax.microedition.lcdui.Canvas touchCanvas;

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
        protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
            viewport.set(0, 0, width, height);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            synchronized (renderLock) {
                canvas.drawBitmap(offscreen, playfield, viewport, null);
            }
        }

        private void updateTouch(float x, float y) {
            touchX = Math.max(0, Math.min(offscreen.getWidth() - 1,
                (int) ((x - viewport.left) * offscreen.getWidth() / viewport.width())));
            touchY = Math.max(0, Math.min(playfield.height() - 1,
                (int) ((y - viewport.top) * playfield.height() / viewport.height())));
        }

        private void releaseTouch() {
            if (touchCanvas != null) {
                touchCanvas.doPointerReleased(touchX, touchY);
                touchCanvas = null;
                touchId = MotionEvent.INVALID_POINTER_ID;
            }
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {
            if (sendingCheat) {
                return true;
            }
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_CANCEL) {
                releaseTouch();
                return true;
            }
            if (action == MotionEvent.ACTION_DOWN) {
                Displayable current = Display.getDisplay(midlet).getCurrent();
                if (current instanceof javax.microedition.lcdui.Canvas &&
                    viewport.contains((int) event.getX(), (int) event.getY())) {
                    touchCanvas = (javax.microedition.lcdui.Canvas) current;
                    touchId = event.getPointerId(0);
                    updateTouch(event.getX(), event.getY());
                    touchCanvas.doPointerPressed(touchX, touchY);
                }
                return true;
            }
            int index = event.findPointerIndex(touchId);
            if (touchCanvas == null || index < 0) {
                return true;
            }
            updateTouch(event.getX(index), event.getY(index));
            if ((action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP)
                && event.getActionIndex() == index) {
                releaseTouch();
            } else if (action == MotionEvent.ACTION_MOVE) {
                touchCanvas.doPointerDragged(touchX, touchY);
            }
            return true;
        }
    }
}
