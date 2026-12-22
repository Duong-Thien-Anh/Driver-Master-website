package com.vinhtho.drivingschool.news.dto;

import java.util.UUID;
import java.time.Instant;
import com.vinhtho.drivingschool.news.entity.Post;

public record PostView(UUID id, String slug, String title, String summary, String content, Instant publishedAt) {
    public static PostView from(Post entity) {
        return new PostView(entity.getId(), entity.getSlug(), entity.getTitle(), entity.getSummary(), entity.getContent(), entity.getPublishedAt());
    }
}
