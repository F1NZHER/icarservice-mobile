package com.example.icarservice.Initializer;

import android.content.Context;
import android.os.AsyncTask;
import android.util.Log;

import com.example.icarservice.Database.AppDatabase;

public class DatabaseInitializer {

    private static final String TAG = "DatabaseInitializer";
    private static boolean isInitializing = false;

    public static void initializeDatabase(Context context) {
        if (isInitializing) {
            Log.d(TAG, "Инициализация уже выполняется...");
            return;
        }

        isInitializing = true;
        AsyncTask.execute(() -> {
            try {
                AppDatabase database = AppDatabase.getDatabase(context);

                // Инициализируем СТО
                ServiceStationInitializer.initialize(database.serviceStationDao());

                // Инициализируем услуги
                ServiceInitializer.initialize(database.serviceDao());

                Log.d(TAG, "База данных успешно инициализирована");

            } catch (Exception e) {
                Log.e(TAG, "Ошибка инициализации базы данных: " + e.getMessage());
                e.printStackTrace();
            } finally {
                isInitializing = false;
            }
        });
    }

    public static void initializeServiceStationsOnly(Context context) {
        AsyncTask.execute(() -> {
            try {
                AppDatabase database = AppDatabase.getDatabase(context);
                ServiceStationInitializer.initialize(database.serviceStationDao());
                Log.d(TAG, "СТО успешно инициализированы");
            } catch (Exception e) {
                Log.e(TAG, "Ошибка инициализации СТО: " + e.getMessage());
            }
        });
    }

    public static boolean isInitializing() {
        return isInitializing;
    }
}