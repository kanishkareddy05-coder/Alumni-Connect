package com.alumniconnect.client.service;

import com.alumniconnect.client.model.DiscussionDto;
import com.alumniconnect.client.model.DiscussionReplyDto;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class DiscussionApiService {
    private final ApiClient api = ApiClient.getInstance();

    public List<DiscussionDto> searchDiscussions(String category, String query) throws Exception {
        List<String> params = new ArrayList<>();
        if (category != null && !category.isBlank() && !"ALL".equals(category)) {
            params.add("category=" + ApiClient.encodeParam(category));
        }
        if (query != null && !query.isBlank()) {
            params.add("query=" + ApiClient.encodeParam(query.trim()));
        }
        String q = params.isEmpty() ? "" : "?" + String.join("&", params);
        return api.get("/api/discussions" + q, new TypeReference<>() {});
    }

    public DiscussionDto getDiscussion(Long discussionId) throws Exception {
        return api.get("/api/discussions/" + discussionId, DiscussionDto.class);
    }

    public DiscussionDto createDiscussion(String category, String title, String content) throws Exception {
        return api.post("/api/discussions",
                Map.of("category", category, "title", title, "content", content),
                DiscussionDto.class);
    }

    public DiscussionReplyDto addReply(Long discussionId, String content) throws Exception {
        return api.post("/api/discussions/" + discussionId + "/replies",
                Map.of("content", content),
                DiscussionReplyDto.class);
    }

    public void deleteDiscussion(Long discussionId) throws Exception {
        api.delete("/api/discussions/" + discussionId, Map.class);
    }
}
