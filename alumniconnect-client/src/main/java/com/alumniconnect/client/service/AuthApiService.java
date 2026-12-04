package com.alumniconnect.client.service;

import com.alumniconnect.client.app.AppSession;
import com.alumniconnect.client.model.AuthResponse;

import java.util.Map;

public class AuthApiService {
    private final ApiClient api = ApiClient.getInstance();

    public AuthResponse login(String email, String password) throws Exception {
        AuthResponse res = api.post("/api/auth/login",
                Map.of("email", email, "password", password),
                AuthResponse.class);
        applySession(res);
        return res;
    }

    public AuthResponse register(String fullName, String email, String password, String confirmPassword,
                                 String role, String department, int graduationYear) throws Exception {
        AuthResponse res = api.post("/api/auth/register",
                Map.of(
                        "fullName", fullName,
                        "email", email,
                        "password", password,
                        "confirmPassword", confirmPassword,
                        "role", role,
                        "department", department,
                        "graduationYear", graduationYear
                ),
                AuthResponse.class);
        applySession(res);
        return res;
    }

    public void logout() {
        try {
            if (AppSession.getInstance().isAuthenticated()) {
                api.post("/api/auth/logout", Map.of(), Map.class);
            }
        } catch (Exception ignored) {
        } finally {
            AppSession.getInstance().clear();
        }
    }

    private void applySession(AuthResponse res) {
        AppSession.getInstance().setAuthSession(
                res.getToken(),
                res.getUserId(),
                res.getFullName(),
                res.getEmail(),
                res.getRole(),
                res.getDepartment(),
                res.getGraduationYear(),
                res.getAccountStatus(),
                res.getAlumniVerificationStatus()
        );
    }
}
