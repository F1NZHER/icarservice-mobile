package com.example.icarservice.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.example.icarservice.Fragment.AdminFragment;
import com.example.icarservice.Fragment.FeedbackFragment;
import com.example.icarservice.Fragment.HomeFragment;
import com.example.icarservice.Fragment.MapFragment;
import com.example.icarservice.Fragment.MyCarsFragment;
import com.example.icarservice.Fragment.RecommendationsFragment;
import com.example.icarservice.Fragment.UsersManagementFragment;
import com.example.icarservice.Initializer.DatabaseInitializer;
import com.example.icarservice.R;
import com.example.icarservice.Manager.SessionManager;
import com.example.icarservice.Services.SyncService;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private TextView usernameTextView;
    private ImageView profileImageView;
    private BottomNavigationView bottomNavigationView;
    private SessionManager sessionManager;

    private static final String CURRENT_FRAGMENT_KEY = "current_fragment";
    private int currentFragmentId = R.id.navigation_home;

    public static MainActivity instance;
    private boolean syncStarted = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn()) {
            goToLoginActivity();
            return;
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        setContentView(R.layout.activity_main);

        instance = this;

        if (savedInstanceState != null) {
            currentFragmentId = savedInstanceState.getInt(CURRENT_FRAGMENT_KEY, R.id.navigation_home);
        }

        initViews();
        displayUserData();
        setupBottomNavigation();
        setupProfileImageClick();
        initializeDatabase();

        if (savedInstanceState == null) {
            // Загружаем HomeFragment по умолчанию
            loadFragment(new HomeFragment());
        } else {
            bottomNavigationView.setSelectedItemId(currentFragmentId);
        }

        // Запускаем синхронизацию с задержкой
        startSyncWithDelay();

        Log.d("MainActivity", "Пользователь: " + sessionManager.getUsername() + ", ID: " + sessionManager.getUserId());
        debugToken(); // Добавляем отладку токена
    }

    private void debugToken() {
        String token = sessionManager.getToken();
        Log.d("MainActivity", "========== ТОКЕН В MAINACTIVITY ==========");
        Log.d("MainActivity", "isLoggedIn: " + sessionManager.isLoggedIn());
        Log.d("MainActivity", "isAdmin: " + sessionManager.isAdmin());
        Log.d("MainActivity", "Token exists: " + (token != null && !token.isEmpty()));
        if (token != null && !token.isEmpty()) {
            Log.d("MainActivity", "Token length: " + token.length());
            Log.d("MainActivity", "Token preview: " + token.substring(0, Math.min(20, token.length())));
        }
        Log.d("MainActivity", "=========================================");
    }

    private void startSyncWithDelay() {
        if (!syncStarted) {
            syncStarted = true;
            Log.d("MainActivity", "Запланирован запуск SyncService через 3 секунды");

            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (!isFinishing() && !isDestroyed()) {
                    Log.d("MainActivity", "Запуск SyncService");
                    Intent syncIntent = new Intent(MainActivity.this, SyncService.class);
                    startService(syncIntent);
                }
            }, 3000); // Задержка 3 секунды
        }
    }

    private void initializeDatabase() {
        if (!DatabaseInitializer.isInitializing()) {
            DatabaseInitializer.initializeDatabase(this);
        } else {
            Log.d("MainActivity", "Инициализация БД уже выполняется...");
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(CURRENT_FRAGMENT_KEY, currentFragmentId);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        instance = null;
    }

    private void initViews() {
        usernameTextView = findViewById(R.id.usernameTextView);
        profileImageView = findViewById(R.id.profile_image_view);
        bottomNavigationView = findViewById(R.id.bottom_navigation);
    }

    private void setupBottomNavigation() {
        if (bottomNavigationView != null) {
            bottomNavigationView.getMenu().clear();

            if (sessionManager.isAdmin()) {
                bottomNavigationView.inflateMenu(R.menu.bottom_nav_menu_admin);
            } else {
                bottomNavigationView.inflateMenu(R.menu.bottom_nav_menu_client);
            }

            bottomNavigationView.setOnItemSelectedListener(navListener);
            bottomNavigationView.setSelectedItemId(currentFragmentId);
        } else {
            Log.e("MainActivity", "bottomNavigationView is null");
        }
    }

    private BottomNavigationView.OnItemSelectedListener navListener =
            new BottomNavigationView.OnItemSelectedListener() {
                @Override
                public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                    int itemId = item.getItemId();
                    Fragment selectedFragment = null;

                    if (itemId == R.id.navigation_home) {
                        selectedFragment = new HomeFragment();
                    } else if (itemId == R.id.navigation_my_cars) {
                        if (!sessionManager.isAdmin()) {
                            selectedFragment = new MyCarsFragment();
                        } else {
                            Toast.makeText(MainActivity.this,
                                    "Для администратора управление авто доступно через профиль пользователя",
                                    Toast.LENGTH_SHORT).show();
                        }
                    } else if (itemId == R.id.navigation_recommendations) {
                        if (sessionManager.isAdmin()) {
                            selectedFragment = new UsersManagementFragment();
                            // Для UsersManagementFragment дополнительная проверка токена
                            checkTokenBeforeLoading();
                        } else {
                            selectedFragment = new RecommendationsFragment();
                        }
                    } else if (itemId == R.id.navigation_map) {
                        selectedFragment = new MapFragment();
                    } else if (itemId == R.id.navigation_feedback) {
                        if (!sessionManager.isAdmin()) {
                            selectedFragment = new FeedbackFragment();
                        }
                    } else if (itemId == R.id.navigation_admin) {
                        if (sessionManager.isAdmin()) {
                            selectedFragment = new AdminFragment();
                        }
                    }

                    if (selectedFragment != null) {
                        loadFragment(selectedFragment);
                        currentFragmentId = itemId;
                    }
                    return true;
                }
            };

    private void checkTokenBeforeLoading() {
        String token = sessionManager.getToken();
        Log.d("MainActivity", "Проверка токена перед загрузкой UsersManagementFragment:");
        Log.d("MainActivity", "Token: " + (token != null ? "присутствует (" + token.length() + " символов)" : "отсутствует"));
    }

    private void loadFragment(Fragment fragment) {
        if (fragment != null && !isFinishing() && !isDestroyed()) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
        }
    }

    private void goToLoginActivity() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!isFinishing() && !isDestroyed()) {
            displayUserData();
        }
    }

    private void displayUserData() {
        if (usernameTextView != null && !isFinishing() && !isDestroyed()) {
            String username = sessionManager.getUsername();
            usernameTextView.setText("Логин: " + (username.isEmpty() ? "Гость" : username));
        } else {
            Log.e("MainActivity", "Cannot display username - activity is finishing or destroyed");
        }
    }

    private void setupProfileImageClick() {
        if (profileImageView != null) {
            profileImageView.setOnClickListener(v -> {
                if (!isFinishing() && !isDestroyed()) {
                    Intent profileIntent = new Intent(MainActivity.this, ProfileActivity.class);
                    startActivity(profileIntent);
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                }
            });
        } else {
            Log.e("MainActivity", "profileImageView is null");
        }
    }
}