package com.example.icarservice.Activity;

import static androidx.fragment.app.FragmentManager.TAG;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.icarservice.Manager.SessionManager;
import com.example.icarservice.Models.LoginResponse;
import com.example.icarservice.Network.ApiService;
import com.example.icarservice.Network.LoginRequest;
import com.example.icarservice.Network.RetrofitClient;
import com.example.icarservice.R;
import com.example.icarservice.Utils.PhoneMaskWatcher;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends AppCompatActivity {

    private EditText etPhone, etPassword;
    private Button btnLogin;
    private TextView tvError, tvRegisterLink;
    private SessionManager sessionManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        sessionManager = new SessionManager(this);
        apiService = RetrofitClient.getInstance().getApiService();

        if (sessionManager.isLoggedIn() && sessionManager.isEmailVerified()) {
            navigateToMainActivity();
            return;
        }

        initViews();
        setupListeners();
    }

    private void initViews() {
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvError = findViewById(R.id.tvError);
        tvRegisterLink = findViewById(R.id.tvRegisterLink);

        etPhone.addTextChangedListener(new PhoneMaskWatcher(etPhone));
    }

    private void setupListeners() {
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptLogin();
            }
        });

        tvRegisterLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
            }
        });
    }

    private void attemptLogin() {
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (validateInput(phone, password)) {
            performLogin(phone, password);
        }
    }

    private boolean validateInput(String phone, String password) {
        if (TextUtils.isEmpty(phone)) {
            showError("Введите номер телефона");
            return false;
        }

        String cleanPhone = PhoneMaskWatcher.getCleanNumber(etPhone);
        if (cleanPhone.length() < 11) {
            showError("Номер телефона должен содержать 10 цифр после +7");
            return false;
        }

        if (TextUtils.isEmpty(password)) {
            showError("Введите пароль");
            return false;
        }

        return true;
    }

    private void performLogin(String phone, String password) {
        String cleanPhone = PhoneMaskWatcher.getCleanNumber(etPhone);

        btnLogin.setEnabled(false);
        btnLogin.setText("Вход...");
        tvError.setVisibility(View.GONE);

        LoginRequest request = new LoginRequest(cleanPhone, password);

        apiService.login(request).enqueue(new Callback<LoginResponse>() {
            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {
                btnLogin.setEnabled(true);
                btnLogin.setText("Войти");

                if (response.isSuccessful() && response.body() != null) {
                    LoginResponse loginResponse = response.body();

                    if (loginResponse.isSuccess()) {
                        LoginResponse.LoginData data = loginResponse.getData();

                        // ПРОВЕРЯЕМ, ЧТО ТОКЕН ПРИШЕЛ
                        Log.d(TAG, "Токен от сервера: " + data.getToken());
                        Log.d(TAG, "Длина токена: " + data.getToken().length());

                        // Сохраняем сессию
                        sessionManager.createLoginSession(
                                data.getUserId(),
                                data.getUsername(),
                                data.getEmail(),
                                data.getPhone(),
                                data.getRole(),
                                data.getToken(),
                                data.isEmailVerified()
                        );

                        // ПРОВЕРЯЕМ, ЧТО ТОКЕН СОХРАНИЛСЯ
                        String savedToken = sessionManager.getToken();
                        Log.d(TAG, "Сохраненный токен: " + (savedToken != null ? savedToken.substring(0, Math.min(20, savedToken.length())) : "null"));

                        Toast.makeText(LoginActivity.this,
                                "Добро пожаловать, " + data.getUsername() + "!",
                                Toast.LENGTH_SHORT).show();

                        navigateToMainActivity();

                    } else {
                        // Проверяем, нужно ли подтверждение email
                        if (loginResponse.getData() != null &&
                                loginResponse.getData().isNeedVerification()) {

                            Intent intent = new Intent(LoginActivity.this,
                                    EmailVerificationActivity.class);
                            intent.putExtra("email", loginResponse.getData().getEmail());
                            startActivity(intent);
                        } else {
                            showError(loginResponse.getMessage());
                        }
                    }
                } else {
                    showError("Ошибка сервера. Попробуйте позже.");
                }
            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {
                btnLogin.setEnabled(true);
                btnLogin.setText("Войти");
                showError("Ошибка сети: " + t.getMessage());
                Log.e(TAG, "Ошибка: " + t.getMessage());
            }
        });
    }

    private void navigateToMainActivity() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }
}