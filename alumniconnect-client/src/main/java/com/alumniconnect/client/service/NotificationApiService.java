package com.alumniconnect.client.service;

import com.alumniconnect.client.model.NotificationDto;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;
import java.util.Map;

public class NotificationApiService {
    private final ApiClient api = ApiClient.getInstance();

    public List<NotificationDto> getNotifications() throws Exception {
        return api.get("/api/notifications", new TypeReference<>() {});
    }

    public long getUnreadCount() throws Exception {
        Map<?, ?> res = api.get("/api/notifications/unread-count", Map.class);
        Object val = res.get("unreadCount");
        return val instanceof Number n ? n.longValue() : 0L;
    }

    public void markAsRead(Long id) throws Exception {
        api.post("/api/notifications/" + id + "/read", Map.of(), Map.class);
    }

    public void markAllAsRead() throws Exception {
        api.post("/api/notifications/read-all", Map.of(), Map.class);
    }
}
