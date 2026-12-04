package com.alumniconnect.dto;

import com.alumniconnect.entity.DiscussionCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class CreateDiscussionRequest {

    @NotNull(message = "Discussion category is required")
    private DiscussionCategory category;

    @NotBlank(message = "Title is required")
    @Size(min = 3, max = 220)
    private String title;

    @NotBlank(message = "Content is required")
    @Size(max = 5000)
    private String content;

    public DiscussionCategory getCategory() {
        return category;
    }

    public void setCategory(DiscussionCategory category) {
        this.category = category;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }
}
