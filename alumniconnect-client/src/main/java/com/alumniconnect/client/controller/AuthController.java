package com.alumniconnect.client.controller;

import com.alumniconnect.client.app.AppSession;
import com.alumniconnect.client.model.AuthResponse;
import com.alumniconnect.client.service.ApiClient;
import com.alumniconnect.client.service.AuthApiService;
import com.alumniconnect.client.util.AsyncRunner;

import java.util.Map;
import java.util.function.Consumer;

public class AuthController {

    private final AuthApiService authApiService = new AuthApiService();

    public void checkServerHealth(Consumer<Boolean> callback) {
        AsyncRunner.run(() -> {
            Map<?, ?> res = ApiClient.getInstance().get("/api/health", Map.class);
            return "UP".equals(res.get("status"));
        }, callback, err -> callback.accept(false));
    }

    public void login(String serverUrl, String email, String password,
                      Consumer<AuthResponse> onSuccess, Consumer<Throwable> onError) {
        if (serverUrl != null && !serverUrl.isBlank()) {
            AppSession.getInstance().setBaseUrl(serverUrl.trim().replaceAll("/+$", ""));
        }
        AsyncRunner.run(() -> authApiService.login(email.trim(), password), onSuccess, onError);
    }

    public void register(String fullName, String email, String password, String confirmPassword,
                         String role, String department, int graduationYear,
                         Consumer<AuthResponse> onSuccess, Consumer<Throwable> onError) {
        AsyncRunner.run(() -> authApiService.register(
                fullName.trim(), email.trim(), password, confirmPassword, role, department.trim(), graduationYear),
                onSuccess, onError);
    }
}
