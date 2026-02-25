package com.example.icarservice.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.icarservice.Database.AppDatabase;
import com.example.icarservice.R;
import com.example.icarservice.Manager.SessionManager;

public class ProfileActivity extends AppCompatActivity {

    private TextView tvProfileUsername, tvProfilePhone, tvUserId;
    private Button btnBack, btnLogout;
    private SessionManager sessionManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Скрыть ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        sessionManager = new SessionManager(this);

        initViews();
        loadUserData();
        setupBackButton();
        setupLogoutButton();
        loadUserStatistics();
    }

    private void initViews() {
        tvProfileUsername = findViewById(R.id.tvProfileUsername);
        tvProfilePhone = findViewById(R.id.tvProfilePhone);
        tvUserId = findViewById(R.id.tvUserId);
        btnBack = findViewById(R.id.btnBack);
        btnLogout = findViewById(R.id.btnLogout);
    }

    private void loadUserData() {
        if (sessionManager.isLoggedIn()) {
            String username = sessionManager.getUsername();
            String phone = sessionManager.getPhone();
            int userId = sessionManager.getUserId();

            if (tvProfileUsername != null) {
                tvProfileUsername.setText("Имя пользователя: " + username);
            }
            if (tvProfilePhone != null) {
                tvProfilePhone.setText("Телефон: " + phone);
            }
            if (tvUserId != null) {
                tvUserId.setText("ID пользователя: " + userId);
            }

            Log.d("ProfileActivity", "Загружены данные пользователя: " + username + ", ID: " + userId);
        } else {
            // Если пользователь не авторизован, показываем сообщение
            if (tvProfileUsername != null) {
                tvProfileUsername.setText("Пользователь не авторизован");
            }
            if (tvProfilePhone != null) {
                tvProfilePhone.setText("");
            }
            if (tvUserId != null) {
                tvUserId.setText("");
            }

            btnLogout.setEnabled(false);
        }
    }

    private void setupBackButton() {
        if (btnBack != null) {
            btnBack.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    finish(); // Закрываем активность профиля
                }
            });
        }
    }

    private void setupLogoutButton() {
        if (btnLogout != null) {
            btnLogout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showLogoutConfirmation();
                }
            });
        }
    }

    private void showLogoutConfirmation() {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Выход")
                .setMessage("Вы уверены, что хотите выйти из аккаунта?")
                .setPositiveButton("Выйти", (dialog, which) -> logout())
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void logout() {
        try {
            // Логируем выход
            Log.d("ProfileActivity", "Выход пользователя: " + sessionManager.getUsername());

            // Выход через SessionManager
            sessionManager.logout();

            // Завершаем MainActivity если она активна
            if (MainActivity.instance != null) {
                MainActivity.instance.finish();
            }

            // Показываем сообщение
            Toast.makeText(this, "Вы вышли из аккаунта", Toast.LENGTH_SHORT).show();

            // Возвращаемся к экрану авторизации
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();

        } catch (Exception e) {
            Log.e("ProfileActivity", "Ошибка при выходе: " + e.getMessage());
            Toast.makeText(this, "Ошибка при выходе", Toast.LENGTH_SHORT).show();
        }
    }
    private void loadUserStatistics() {
        new Thread(() -> {
            try {
                AppDatabase database = AppDatabase.getDatabase(this);
                int userId = sessionManager.getUserId();

                // Получаем количество автомобилей пользователя
                int carsCount = database.userDao().getCarCountByUserId(userId);

                // Получаем количество записей пользователя (если есть AppointmentDao)
                int appointmentsCount = 0;
                try {
                    appointmentsCount = database.appointmentDao().getAppointmentsByUser(userId).size();
                } catch (Exception e) {
                    Log.d("ProfileActivity", "AppointmentDao не доступен");
                }

                final int finalCarsCount = carsCount;
                final int finalAppointmentsCount = appointmentsCount;

                runOnUiThread(() -> {
                    TextView tvCarsCount = findViewById(R.id.tvCarsCount);
                    TextView tvAppointmentsCount = findViewById(R.id.tvAppointmentsCount);

                    if (tvCarsCount != null) {
                        tvCarsCount.setText(String.valueOf(finalCarsCount));
                    }
                    if (tvAppointmentsCount != null) {
                        tvAppointmentsCount.setText(String.valueOf(finalAppointmentsCount));
                    }
                });

            } catch (Exception e) {
                Log.e("ProfileActivity", "Ошибка загрузки статистики: " + e.getMessage());
            }
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Обновляем данные при возвращении на экран
        loadUserData();
    }
}