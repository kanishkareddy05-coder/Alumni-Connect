package com.alumniconnect.client.service;

import com.alumniconnect.client.model.ConversationSummaryDto;
import com.alumniconnect.client.model.MessageDto;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;
import java.util.Map;

public class MessageApiService {
    private final ApiClient api = ApiClient.getInstance();

    public List<ConversationSummaryDto> getConversations() throws Exception {
        return api.get("/api/messages/conversations", new TypeReference<>() {});
    }

    public List<MessageDto> getConversation(Long partnerId) throws Exception {
        return api.get("/api/messages/conversations/" + partnerId, new TypeReference<>() {});
    }

    public MessageDto sendMessage(Long receiverId, String content) throws Exception {
        return api.post("/api/messages",
                Map.of("receiverId", receiverId, "content", content),
                MessageDto.class);
    }

    public long getUnreadCount() throws Exception {
        Map<?, ?> res = api.get("/api/messages/unread-count", Map.class);
        Object val = res.get("unreadCount");
        return val instanceof Number n ? n.longValue() : 0L;
    }
}
