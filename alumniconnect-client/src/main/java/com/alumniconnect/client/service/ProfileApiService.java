package com.alumniconnect.client.service;

import com.alumniconnect.client.app.AppSession;
import com.alumniconnect.client.model.ProfileDto;
import com.alumniconnect.client.model.UserSummaryDto;
import com.fasterxml.jackson.core.type.TypeReference;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ProfileApiService {
    private final ApiClient api = ApiClient.getInstance();

    public ProfileDto getMyProfile() throws Exception {
        return api.get("/api/profiles/me", ProfileDto.class);
    }

    public ProfileDto getUserProfile(Long userId) throws Exception {
        return api.get("/api/profiles/" + userId, ProfileDto.class);
    }

    public ProfileDto updateMyProfile(Map<String, Object> payload) throws Exception {
        ProfileDto updated = api.put("/api/profiles/me", payload, ProfileDto.class);
        AppSession.getInstance().setFullName(updated.getFullName());
        AppSession.getInstance().setDepartment(updated.getDepartment());
        AppSession.getInstance().setGraduationYear(updated.getGraduationYear());
        return updated;
    }

    public ProfileDto uploadProfilePicture(File file) throws Exception {
        return api.uploadFile("/api/profiles/me/picture", "file", file, ProfileDto.class);
    }

    public List<UserSummaryDto> searchAlumni(String name, Integer gradYear, String department,
                                             String company, String skill) throws Exception {
        List<String> params = new ArrayList<>();
        if (name != null && !name.isBlank()) params.add("name=" + ApiClient.encodeParam(name.trim()));
        if (gradYear != null) params.add("graduationYear=" + gradYear);
        if (department != null && !department.isBlank()) params.add("department=" + ApiClient.encodeParam(department.trim()));
        if (company != null && !company.isBlank()) params.add("company=" + ApiClient.encodeParam(company.trim()));
        if (skill != null && !skill.isBlank()) params.add("skill=" + ApiClient.encodeParam(skill.trim()));
        String query = params.isEmpty() ? "" : "?" + String.join("&", params);
        return api.get("/api/profiles/alumni" + query, new TypeReference<>() {});
    }

    public List<UserSummaryDto> searchUsers(String queryText) throws Exception {
        String query = (queryText != null && !queryText.isBlank())
                ? "?query=" + ApiClient.encodeParam(queryText.trim())
                : "";
        return api.get("/api/profiles/users" + query, new TypeReference<>() {});
    }
}
