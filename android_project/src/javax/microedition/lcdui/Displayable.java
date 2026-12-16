package javax.microedition.lcdui;

public abstract class Displayable {
    protected CommandListener commandListener;
    protected String title;

    public void addCommand(Command cmd) {}
    public void removeCommand(Command cmd) {}
    public void setCommandListener(CommandListener l) { this.commandListener = l; }
    public void setTitle(String s) { this.title = s; }
    public String getTitle() { return title; }
    public int getWidth() { return 480; }
    public int getHeight() { return 800; }
    public boolean isShown() { return true; }
}
