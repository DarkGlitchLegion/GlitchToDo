package com.example.glitchtodo.accountability;

import android.os.Handler;
import android.os.Looper;
import com.example.glitchtodo.BuildConfig;
import org.json.JSONObject;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.io.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Optional coach text client. The endpoint is public configuration, never a credential. */
public final class AccountabilityClient {
    private static final ExecutorService IO = Executors.newSingleThreadExecutor();
    private AccountabilityClient() {}
    public interface Callback { void onResult(String message); }
    public static void request(String title, String type, int streak, int misses, int xp, Callback callback) {
        IO.execute(() -> {
            String result = "You missed “" + title + "”. Your streak has been reset. Complete it tomorrow to start again.";
            String base = BuildConfig.ACCOUNTABILITY_BASE_URL;
            try {
                if (base != null && base.startsWith("https://")) {
                    HttpURLConnection c = (HttpURLConnection) new URL(base + "/api/v1/accountability").openConnection();
                    c.setRequestMethod("POST"); c.setConnectTimeout(8000); c.setReadTimeout(12000); c.setDoOutput(true); c.setRequestProperty("Content-Type", "application/json");
                    JSONObject body = new JSONObject().put("task_title", title).put("type", type).put("status", "missed").put("streak", Math.max(0, streak)).put("missed_count", Math.max(0, misses)).put("xp", Math.max(0, xp));
                    try (OutputStream out = c.getOutputStream()) { out.write(body.toString().getBytes(StandardCharsets.UTF_8)); }
                    if (c.getResponseCode() == 200) { try (InputStream in = c.getInputStream(); ByteArrayOutputStream bytes = new ByteArrayOutputStream()) { byte[] b = new byte[1024]; int n; while ((n = in.read(b)) > 0) bytes.write(b, 0, n); JSONObject response = new JSONObject(new String(bytes.toByteArray(), StandardCharsets.UTF_8)); String message = response.optString("message", ""); String encouragement = response.optString("encouragement", ""); if (!message.isEmpty() && message.length() <= 500 && encouragement.length() <= 240) result = message + (encouragement.isEmpty() ? "" : "\n" + encouragement); } }
                    c.disconnect();
                }
            } catch (Exception ignored) { }
            String finalResult = result; new Handler(Looper.getMainLooper()).post(() -> callback.onResult(finalResult));
        });
    }
}
