package com.katza.carspotter.network;

import android.graphics.Bitmap;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;

import com.katza.carspotter.models.CarScan;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

public class CarNetClient {

    private static final String TAG = "CarNetClient";
    private static final String ENDPOINT_URL =
            "https://api.carnet.ai/v2/mmg/detect?features=mmg,color,angle";
    private static final MediaType OCTET_STREAM =
            MediaType.parse("application/octet-stream");
    private static final int MIN_API_WIDTH_PX = 640;

    private final String apiKey;
    private final OkHttpClient httpClient;
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public interface RecognitionCallback {
        void onSuccess(@NonNull CarScan scan);
        void onError(@NonNull Exception error);
    }

    public CarNetClient(@NonNull String apiKey) {
        this.apiKey = apiKey.trim().replaceAll("^\"|\"$", "");
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .build();
    }

    public void recognizeCar(@NonNull Bitmap bitmap, @NonNull RecognitionCallback callback) {
        if (apiKey == null || apiKey.trim().isEmpty()) {
            callback.onError(new IllegalStateException("Missing CARNET_API_KEY"));
            return;
        }

        byte[] jpegBytes = bitmapToJpeg(prepareBitmapForApi(bitmap), 85);

        Request request = new Request.Builder()
                .url(ENDPOINT_URL)
                .addHeader("api-key", apiKey)
                .post(RequestBody.create(jpegBytes, OCTET_STREAM))
                .build();

        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                mainHandler.post(() -> callback.onError(e));
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) {
                try (ResponseBody body = response.body()) {
                    String rawJson = body != null ? body.string() : "";
                    Log.d(TAG, "HTTP " + response.code() + " rawJson=" + rawJson);

                    if (!response.isSuccessful()) {
                        mainHandler.post(() -> callback.onError(
                                new IllegalStateException("CarNet HTTP " + response.code() + ": " + rawJson)));
                        return;
                    }

                    CarScan parsed = parseResponse(rawJson);
                    mainHandler.post(() -> callback.onSuccess(parsed));
                } catch (Exception e) {
                    mainHandler.post(() -> callback.onError(e));
                }
            }
        });
    }

    public void shutdown() {
        httpClient.dispatcher().cancelAll();
        httpClient.connectionPool().evictAll();
    }

    private Bitmap prepareBitmapForApi(Bitmap source) {
        int width = source.getWidth();
        int height = source.getHeight();
        if (width <= 0 || height <= 0 || width >= MIN_API_WIDTH_PX) {
            return source;
        }
        float scale = (float) MIN_API_WIDTH_PX / (float) width;
        int targetW = Math.round(width * scale);
        int targetH = Math.round(height * scale);
        return Bitmap.createScaledBitmap(source, targetW, targetH, true);
    }

    private byte[] bitmapToJpeg(Bitmap bitmap, int quality) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out);
        return out.toByteArray();
    }

    private CarScan parseResponse(String json) throws Exception {
        JSONObject root = new JSONObject(json);
        if (!root.optBoolean("is_success", false)) {
            throw new IllegalStateException("CarNet reported is_success=false");
        }

        JSONArray detections = root.optJSONArray("detections");
        if (detections == null || detections.length() == 0) {
            throw new IllegalStateException("No vehicle detections returned");
        }

        JSONObject detection = detections.getJSONObject(0);
        for (int i = 0; i < detections.length(); i++) {
            JSONObject candidate = detections.getJSONObject(i);
            JSONObject status = candidate.optJSONObject("status");
            if (status != null && status.optBoolean("selected", false)) {
                detection = candidate;
                break;
            }
        }

        JSONObject status = detection.optJSONObject("status");
        boolean selected = status != null && status.optBoolean("selected", false);
        if (!selected) {
            String msg = status != null
                    ? status.optString("message", "Vehicle box was not selected")
                    : "Vehicle box was not selected";
            throw new IllegalStateException(msg);
        }

        String make = "";
        String model = "";
        String generation = "";
        double confidence = 0.0;

        JSONArray mmgArray = detection.optJSONArray("mmg");
        if (mmgArray != null && mmgArray.length() > 0) {
            JSONObject topMmg = mmgArray.getJSONObject(0);
            make = topMmg.optString("make_name", make);
            model = topMmg.optString("model_name", model);
            generation = topMmg.optString("generation_name", generation);
            confidence = topMmg.optDouble("probability", confidence);
        }

        String color = "";
        JSONArray colorArray = detection.optJSONArray("color");
        if (colorArray != null && colorArray.length() > 0) {
            color = colorArray.getJSONObject(0).optString("name", color);
        }

        return new CarScan(make, model, generation, color, confidence);
    }
}