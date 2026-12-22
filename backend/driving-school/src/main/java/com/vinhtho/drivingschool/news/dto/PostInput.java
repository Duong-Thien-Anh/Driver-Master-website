package com.vinhtho.drivingschool.news.dto;

import java.util.UUID;
import java.time.Instant;
import jakarta.validation.constraints.*;

public record PostInput(
        @NotBlank @Pattern(regexp="[a-z0-9]+(?:-[a-z0-9]+)*") @Size(max=120) String slug,
        @NotBlank @Size(max=200) String title,
        @NotBlank @Size(max=2000) String summary,
        @NotBlank @Size(max=100000) String content,
         Instant publishedAt) {}
