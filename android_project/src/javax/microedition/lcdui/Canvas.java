package javax.microedition.lcdui;

public abstract class Canvas extends Displayable {
    public static final int UP = 1;
    public static final int DOWN = 6;
    public static final int LEFT = 2;
    public static final int RIGHT = 5;
    public static final int FIRE = 8;
    public static final int GAME_A = 9;
    public static final int GAME_B = 10;
    public static final int GAME_C = 11;
    public static final int GAME_D = 12;

    public static final int KEY_NUM0 = 48;
    public static final int KEY_NUM1 = 49;
    public static final int KEY_NUM2 = 50;
    public static final int KEY_NUM3 = 51;
    public static final int KEY_NUM4 = 52;
    public static final int KEY_NUM5 = 53;
    public static final int KEY_NUM6 = 54;
    public static final int KEY_NUM7 = 55;
    public static final int KEY_NUM8 = 56;
    public static final int KEY_NUM9 = 57;
    public static final int KEY_STAR = 42;
    public static final int KEY_POUND = 35;

    public static final int VIRTUAL_WIDTH = 480;
    public static final int VIRTUAL_HEIGHT = 800;

    private static Runnable repaintCallback;
    private static Runnable serviceRepaintsCallback;

    public static void setRepaintCallback(Runnable r) {
        repaintCallback = r;
    }

    public static void setServiceRepaintsCallback(Runnable r) {
        serviceRepaintsCallback = r;
    }

    protected Canvas() {}

    public int getWidth() { return VIRTUAL_WIDTH; }
    public int getHeight() { return VIRTUAL_HEIGHT; }
    public boolean hasPointerEvents() { return true; }
    public boolean hasPointerMotionEvents() { return true; }
    public boolean hasRepeatEvents() { return true; }
    public boolean isDoubleBuffered() { return true; }
    public void setFullScreenMode(boolean mode) {}

    public int getGameAction(int keyCode) {
        switch (keyCode) {
            case -1: case KEY_NUM2: return UP;
            case -2: case KEY_NUM8: return DOWN;
            case -3: case KEY_NUM4: return LEFT;
            case -4: case KEY_NUM6: return RIGHT;
            case -5: case KEY_NUM5: return FIRE;
            case KEY_NUM7: return GAME_A;
            case KEY_NUM9: return GAME_B;
            case KEY_STAR: return GAME_C;
            case KEY_POUND: return GAME_D;
            default: return 0;
        }
    }

    public int getKeyCode(int gameAction) {
        switch (gameAction) {
            case UP: return -1;
            case DOWN: return -2;
            case LEFT: return -3;
            case RIGHT: return -4;
            case FIRE: return -5;
            case GAME_A: return KEY_NUM7;
            case GAME_B: return KEY_NUM9;
            case GAME_C: return KEY_STAR;
            case GAME_D: return KEY_POUND;
            default: return 0;
        }
    }

    public String getKeyName(int keyCode) {
        return String.valueOf(keyCode);
    }

    public final void repaint() {
        if (repaintCallback != null) repaintCallback.run();
    }

    public final void repaint(int x, int y, int width, int height) {
        repaint();
    }

    public final void serviceRepaints() {
        if (serviceRepaintsCallback != null) serviceRepaintsCallback.run();
        else repaint();
    }

    protected abstract void paint(Graphics g);
    protected void keyPressed(int keyCode) {}
    protected void keyReleased(int keyCode) {}
    protected void keyRepeated(int keyCode) {}
    protected void pointerPressed(int x, int y) {}
    protected void pointerReleased(int x, int y) {}
    protected void pointerDragged(int x, int y) {}
    protected void showNotify() {}
    protected void hideNotify() {}
    protected void sizeChanged(int w, int h) {}

    public final void doPaint(Graphics g) { paint(g); }
    public final void doKeyPressed(int k) { keyPressed(k); }
    public final void doKeyReleased(int k) { keyReleased(k); }
    public final void doKeyRepeated(int k) { keyRepeated(k); }
    public final void doPointerPressed(int x, int y) { pointerPressed(x, y); }
    public final void doPointerReleased(int x, int y) { pointerReleased(x, y); }
    public final void doPointerDragged(int x, int y) { pointerDragged(x, y); }
    public final void doShowNotify() { showNotify(); }
    public final void doHideNotify() { hideNotify(); }
}
