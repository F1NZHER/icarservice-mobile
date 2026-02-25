package com.example.icarservice.Network;

import android.content.Context;

import com.example.icarservice.Manager.SessionManager;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class AuthInterceptor implements Interceptor {
    private SessionManager sessionManager;

    public AuthInterceptor(Context context) {
        this.sessionManager = new SessionManager(context);
    }

    @Override
    public Response intercept(Chain chain) throws IOException {
        Request originalRequest = chain.request();

        // Добавляем токен только для запросов к нашему API
        if (originalRequest.url().host().contains("10.0.2.2") ||
                originalRequest.url().host().contains("localhost")) {

            String token = sessionManager.getToken();

            if (token != null && !token.isEmpty()) {
                Request newRequest = originalRequest.newBuilder()
                        .header("Authorization", "Bearer " + token)
                        .build();
                return chain.proceed(newRequest);
            }
        }

        return chain.proceed(originalRequest);
    }
}