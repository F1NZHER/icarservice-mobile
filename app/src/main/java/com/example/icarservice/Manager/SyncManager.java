package com.example.icarservice.Manager;

import android.content.Context;
import android.util.Log;
import com.example.icarservice.Database.AppDatabase;
import com.example.icarservice.Database.Promotion;
import com.example.icarservice.Database.Service;
import com.example.icarservice.Database.ServiceStation;
import com.example.icarservice.Models.ApiResponseWrapper;
import com.example.icarservice.Network.ApiService;
import com.example.icarservice.Network.RetrofitClient;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import retrofit2.Response;

public class SyncManager {
    private static final String TAG = "SyncManager";
    private Context context;
    private ApiService apiService;
    private SessionManager sessionManager;
    private AppDatabase database;
    private ExecutorService executorService;
    private SyncListener syncListener;

    public interface SyncListener {
        void onSyncStarted();
        void onSyncProgress(String message);
        void onSyncCompleted(boolean success, String message);
    }

    public SyncManager(Context context) {
        this.context = context;
        this.apiService = RetrofitClient.getInstance().getApiService();
        this.sessionManager = new SessionManager(context);
        this.database = AppDatabase.getDatabase(context); // Исправлено: getDatabase вместо getInstance
        this.executorService = Executors.newSingleThreadExecutor();
    }

    public void setSyncListener(SyncListener listener) {
        this.syncListener = listener;
    }

    // ============= ПУБЛИЧНЫЕ МЕТОДЫ (без параметров) =============

    public void syncAllData() {
        if (syncListener != null) {
            syncListener.onSyncStarted();
        }

        String token = "Bearer " + sessionManager.getToken();
        long lastSync = sessionManager.getLastSyncTime();

        executorService.execute(() -> {
            try {
                // Синхронизация услуг
                if (syncListener != null) {
                    syncListener.onSyncProgress("Синхронизация услуг...");
                }
                performSyncServices(token, lastSync); // Переименовано

                // Синхронизация акций
                if (syncListener != null) {
                    syncListener.onSyncProgress("Синхронизация акций...");
                }
                performSyncPromotions(token, lastSync); // Переименовано

                // Синхронизация станций
                if (syncListener != null) {
                    syncListener.onSyncProgress("Синхронизация СТО...");
                }
                performSyncStations(token, lastSync); // Переименовано

                // Обновляем время последней синхронизации
                sessionManager.setLastSyncTime(System.currentTimeMillis());

                if (syncListener != null) {
                    syncListener.onSyncCompleted(true, "Синхронизация завершена");
                }

            } catch (Exception e) {
                Log.e(TAG, "Ошибка синхронизации: " + e.getMessage());
                if (syncListener != null) {
                    syncListener.onSyncCompleted(false, "Ошибка: " + e.getMessage());
                }
            }
        });
    }

    public void syncServices() {
        if (syncListener != null) {
            syncListener.onSyncStarted();
            syncListener.onSyncProgress("Синхронизация услуг...");
        }

        String token = "Bearer " + sessionManager.getToken();
        long lastSync = sessionManager.getLastSyncTime();

        executorService.execute(() -> {
            try {
                performSyncServices(token, lastSync);
                sessionManager.setLastSyncTime(System.currentTimeMillis());
                if (syncListener != null) {
                    syncListener.onSyncCompleted(true, "Услуги синхронизированы");
                }
            } catch (Exception e) {
                Log.e(TAG, "Ошибка синхронизации услуг: " + e.getMessage());
                if (syncListener != null) {
                    syncListener.onSyncCompleted(false, "Ошибка синхронизации услуг");
                }
            }
        });
    }

    public void syncPromotions() {
        if (syncListener != null) {
            syncListener.onSyncStarted();
            syncListener.onSyncProgress("Синхронизация акций...");
        }

        String token = "Bearer " + sessionManager.getToken();
        long lastSync = sessionManager.getLastSyncTime();

        executorService.execute(() -> {
            try {
                performSyncPromotions(token, lastSync);
                sessionManager.setLastSyncTime(System.currentTimeMillis());
                if (syncListener != null) {
                    syncListener.onSyncCompleted(true, "Акции синхронизированы");
                }
            } catch (Exception e) {
                Log.e(TAG, "Ошибка синхронизации акций: " + e.getMessage());
                if (syncListener != null) {
                    syncListener.onSyncCompleted(false, "Ошибка синхронизации акций");
                }
            }
        });
    }

    public void syncStations() {
        if (syncListener != null) {
            syncListener.onSyncStarted();
            syncListener.onSyncProgress("Синхронизация СТО...");
        }

        String token = "Bearer " + sessionManager.getToken();
        long lastSync = sessionManager.getLastSyncTime();

        executorService.execute(() -> {
            try {
                performSyncStations(token, lastSync);
                sessionManager.setLastSyncTime(System.currentTimeMillis());
                if (syncListener != null) {
                    syncListener.onSyncCompleted(true, "СТО синхронизированы");
                }
            } catch (Exception e) {
                Log.e(TAG, "Ошибка синхронизации СТО: " + e.getMessage());
                if (syncListener != null) {
                    syncListener.onSyncCompleted(false, "Ошибка синхронизации СТО");
                }
            }
        });
    }

    // ============= ПРИВАТНЫЕ МЕТОДЫ (с параметрами) =============

    private void performSyncServices(String token, long lastSync) {
        try {
            Response<ApiResponseWrapper<List<Service>>> response =
                    apiService.getServices(token, lastSync).execute();

            if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                List<Service> services = response.body().getData();
                if (services != null && !services.isEmpty()) {
                    // Очищаем старые данные и вставляем новые
                    database.serviceDao().deleteAll();
                    database.serviceDao().insertAll(services);
                    Log.d(TAG, "Синхронизировано услуг: " + services.size());
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Ошибка синхронизации услуг: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private void performSyncPromotions(String token, long lastSync) {
        try {
            Response<ApiResponseWrapper<List<Promotion>>> response =
                    apiService.getPromotions(token, lastSync).execute();

            if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                List<Promotion> promotions = response.body().getData();
                if (promotions != null && !promotions.isEmpty()) {
                    database.promotionDao().deleteAll();
                    database.promotionDao().insertAll(promotions);
                    Log.d(TAG, "Синхронизировано акций: " + promotions.size());
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Ошибка синхронизации акций: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }

    private void performSyncStations(String token, long lastSync) {
        try {
            Response<ApiResponseWrapper<List<ServiceStation>>> response =
                    apiService.getStations(token, lastSync).execute();

            if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                List<ServiceStation> stations = response.body().getData();
                if (stations != null && !stations.isEmpty()) {
                    database.serviceStationDao().deleteAll();
                    database.serviceStationDao().insertAll(stations);
                    Log.d(TAG, "Синхронизировано станций: " + stations.size());
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Ошибка синхронизации станций: " + e.getMessage());
            throw new RuntimeException(e);
        }
    }
}