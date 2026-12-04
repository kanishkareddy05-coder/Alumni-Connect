package com.alumniconnect.dto;

import com.alumniconnect.entity.AccountStatus;
import com.alumniconnect.entity.AlumniVerificationStatus;
import com.alumniconnect.entity.Role;

public class AuthResponse {
    private String token;
    private String tokenType = "Bearer";
    private Long userId;
    private String fullName;
    private String email;
    private Role role;
    private String department;
    private Integer graduationYear;
    private AccountStatus accountStatus;
    private AlumniVerificationStatus alumniVerificationStatus;

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTokenType() {
        return tokenType;
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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

    public void setEmail(String email) {
        this.email = email;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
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

    public AccountStatus getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(AccountStatus accountStatus) {
        this.accountStatus = accountStatus;
    }

    public AlumniVerificationStatus getAlumniVerificationStatus() {
        return alumniVerificationStatus;
    }

    public void setAlumniVerificationStatus(AlumniVerificationStatus alumniVerificationStatus) {
        this.alumniVerificationStatus = alumniVerificationStatus;
    }
}
