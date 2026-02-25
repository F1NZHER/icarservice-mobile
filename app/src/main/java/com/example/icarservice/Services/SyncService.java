package com.example.icarservice.Services;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.util.Log;

import androidx.annotation.Nullable;

import com.example.icarservice.Manager.SessionManager;
import com.example.icarservice.Manager.SyncManager;

public class SyncService extends Service {
    private static final String TAG = "SyncService";
    private SyncManager syncManager;
    private SessionManager sessionManager;

    @Override
    public void onCreate() {
        super.onCreate();
        syncManager = new SyncManager(this);
        sessionManager = new SessionManager(this);
        Log.d(TAG, "SyncService создан");
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        Log.d(TAG, "Запуск синхронизации");

        if (sessionManager.isLoggedIn()) {
            String token = sessionManager.getToken();
            if (token != null && !token.isEmpty()) {
                Log.d(TAG, "Токен найден, длина: " + token.length());
                Log.d(TAG, "Префикс токена: " + token.substring(0, Math.min(10, token.length())) + "...");

                // Запускаем синхронизацию в фоне
                new Thread(() -> {
                    syncManager.syncAllData();
                }).start();
            } else {
                Log.e(TAG, "ТОКЕН ОТСУТСТВУЕТ! Синхронизация отменена");
                stopSelf();
            }
        } else {
            Log.d(TAG, "Пользователь не авторизован, синхронизация не требуется");
            stopSelf();
        }

        // Не перезапускаем сервис автоматически
        return START_NOT_STICKY;
    }

    @Nullable
    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "SyncService остановлен");
    }
}