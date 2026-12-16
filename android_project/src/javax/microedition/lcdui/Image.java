package javax.microedition.lcdui;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import java.io.IOException;
import java.io.InputStream;

public class Image {
    final Bitmap bitmap;
    private final boolean mutable;

    Image(Bitmap bitmap, boolean mutable) {
        this.bitmap = bitmap;
        this.mutable = mutable;
    }

    public static Image createImage(String name) throws IOException {
        if (name == null) throw new NullPointerException();
        String path = name.startsWith("/") ? name : "/" + name;
        InputStream is = Image.class.getResourceAsStream(path);
        if (is == null) {
            throw new IOException("Resource not found: " + name);
        }
        try {
            Bitmap bmp = BitmapFactory.decodeStream(is);
            if (bmp == null) throw new IOException("Failed to decode image: " + name);
            return new Image(bmp, false);
        } finally {
            try { is.close(); } catch (IOException ignored) {}
        }
    }

    public static Image createImage(InputStream stream) throws IOException {
        if (stream == null) throw new NullPointerException();
        Bitmap bmp = BitmapFactory.decodeStream(stream);
        if (bmp == null) throw new IOException("Failed to decode image from stream");
        return new Image(bmp, false);
    }

    public static Image createImage(byte[] imageData, int imageOffset, int imageLength) {
        Bitmap bmp = BitmapFactory.decodeByteArray(imageData, imageOffset, imageLength);
        if (bmp == null) throw new IllegalArgumentException("Failed to decode byte array");
        return new Image(bmp, false);
    }

    public static Image createImage(int width, int height) {
        Bitmap bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        return new Image(bmp, true);
    }

    public static Image createImage(Image source) {
        Bitmap bmp = source.bitmap.copy(Bitmap.Config.ARGB_8888, false);
        return new Image(bmp, false);
    }

    public static Image createImage(Image image, int x, int y, int width, int height, int transform) {
        Bitmap sub = Bitmap.createBitmap(image.bitmap, x, y, width, height);
        return new Image(sub, false);
    }

    public static Image createRGBImage(int[] rgb, int width, int height, boolean processAlpha) {
        Bitmap bmp = Bitmap.createBitmap(rgb, width, height, processAlpha ? Bitmap.Config.ARGB_8888 : Bitmap.Config.RGB_565);
        return new Image(bmp, false);
    }

    public Graphics getGraphics() {
        if (!mutable) throw new IllegalStateException("Image is immutable");
        return new Graphics(new android.graphics.Canvas(bitmap));
    }

    public int getWidth() { return bitmap.getWidth(); }
    public int getHeight() { return bitmap.getHeight(); }
    public boolean isMutable() { return mutable; }

    public void getRGB(int[] rgbData, int offset, int scanlength, int x, int y, int width, int height) {
        bitmap.getPixels(rgbData, offset, scanlength, x, y, width, height);
    }
}
