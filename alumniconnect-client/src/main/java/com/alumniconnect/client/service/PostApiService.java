package com.alumniconnect.client.service;

import com.alumniconnect.client.model.PostCommentDto;
import com.alumniconnect.client.model.PostDto;
import com.fasterxml.jackson.core.type.TypeReference;

import java.util.List;
import java.util.Map;

public class PostApiService {
    private final ApiClient api = ApiClient.getInstance();

    public List<PostDto> getFeed() throws Exception {
        return api.get("/api/posts", new TypeReference<>() {});
    }

    public PostDto createPost(String category, String title, String content) throws Exception {
        return api.post("/api/posts",
                Map.of("category", category, "title", title != null ? title : "", "content", content),
                PostDto.class);
    }

    public PostDto toggleLike(Long postId) throws Exception {
        return api.post("/api/posts/" + postId + "/like", Map.of(), PostDto.class);
    }

    public PostCommentDto addComment(Long postId, String content) throws Exception {
        return api.post("/api/posts/" + postId + "/comments", Map.of("content", content), PostCommentDto.class);
    }

    public void deletePost(Long postId) throws Exception {
        api.delete("/api/posts/" + postId, Map.class);
    }
}
