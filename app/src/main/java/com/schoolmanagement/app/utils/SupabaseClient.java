package com.schoolmanagement.app.utils;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import com.schoolmanagement.app.BuildConfig;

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

/**
 * Handles HTTP communication with the Supabase REST API using OkHttp.
 *
 * Security Note:
 * This class reads SUPABASE_URL and SUPABASE_ANON_KEY from BuildConfig
 * (which loads them from local.properties). Never use the service_role key
 * inside an Android application.
 */
public class SupabaseClient {

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");

    private static SupabaseClient instance;
    private final OkHttpClient httpClient;
    private final Handler mainHandler;

    public interface ApiCallback {
        void onSuccess(String responseBody);
        void onError(String errorMessage);
    }

    private SupabaseClient() {
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .writeTimeout(15, TimeUnit.SECONDS)
                .build();
        this.mainHandler = new Handler(Looper.getMainLooper());
    }

    public static synchronized SupabaseClient getInstance() {
        if (instance == null) {
            instance = new SupabaseClient();
        }
        return instance;
    }

    public boolean isConfigured() {
        String url = BuildConfig.SUPABASE_URL;
        String key = BuildConfig.SUPABASE_ANON_KEY;
        return url != null && !url.contains("YOUR_PROJECT_REF") && url.startsWith("http")
                && key != null && !key.contains("YOUR_SUPABASE_ANON_KEY") && !key.trim().isEmpty();
    }

    private String buildEndpointUrl(String pathAndQuery) {
        String baseUrl = BuildConfig.SUPABASE_URL;
        if (baseUrl.endsWith("/")) {
            baseUrl = baseUrl.substring(0, baseUrl.length() - 1);
        }
        return baseUrl + "/rest/v1/" + pathAndQuery;
    }

    private Request.Builder createRequestBuilder(String pathAndQuery) {
        return new Request.Builder()
                .url(buildEndpointUrl(pathAndQuery))
                .addHeader("apikey", BuildConfig.SUPABASE_ANON_KEY)
                .addHeader("Authorization", "Bearer " + BuildConfig.SUPABASE_ANON_KEY)
                .addHeader("Content-Type", "application/json")
                .addHeader("Accept", "application/json");
    }

    public void get(String pathAndQuery, ApiCallback callback) {
        if (!checkConfigured(callback)) return;
        Request request = createRequestBuilder(pathAndQuery).get().build();
        executeRequest(request, callback);
    }

    public void post(String pathAndQuery, String jsonBody, ApiCallback callback) {
        if (!checkConfigured(callback)) return;
        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request request = createRequestBuilder(pathAndQuery)
                .addHeader("Prefer", "return=representation")
                .post(body)
                .build();
        executeRequest(request, callback);
    }

    public void patch(String pathAndQuery, String jsonBody, ApiCallback callback) {
        if (!checkConfigured(callback)) return;
        RequestBody body = RequestBody.create(jsonBody, JSON);
        Request request = createRequestBuilder(pathAndQuery)
                .addHeader("Prefer", "return=representation")
                .patch(body)
                .build();
        executeRequest(request, callback);
    }

    public void delete(String pathAndQuery, ApiCallback callback) {
        if (!checkConfigured(callback)) return;
        Request request = createRequestBuilder(pathAndQuery).delete().build();
        executeRequest(request, callback);
    }

    private boolean checkConfigured(ApiCallback callback) {
        if (!isConfigured()) {
            postError(callback, "Supabase is not configured. Add supabase.url and supabase.anon.key to local.properties.");
            return false;
        }
        return true;
    }

    private void executeRequest(Request request, ApiCallback callback) {
        httpClient.newCall(request).enqueue(new Callback() {
            @Override
            public void onFailure(@NonNull Call call, @NonNull IOException e) {
                postError(callback, "Network error: " + e.getMessage());
            }

            @Override
            public void onResponse(@NonNull Call call, @NonNull Response response) throws IOException {
                try (ResponseBody responseBody = response.body()) {
                    String bodyText = responseBody != null ? responseBody.string() : "";
                    if (response.isSuccessful()) {
                        mainHandler.post(() -> callback.onSuccess(bodyText));
                    } else {
                        String message = "Server error (" + response.code() + ")";
                        if (!bodyText.isEmpty()) {
                            message += ": " + bodyText;
                        }
                        postError(callback, message);
                    }
                }
            }
        });
    }

    private void postError(ApiCallback callback, String message) {
        mainHandler.post(() -> callback.onError(message));
    }
}
