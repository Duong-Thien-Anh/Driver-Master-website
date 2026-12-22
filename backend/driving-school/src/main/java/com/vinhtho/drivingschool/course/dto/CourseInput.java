package com.vinhtho.drivingschool.course.dto;

import java.util.UUID;
import java.math.BigDecimal;
import jakarta.validation.constraints.*;

public record CourseInput(
        @NotBlank @Pattern(regexp="[a-z0-9]+(?:-[a-z0-9]+)*") @Size(max=120) String slug,
        @NotBlank @Size(max=200) String name,
        @NotBlank @Size(max=60) String licenseClass,
        @NotBlank @Size(max=20000) String description,
        @NotNull @PositiveOrZero @Digits(integer=12,fraction=0) BigDecimal tuitionFee,
        @NotNull @Size(max=120) String durationText,
        @NotNull Boolean published) {}
