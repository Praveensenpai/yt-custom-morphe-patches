package app.paisen.ytfilter.extension.storage;

import android.content.Context;
import android.net.Uri;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Helpers for reading and writing JSON blocklists via SAF URIs or HTTP(S) URLs.
 */
public final class FilterTransferHelper {

    private static final int MAX_BYTES = 2 * 1024 * 1024;
    private static final int TIMEOUT_MS = 10_000;

    private FilterTransferHelper() {
    }

    public static void writeUriText(Context context, Uri uri, String content) throws IOException {
        try (OutputStream out = context.getContentResolver().openOutputStream(uri, "wt")) {
            if (out == null) {
                throw new IOException("Unable to open destination file.");
            }
            out.write(content.getBytes(StandardCharsets.UTF_8));
        }
    }

    public static String readUriText(Context context, Uri uri) throws IOException {
        try (InputStream in = context.getContentResolver().openInputStream(uri)) {
            if (in == null) {
                throw new IOException("Unable to open selected file.");
            }
            return readStreamUtf8(in);
        }
    }

    public static String fetchUrlText(String urlString) throws IOException {
        String trimmed = urlString == null ? "" : urlString.trim();
        if (!trimmed.startsWith("https://") && !trimmed.startsWith("http://")) {
            throw new IOException("URL must start with http:// or https://");
        }
        HttpURLConnection conn = (HttpURLConnection) new URL(trimmed).openConnection();
        conn.setConnectTimeout(TIMEOUT_MS);
        conn.setReadTimeout(TIMEOUT_MS);
        conn.setInstanceFollowRedirects(true);
        conn.setRequestProperty("Accept", "application/json, text/plain");
        try {
            int code = conn.getResponseCode();
            if (code < 200 || code >= 300) {
                throw new IOException("HTTP " + code + " while fetching blocklist.");
            }
            try (InputStream in = conn.getInputStream()) {
                return readStreamUtf8(in);
            }
        } finally {
            conn.disconnect();
        }
    }

    private static String readStreamUtf8(InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[4096];
        int total = 0;
        int read;
        while ((read = in.read(buf)) != -1) {
            total += read;
            if (total > MAX_BYTES) {
                throw new IOException("Blocklist exceeds 2 MB size limit.");
            }
            out.write(buf, 0, read);
        }
        return out.toString(StandardCharsets.UTF_8.name());
    }
}
