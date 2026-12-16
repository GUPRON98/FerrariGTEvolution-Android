package javax.microedition.lcdui;

import android.graphics.Paint;
import android.graphics.Typeface;

public final class Font {
    public static final int STYLE_PLAIN = 0;
    public static final int STYLE_BOLD = 1;
    public static final int STYLE_ITALIC = 2;
    public static final int STYLE_UNDERLINED = 4;

    public static final int SIZE_SMALL = 8;
    public static final int SIZE_MEDIUM = 0;
    public static final int SIZE_LARGE = 16;

    public static final int FACE_SYSTEM = 0;
    public static final int FACE_MONOSPACE = 32;
    public static final int FACE_PROPORTIONAL = 64;

    public static final int FONT_STATIC_TEXT = 0;
    public static final int FONT_INPUT_TEXT = 1;

    private static final Font DEFAULT_FONT = new Font(FACE_SYSTEM, STYLE_PLAIN, SIZE_MEDIUM);

    private final int face, style, size;
    final Paint paint;

    private Font(int face, int style, int size) {
        this.face = face;
        this.style = style;
        this.size = size;
        this.paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        int tfStyle = Typeface.NORMAL;
        if ((style & STYLE_BOLD) != 0 && (style & STYLE_ITALIC) != 0) tfStyle = Typeface.BOLD_ITALIC;
        else if ((style & STYLE_BOLD) != 0) tfStyle = Typeface.BOLD;
        else if ((style & STYLE_ITALIC) != 0) tfStyle = Typeface.ITALIC;
        Typeface base = (face == FACE_MONOSPACE) ? Typeface.MONOSPACE : Typeface.SANS_SERIF;
        this.paint.setTypeface(Typeface.create(base, tfStyle));
        float px = 22f;
        if (size == SIZE_SMALL) px = 16f;
        else if (size == SIZE_LARGE) px = 28f;
        this.paint.setTextSize(px);
    }

    public static Font getDefaultFont() { return DEFAULT_FONT; }
    public static Font getFont(int fontSpecifier) { return DEFAULT_FONT; }
    public static Font getFont(int face, int style, int size) { return new Font(face, style, size); }

    public int getStyle() { return style; }
    public int getSize() { return size; }
    public int getFace() { return face; }
    public boolean isPlain() { return style == STYLE_PLAIN; }
    public boolean isBold() { return (style & STYLE_BOLD) != 0; }
    public boolean isItalic() { return (style & STYLE_ITALIC) != 0; }
    public boolean isUnderlined() { return (style & STYLE_UNDERLINED) != 0; }

    public int getHeight() {
        Paint.FontMetrics fm = paint.getFontMetrics();
        return (int) Math.ceil(fm.descent - fm.ascent);
    }

    public int getBaselinePosition() {
        return (int) Math.ceil(-paint.getFontMetrics().ascent);
    }

    public int charWidth(char ch) {
        return (int) Math.ceil(paint.measureText(String.valueOf(ch)));
    }

    public int charsWidth(char[] ch, int offset, int length) {
        return (int) Math.ceil(paint.measureText(ch, offset, length));
    }

    public int stringWidth(String str) {
        if (str == null) return 0;
        return (int) Math.ceil(paint.measureText(str));
    }

    public int substringWidth(String str, int offset, int len) {
        if (str == null) return 0;
        return (int) Math.ceil(paint.measureText(str, offset, offset + len));
    }
}
