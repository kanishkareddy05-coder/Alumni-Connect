package com.alumniconnect.client.app;

public class AppSession {
    private static final AppSession INSTANCE = new AppSession();

    private String baseUrl = System.getProperty("alumniconnect.api.url",
            System.getenv().getOrDefault("ALUMNICONNECT_API_URL", "http://localhost:8080"));
    private String token;
    private Long userId;
    private String fullName;
    private String email;
    private String role;
    private String department;
    private Integer graduationYear;
    private String accountStatus;
    private String alumniVerificationStatus;

    private AppSession() {}

    public static AppSession getInstance() {
        return INSTANCE;
    }

    public void setAuthSession(String token, Long userId, String fullName, String email,
                               String role, String department, Integer graduationYear,
                               String accountStatus, String alumniVerificationStatus) {
        this.token = token;
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.role = role;
        this.department = department;
        this.graduationYear = graduationYear;
        this.accountStatus = accountStatus;
        this.alumniVerificationStatus = alumniVerificationStatus;
    }

    public void clear() {
        this.token = null;
        this.userId = null;
        this.fullName = null;
        this.email = null;
        this.role = null;
        this.department = null;
        this.graduationYear = null;
        this.accountStatus = null;
        this.alumniVerificationStatus = null;
    }

    public boolean isAuthenticated() {
        return token != null && !token.isBlank();
    }

    public String getBaseUrl() {
        return baseUrl;
    }

    public void setBaseUrl(String baseUrl) {
        this.baseUrl = baseUrl;
    }

    public String getToken() {
        return token;
    }

    public Long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getRole() {
        return role;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public Integer getGraduationYear() {
        return graduationYear;
    }

    public void setGraduationYear(Integer graduationYear) {
        this.graduationYear = graduationYear;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public String getAlumniVerificationStatus() {
        return alumniVerificationStatus;
    }

    public void setAlumniVerificationStatus(String alumniVerificationStatus) {
        this.alumniVerificationStatus = alumniVerificationStatus;
    }
}
