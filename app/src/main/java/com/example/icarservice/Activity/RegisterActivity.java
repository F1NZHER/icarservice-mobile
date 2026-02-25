package com.example.icarservice.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.icarservice.Manager.SessionManager;
import com.example.icarservice.Models.RegisterResponse;
import com.example.icarservice.Network.ApiService;
import com.example.icarservice.Network.RegisterRequest;
import com.example.icarservice.Network.RetrofitClient;
import com.example.icarservice.R;
import com.example.icarservice.Utils.PhoneMaskWatcher;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends AppCompatActivity {

    private EditText etName, etEmail, etPhone, etPassword, etConfirmPassword;
    private Button btnRegister;
    private TextView tvLoginLink, tvError;
    private SessionManager sessionManager;
    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        sessionManager = new SessionManager(this);
        apiService = RetrofitClient.getInstance().getApiService();

        initViews();
        setupListeners();
    }

    private void initViews() {
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        tvLoginLink = findViewById(R.id.tvLoginLink);
        tvError = findViewById(R.id.tvError);

        etPhone.addTextChangedListener(new PhoneMaskWatcher(etPhone));
    }

    private void setupListeners() {
        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptRegistration();
            }
        });

        tvLoginLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    private void attemptRegistration() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String confirmPassword = etConfirmPassword.getText().toString().trim();

        if (validateInput(name, email, phone, password, confirmPassword)) {
            performRegistration(name, email, phone, password);
        }
    }

    private boolean validateInput(String name, String email, String phone,
                                  String password, String confirmPassword) {
        if (TextUtils.isEmpty(name)) {
            showError("Введите имя");
            return false;
        }

        if (TextUtils.isEmpty(email)) {
            showError("Введите email");
            return false;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError("Введите корректный email");
            return false;
        }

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

        if (password.length() < 4) {
            showError("Пароль должен быть не менее 4 символов");
            return false;
        }

        if (!password.equals(confirmPassword)) {
            showError("Пароли не совпадают");
            return false;
        }

        return true;
    }

    private void performRegistration(String name, String email, String phone, String password) {
        String cleanPhone = PhoneMaskWatcher.getCleanNumber(etPhone);

        btnRegister.setEnabled(false);
        btnRegister.setText("Регистрация...");
        tvError.setVisibility(View.GONE);

        RegisterRequest request = new RegisterRequest(name, email, cleanPhone, password);

        apiService.register(request).enqueue(new Callback<RegisterResponse>() {
            @Override
            public void onResponse(Call<RegisterResponse> call, Response<RegisterResponse> response) {
                btnRegister.setEnabled(true);
                btnRegister.setText("Зарегистрироваться");

                if (response.isSuccessful() && response.body() != null) {
                    RegisterResponse registerResponse = response.body();

                    if (registerResponse.isSuccess()) {
                        RegisterResponse.RegisterData data = registerResponse.getData();

                        sessionManager.createLoginSession(
                                data.getUserId(),
                                data.getUsername(),
                                data.getEmail(),
                                data.getPhone(),
                                data.getRole(),
                                data.getToken(),
                                data.isEmailVerified()
                        );

                        Toast.makeText(RegisterActivity.this,
                                registerResponse.getMessage(), Toast.LENGTH_LONG).show();

                        Intent intent = new Intent(RegisterActivity.this,
                                EmailVerificationActivity.class);
                        intent.putExtra("email", data.getEmail());
                        startActivity(intent);
                        finish();

                    } else {
                        showError(registerResponse.getMessage());
                    }
                } else {
                    showError("Ошибка сервера. Попробуйте позже.");
                }
            }

            @Override
            public void onFailure(Call<RegisterResponse> call, Throwable t) {
                btnRegister.setEnabled(true);
                btnRegister.setText("Зарегистрироваться");
                showError("Ошибка сети: " + t.getMessage());
                Log.e("RegisterActivity", "Ошибка: " + t.getMessage());
            }
        });
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }
}