package app.paisen.ytfilter.extension.search;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Shader;
import android.os.Handler;
import android.os.Looper;
import android.util.LruCache;
import android.widget.ImageView;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Lightweight async circular avatar loader with in-memory LRU caching.
 */
public final class ChannelAvatarLoader {

    private static final LruCache<String, Bitmap> CACHE = new LruCache<>(64);
    private static final ExecutorService EXECUTOR = Executors.newFixedThreadPool(2);
    private static final Handler MAIN = new Handler(Looper.getMainLooper());

    private ChannelAvatarLoader() {
    }

    public static void loadInto(ImageView target, String urlString) {
        if (target == null) {
            return;
        }
        target.setTag(urlString);
        if (urlString == null || urlString.isEmpty()) {
            target.setImageBitmap(null);
            return;
        }

        Bitmap cached = CACHE.get(urlString);
        if (cached != null) {
            target.setImageBitmap(cached);
            return;
        }

        target.setImageBitmap(null);
        EXECUTOR.execute(() -> {
            Bitmap bmp = fetchCircularBitmap(urlString);
            if (bmp == null) {
                return;
            }
            CACHE.put(urlString, bmp);
            MAIN.post(() -> {
                if (urlString.equals(target.getTag())) {
                    target.setImageBitmap(bmp);
                }
            });
        });
    }

    private static Bitmap fetchCircularBitmap(String urlString) {
        HttpURLConnection conn = null;
        try {
            conn = (HttpURLConnection) new URL(urlString).openConnection();
            conn.setConnectTimeout(6_000);
            conn.setReadTimeout(6_000);
            try (InputStream in = conn.getInputStream()) {
                Bitmap raw = BitmapFactory.decodeStream(in);
                return raw != null ? toCircle(raw) : null;
            }
        } catch (Throwable ignored) {
            return null;
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private static Bitmap toCircle(Bitmap src) {
        int size = Math.min(src.getWidth(), src.getHeight());
        if (size <= 0) {
            return src;
        }
        Bitmap out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        BitmapShader shader = new BitmapShader(src, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP);
        paint.setShader(shader);
        float radius = size / 2f;
        canvas.drawCircle(radius, radius, radius, paint);
        return out;
    }
}
