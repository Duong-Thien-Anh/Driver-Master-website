package com.vinhtho.drivingschool.news.entity;

import java.util.UUID;
import java.time.Instant;
import jakarta.persistence.*;
import lombok.Getter;
import com.vinhtho.drivingschool.common.entity.BaseEntity;
import com.vinhtho.drivingschool.news.dto.PostInput;

@Entity
@Table(name="posts")
@Getter
public class Post extends BaseEntity {
    private String slug;
    private String title;
    private String summary;
    private String content;
    private Instant publishedAt;

    public void apply(PostInput input) {
        this.slug = input.slug();
        this.title = input.title();
        this.summary = input.summary();
        this.content = input.content();
        this.publishedAt = input.publishedAt();
    }
}
