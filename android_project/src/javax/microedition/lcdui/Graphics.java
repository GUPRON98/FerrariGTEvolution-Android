package javax.microedition.lcdui;

import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;

public class Graphics {
    public static final int HCENTER = 1;
    public static final int VCENTER = 2;
    public static final int LEFT = 4;
    public static final int RIGHT = 8;
    public static final int TOP = 16;
    public static final int BOTTOM = 32;
    public static final int BASELINE = 64;

    public static final int SOLID = 0;
    public static final int DOTTED = 1;

    private final Canvas canvas;
    private final Paint paint;
    private Font font = Font.getDefaultFont();
    private int color = 0xFF000000;
    private int strokeStyle = SOLID;
    private int translateX = 0;
    private int translateY = 0;
    private int clipX = 0, clipY = 0, clipW = 480, clipH = 800;
    private final int baseSaveCount;

    public Graphics(Canvas canvas) {
        this.canvas = canvas;
        this.paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        this.paint.setColor(this.color);
        this.clipW = canvas.getWidth() > 0 ? canvas.getWidth() : 480;
        this.clipH = canvas.getHeight() > 0 ? canvas.getHeight() : 800;
        this.baseSaveCount = canvas.save();
    }

    public void translate(int x, int y) {
        translateX += x;
        translateY += y;
        canvas.translate(x, y);
    }

    public int getTranslateX() { return translateX; }
    public int getTranslateY() { return translateY; }

    public int getColor() { return color & 0x00FFFFFF; }
    public int getRedComponent() { return (color >> 16) & 0xFF; }
    public int getGreenComponent() { return (color >> 8) & 0xFF; }
    public int getBlueComponent() { return color & 0xFF; }

    public int getDisplayColor(int color) { return color; }

    public void setColor(int RGB) {
        this.color = 0xFF000000 | (RGB & 0x00FFFFFF);
        this.paint.setColor(this.color);
    }

    public void setColor(int red, int green, int blue) {
        setColor(((red & 0xFF) << 16) | ((green & 0xFF) << 8) | (blue & 0xFF));
    }

    public void setGrayScale(int value) {
        setColor(value, value, value);
    }

    public Font getFont() { return font; }
    public void setFont(Font font) {
        this.font = (font != null) ? font : Font.getDefaultFont();
    }

    public int getStrokeStyle() { return strokeStyle; }
    public void setStrokeStyle(int style) { this.strokeStyle = style; }

    public int getClipX() { return clipX; }
    public int getClipY() { return clipY; }
    public int getClipWidth() { return clipW; }
    public int getClipHeight() { return clipH; }

    public void setClip(int x, int y, int width, int height) {
        clipX = x; clipY = y; clipW = width; clipH = height;
        canvas.restoreToCount(baseSaveCount);
        canvas.save();
        canvas.translate(translateX, translateY);
        canvas.clipRect(x, y, x + width, y + height);
    }

    public void clipRect(int x, int y, int width, int height) {
        int x1 = Math.max(clipX, x);
        int y1 = Math.max(clipY, y);
        int x2 = Math.min(clipX + clipW, x + width);
        int y2 = Math.min(clipY + clipH, y + height);
        clipX = x1; clipY = y1;
        clipW = Math.max(0, x2 - x1);
        clipH = Math.max(0, y2 - y1);
        canvas.clipRect(x, y, x + width, y + height);
    }

