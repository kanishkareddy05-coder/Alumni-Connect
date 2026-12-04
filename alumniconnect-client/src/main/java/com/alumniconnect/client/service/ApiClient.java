package com.alumniconnect.client.service;

import com.alumniconnect.client.app.AppSession;
import com.alumniconnect.client.model.ApiErrorResponse;
import com.alumniconnect.client.util.ApiException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;
import java.util.Map;
import java.util.UUID;

public class ApiClient {

    private static final ApiClient INSTANCE = new ApiClient();

    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    private ApiClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    public static ApiClient getInstance() {
        return INSTANCE;
    }

    public <T> T get(String path, Class<T> responseType) throws Exception {
        HttpRequest request = requestBuilder(path).GET().build();
        return send(request, responseType, null);
    }

    public <T> T get(String path, TypeReference<T> typeReference) throws Exception {
        HttpRequest request = requestBuilder(path).GET().build();
        return send(request, null, typeReference);
    }

    public <T> T post(String path, Object body, Class<T> responseType) throws Exception {
        String json = body != null ? objectMapper.writeValueAsString(body) : "";
        HttpRequest request = requestBuilder(path)
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return send(request, responseType, null);
    }

    public <T> T put(String path, Object body, Class<T> responseType) throws Exception {
        String json = body != null ? objectMapper.writeValueAsString(body) : "";
        HttpRequest request = requestBuilder(path)
                .header("Content-Type", "application/json")
                .PUT(HttpRequest.BodyPublishers.ofString(json))
                .build();
        return send(request, responseType, null);
    }

    public <T> T delete(String path, Class<T> responseType) throws Exception {
        HttpRequest request = requestBuilder(path).DELETE().build();
        return send(request, responseType, null);
    }

    public <T> T uploadFile(String path, String fieldName, File file, Class<T> responseType) throws Exception {
        String boundary = "----AlumniConnectBoundary" + UUID.randomUUID();
        byte[] fileBytes = Files.readAllBytes(file.toPath());
        String mimeType = Files.probeContentType(file.toPath());
        if (mimeType == null) {
            mimeType = "application/octet-stream";
        }

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        String header = "--" + boundary + "\r\n"
                + "Content-Disposition: form-data; name=\"" + fieldName + "\"; filename=\"" + file.getName() + "\"\r\n"
                + "Content-Type: " + mimeType + "\r\n\r\n";
        baos.write(header.getBytes(StandardCharsets.UTF_8));
        baos.write(fileBytes);
        baos.write(("\r\n--" + boundary + "--\r\n").getBytes(StandardCharsets.UTF_8));

        HttpRequest request = requestBuilder(path)
                .header("Content-Type", "multipart/form-data; boundary=" + boundary)
                .POST(HttpRequest.BodyPublishers.ofByteArray(baos.toByteArray()))
                .build();
        return send(request, responseType, null);
    }

    public static String encodeParam(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    private HttpRequest.Builder requestBuilder(String path) {
        String url = AppSession.getInstance().getBaseUrl() + path;
        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json");
        if (AppSession.getInstance().isAuthenticated()) {
            builder.header("Authorization", "Bearer " + AppSession.getInstance().getToken());
        }
        return builder;
    }

    private <T> T send(HttpRequest request, Class<T> clazz, TypeReference<T> typeRef) throws IOException, InterruptedException {
        HttpResponse<String> response;
        try {
            response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException ex) {
            throw new ApiException(0, "Cannot connect to AlumniConnect server at "
                    + AppSession.getInstance().getBaseUrl() + ". Please ensure the Spring Boot server is running.");
        }
        int status = response.statusCode();
        String body = response.body();

        if (status >= 200 && status < 300) {
            if (clazz == Void.class || body == null || body.isBlank()) {
                return null;
            }
            if (clazz != null) {
                return objectMapper.readValue(body, clazz);
            }
            return objectMapper.readValue(body, typeRef);
        }

        String msg = "Request failed with status " + status;
        if (body != null && !body.isBlank()) {
            try {
                ApiErrorResponse err = objectMapper.readValue(body, ApiErrorResponse.class);
                if (err.getMessage() != null && !err.getMessage().isBlank()) {
                    msg = err.getMessage();
                }
            } catch (Exception ignored) {
                msg = body;
            }
        }
        throw new ApiException(status, msg);
    }

    public Map<?, ?> asMap(Object obj) {
        return objectMapper.convertValue(obj, Map.class);
    }
}
