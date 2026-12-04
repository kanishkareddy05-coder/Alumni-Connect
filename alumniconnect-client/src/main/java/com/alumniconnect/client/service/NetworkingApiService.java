package com.alumniconnect.client.service;

import com.alumniconnect.client.model.ConnectionDto;
import com.alumniconnect.client.model.ConnectionRequestDto;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NetworkingApiService {
    private final ApiClient api = ApiClient.getInstance();

    public ConnectionRequestDto sendRequest(Long receiverId, String message) throws Exception {
        Map<String, Object> body = new HashMap<>();
        body.put("receiverId", receiverId);
        body.put("message", message != null ? message : "");
        return api.post("/api/connections/requests", body, ConnectionRequestDto.class);
    }

    public List<ConnectionRequestDto> getIncomingRequests() throws Exception {
        return api.get("/api/connections/requests/incoming", new TypeReference<>() {});
    }

    public List<ConnectionRequestDto> getOutgoingRequests() throws Exception {
        return api.get("/api/connections/requests/outgoing", new TypeReference<>() {});
    }

    public ConnectionDto acceptRequest(Long requestId) throws Exception {
        return api.post("/api/connections/requests/" + requestId + "/accept", Map.of(), ConnectionDto.class);
    }

    public void rejectRequest(Long requestId) throws Exception {
        api.post("/api/connections/requests/" + requestId + "/reject", Map.of(), Map.class);
    }

    public List<ConnectionDto> getConnections() throws Exception {
        return api.get("/api/connections", new TypeReference<>() {});
    }

    public void removeConnection(Long connectionId) throws Exception {
        api.delete("/api/connections/" + connectionId, Map.class);
    }
}
