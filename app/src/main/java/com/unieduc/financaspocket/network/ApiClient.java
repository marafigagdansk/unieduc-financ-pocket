package com.unieduc.financaspocket.network;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Build;

import java.net.URI;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    private static final String PREFS_NAME = "financas_pocket_prefs";
    private static final String KEY_API_URL = "api_base_url";

    // No emulador Android, 10.0.2.2 aponta para o localhost da máquina host (Spring Boot na porta 8080)
    public static final String DEFAULT_BASE_URL = "http://10.0.2.2:8080/";

    private static Retrofit retrofit;
    private static String currentBaseUrl;

    public static String getBaseUrl(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String saved = prefs.getString(KEY_API_URL, DEFAULT_BASE_URL);
        String normalized = normalizeBaseUrl(saved);
        if (!normalized.equals(saved)) {
            prefs.edit().putString(KEY_API_URL, normalized).apply();
        }
        return normalized;
    }

    public static void saveBaseUrl(Context context, String url) {
        String normalized = normalizeBaseUrl(url);
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_API_URL, normalized).apply();
        retrofit = null;
        currentBaseUrl = null;
    }

    public static String getTransactionsEndpointDisplay(Context context) {
        return getBaseUrl(context) + "api/transactions";
    }

    private static boolean isEmulator() {
        return (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic"))
                || Build.FINGERPRINT.startsWith("generic")
                || Build.FINGERPRINT.startsWith("unknown")
                || Build.HARDWARE.contains("goldfish")
                || Build.HARDWARE.contains("ranchu")
                || Build.MODEL.contains("google_sdk")
                || Build.MODEL.contains("Emulator")
                || Build.MODEL.contains("Android SDK built for x86")
                || Build.MANUFACTURER.contains("Genymotion")
                || Build.PRODUCT.contains("sdk_gphone")
                || Build.PRODUCT.contains("emulator")
                || Build.PRODUCT.contains("simulator");
    }

    private static String normalizeBaseUrl(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return DEFAULT_BASE_URL;
        }
        String trimmed = raw.trim().replaceAll("\\s+", "");

        // Corrige casos onde a URL foi colada duplicada (ex: http://...http://...)
        int secondHttp = trimmed.indexOf("http://", 7);
        int secondHttps = trimmed.indexOf("https://", 8);
        int cutIndex = -1;
        if (secondHttp > 0 && secondHttps > 0) {
            cutIndex = Math.min(secondHttp, secondHttps);
        } else if (secondHttp > 0) {
            cutIndex = secondHttp;
        } else if (secondHttps > 0) {
            cutIndex = secondHttps;
        }
        if (cutIndex > 0) {
            trimmed = trimmed.substring(0, cutIndex);
        }

        if (!trimmed.startsWith("http://") && !trimmed.startsWith("https://")) {
            trimmed = "http://" + trimmed;
        }

        // Remove o sufixo /api/transactions caso o usuário informe a URL completa do endpoint
        trimmed = trimmed.replaceAll("/api/transactions/?$", "");

        try {
            URI uri = URI.create(trimmed);
            String scheme = uri.getScheme() != null ? uri.getScheme() : "http";
            String host = uri.getHost();
            int port = uri.getPort();

            if (host == null || host.isEmpty()) {
                return DEFAULT_BASE_URL;
            }

            // No emulador Android, localhost / 127.0.0.1 precisa apontar para 10.0.2.2 (PC host)
            if (isEmulator() && ("localhost".equalsIgnoreCase(host) || "127.0.0.1".equals(host))) {
                host = "10.0.2.2";
            }

            StringBuilder sb = new StringBuilder();
            sb.append(scheme).append("://").append(host);
            if (port != -1) {
                sb.append(":").append(port);
            }
            sb.append("/");
            return sb.toString();
        } catch (Exception e) {
            return DEFAULT_BASE_URL;
        }
    }

    public static TransactionApiService getService(Context context) {
        String baseUrl = getBaseUrl(context);
        if (retrofit == null || !baseUrl.equals(currentBaseUrl)) {
            HttpLoggingInterceptor logging = new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(15, TimeUnit.SECONDS)
                    .writeTimeout(15, TimeUnit.SECONDS)
                    .addInterceptor(logging)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(baseUrl)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
            currentBaseUrl = baseUrl;
        }
        return retrofit.create(TransactionApiService.class);
    }
}
