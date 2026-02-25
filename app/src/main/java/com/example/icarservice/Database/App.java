package com.example.icarservice.Database;

import android.app.Application;
import android.util.Log;

import com.example.icarservice.BuildConfig;
import com.yandex.mapkit.MapKitFactory;

public class App extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        // Проверяем, что ключ не пустой
        String apiKey = BuildConfig.MAPKIT_API_KEY;
        Log.d("App", "MAPKIT_API_KEY from BuildConfig: " + (apiKey.isEmpty() ? "EMPTY!!!" : "OK"));

        if (apiKey.isEmpty()) {
            Log.e("App", "CRITICAL: API key is empty! Check local.properties and build.gradle");

        }

        // Устанавливаем API ключ
        MapKitFactory.setApiKey(apiKey);
        Log.d("App", "API key set successfully");

        // Инициализируем MapKit
        MapKitFactory.initialize(this);
        Log.d("App", "MapKit initialized successfully");
    }
}