    public void drawLine(int x1, int y1, int x2, int y2) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1f);
        canvas.drawLine(x1, y1, x2, y2, paint);
    }

    public void fillRect(int x, int y, int width, int height) {
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRect(x, y, x + width, y + height, paint);
    }

    public void drawRect(int x, int y, int width, int height) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1f);
        canvas.drawRect(x, y, x + width, y + height, paint);
    }

    public void drawRoundRect(int x, int y, int width, int height, int arcWidth, int arcHeight) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1f);
        canvas.drawRoundRect(new RectF(x, y, x + width, y + height), arcWidth / 2f, arcHeight / 2f, paint);
    }

    public void fillRoundRect(int x, int y, int width, int height, int arcWidth, int arcHeight) {
        paint.setStyle(Paint.Style.FILL);
        canvas.drawRoundRect(new RectF(x, y, x + width, y + height), arcWidth / 2f, arcHeight / 2f, paint);
    }

    public void fillArc(int x, int y, int width, int height, int startAngle, int arcAngle) {
        paint.setStyle(Paint.Style.FILL);
        canvas.drawArc(new RectF(x, y, x + width, y + height), -startAngle, -arcAngle, true, paint);
    }

    public void drawArc(int x, int y, int width, int height, int startAngle, int arcAngle) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1f);
        canvas.drawArc(new RectF(x, y, x + width, y + height), -startAngle, -arcAngle, false, paint);
    }

    public void fillTriangle(int x1, int y1, int x2, int y2, int x3, int y3) {
        paint.setStyle(Paint.Style.FILL);
        Path p = new Path();
        p.moveTo(x1, y1);
        p.lineTo(x2, y2);
        p.lineTo(x3, y3);
        p.close();
        canvas.drawPath(p, paint);
    }

    public void drawString(String str, int x, int y, int anchor) {
        if (str == null) return;
        Paint tp = font.paint;
        tp.setColor(color);
        float drawX = x;
        float drawY = y;
        if ((anchor & HCENTER) != 0) drawX -= tp.measureText(str) / 2f;
        else if ((anchor & RIGHT) != 0) drawX -= tp.measureText(str);
        Paint.FontMetrics fm = tp.getFontMetrics();
        if ((anchor & TOP) != 0) drawY -= fm.ascent;
        else if ((anchor & VCENTER) != 0) drawY -= (fm.ascent + fm.descent) / 2f;
        else if ((anchor & BOTTOM) != 0) drawY -= fm.descent;
        canvas.drawText(str, drawX, drawY, tp);
    }

    public void drawSubstring(String str, int offset, int len, int x, int y, int anchor) {
        if (str == null) return;
        drawString(str.substring(offset, offset + len), x, y, anchor);
    }

    public void drawChar(char character, int x, int y, int anchor) {
        drawString(String.valueOf(character), x, y, anchor);
    }

    public void drawChars(char[] data, int offset, int length, int x, int y, int anchor) {
        drawString(new String(data, offset, length), x, y, anchor);
    }

    public void drawImage(Image img, int x, int y, int anchor) {
        if (img == null) return;
        int w = img.getWidth();
        int h = img.getHeight();
        int dx = x;
        int dy = y;
        if ((anchor & HCENTER) != 0) dx -= w / 2;
        else if ((anchor & RIGHT) != 0) dx -= w;
        if ((anchor & VCENTER) != 0) dy -= h / 2;
        else if ((anchor & BOTTOM) != 0) dy -= h;
        canvas.drawBitmap(img.bitmap, dx, dy, null);
    }

    public void drawRegion(Image src, int x_src, int y_src, int width, int height, int transform, int x_dest, int y_dest, int anchor) {
        if (src == null) return;
        int outW = (transform >= 4) ? height : width;
        int outH = (transform >= 4) ? width : height;
        int dx = x_dest;
        int dy = y_dest;
        if ((anchor & HCENTER) != 0) dx -= outW / 2;
        else if ((anchor & RIGHT) != 0) dx -= outW;
        if ((anchor & VCENTER) != 0) dy -= outH / 2;
        else if ((anchor & BOTTOM) != 0) dy -= outH;

        if (transform == 0) {
            Rect s = new Rect(x_src, y_src, x_src + width, y_src + height);
            Rect d = new Rect(dx, dy, dx + width, dy + height);
            canvas.drawBitmap(src.bitmap, s, d, null);
            return;
        }

        canvas.save();
        canvas.translate(dx, dy);
        Matrix m = new Matrix();
        switch (transform) {
            case 2: // TRANS_MIRROR
                m.setScale(-1, 1);
                m.postTranslate(width, 0);
                break;
            case 1: // TRANS_MIRROR_ROT180
                m.setScale(1, -1);
                m.postTranslate(0, height);
                break;
            case 3: // TRANS_ROT180
                m.setRotate(180);
                m.postTranslate(width, height);
                break;
            case 5: // TRANS_ROT90
                m.setRotate(90);
                m.postTranslate(height, 0);
                break;
            case 6: // TRANS_ROT270
                m.setRotate(270);
                m.postTranslate(0, width);
                break;
            case 4: // TRANS_MIRROR_ROT270
                m.setScale(-1, 1);
                m.postRotate(270);
                break;
            case 7: // TRANS_MIRROR_ROT90
                m.setScale(-1, 1);
                m.postRotate(90);
                m.postTranslate(height, width);
                break;
        }
        canvas.concat(m);
        Rect s = new Rect(x_src, y_src, x_src + width, y_src + height);
        Rect d = new Rect(0, 0, width, height);
        canvas.drawBitmap(src.bitmap, s, d, null);
        canvas.restore();
    }

    public void drawRGB(int[] rgbData, int offset, int scanlength, int x, int y, int width, int height, boolean processAlpha) {
        // The virtual keypad highlight passes a packed buffer with a short row stride.
        if (scanlength > 0 && scanlength < width && rgbData.length - offset == (long) width * height) {
            scanlength = width;
        }
        canvas.drawBitmap(rgbData, offset, scanlength, x, y, width, height, processAlpha, null);
    }

    public void copyArea(int x_src, int y_src, int width, int height, int x_dest, int y_dest, int anchor) {}
}
