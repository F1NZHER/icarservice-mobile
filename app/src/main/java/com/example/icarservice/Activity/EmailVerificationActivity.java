package com.example.icarservice.Activity;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.icarservice.Manager.SessionManager;
import com.example.icarservice.Models.BaseResponse;
import com.example.icarservice.Network.ApiService;
import com.example.icarservice.Network.ResendVerificationRequest;
import com.example.icarservice.Network.RetrofitClient;
import com.example.icarservice.Network.VerifyEmailRequest;
import com.example.icarservice.R;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EmailVerificationActivity extends AppCompatActivity {

    private EditText etCode;
    private Button btnVerify;
    private TextView tvError, tvResend, tvTimer, tvInfo;
    private String email;
    private ApiService apiService;
    private SessionManager sessionManager;
    private CountDownTimer countDownTimer;
    private boolean canResend = false;
    private static final long RESEND_TIMEOUT = 60000; // 60 секунд

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_email_verification);

        email = getIntent().getStringExtra("email");
        if (email == null || email.isEmpty()) {
            Toast.makeText(this, "Ошибка: email не указан", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        apiService = RetrofitClient.getInstance().getApiService();
        sessionManager = new SessionManager(this);

        initViews();
        setupListeners();
        startResendTimer();

        tvInfo.setText(String.format("Мы отправили код подтверждения на\n%s", email));
    }

    private void initViews() {
        etCode = findViewById(R.id.etVerificationCode);
        btnVerify = findViewById(R.id.btnVerify);
        tvError = findViewById(R.id.tvError);
        tvResend = findViewById(R.id.tvResend);
        tvTimer = findViewById(R.id.tvTimer);
        tvInfo = findViewById(R.id.tvInfo);

        tvResend.setEnabled(false);
        tvResend.setAlpha(0.5f);
    }

    private void setupListeners() {
        btnVerify.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                verifyCode();
            }
        });

        tvResend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (canResend) {
                    resendCode();
                }
            }
        });
    }

    private void verifyCode() {
        String code = etCode.getText().toString().trim();

        if (TextUtils.isEmpty(code)) {
            showError("Введите код подтверждения");
            return;
        }

        if (code.length() != 6) {
            showError("Код должен содержать 6 цифр");
            return;
        }

        btnVerify.setEnabled(false);
        btnVerify.setText("Проверка...");
        tvError.setVisibility(View.GONE);

        VerifyEmailRequest request = new VerifyEmailRequest(email, code);

        apiService.verifyEmail(request).enqueue(new Callback<BaseResponse>() {
            @Override
            public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                btnVerify.setEnabled(true);
                btnVerify.setText("Подтвердить");

                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse baseResponse = response.body();

                    if (baseResponse.isSuccess()) {
                        sessionManager.setEmailVerified(true);

                        Toast.makeText(EmailVerificationActivity.this,
                                "Email успешно подтвержден!", Toast.LENGTH_LONG).show();

                        Intent intent = new Intent(EmailVerificationActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();

                    } else {
                        showError(baseResponse.getMessage());
                    }
                } else {
                    showError("Ошибка сервера. Попробуйте позже.");
                }
            }

            @Override
            public void onFailure(Call<BaseResponse> call, Throwable t) {
                btnVerify.setEnabled(true);
                btnVerify.setText("Подтвердить");
                showError("Ошибка сети: " + t.getMessage());
            }
        });
    }

    private void resendCode() {
        if (!canResend) return;

        tvResend.setEnabled(false);
        tvResend.setAlpha(0.5f);
        canResend = false;

        ResendVerificationRequest request = new ResendVerificationRequest(email);

        apiService.resendVerification(request).enqueue(new Callback<BaseResponse>() {
            @Override
            public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    BaseResponse baseResponse = response.body();

                    if (baseResponse.isSuccess()) {
                        Toast.makeText(EmailVerificationActivity.this,
                                "Код отправлен повторно", Toast.LENGTH_SHORT).show();
                        startResendTimer();
                    } else {
                        showError(baseResponse.getMessage());
                        enableResend();
                    }
                } else {
                    showError("Ошибка сервера");
                    enableResend();
                }
            }

            @Override
            public void onFailure(Call<BaseResponse> call, Throwable t) {
                showError("Ошибка сети: " + t.getMessage());
                enableResend();
            }
        });
    }

    private void startResendTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        countDownTimer = new CountDownTimer(RESEND_TIMEOUT, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long seconds = millisUntilFinished / 1000;
                tvTimer.setText(String.format("Повторная отправка через %d сек", seconds));
            }

            @Override
            public void onFinish() {
                enableResend();
            }
        }.start();
    }

    private void enableResend() {
        tvTimer.setText("");
        tvResend.setEnabled(true);
        tvResend.setAlpha(1.0f);
        canResend = true;
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}