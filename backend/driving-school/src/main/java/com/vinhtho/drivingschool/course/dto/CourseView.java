package com.vinhtho.drivingschool.course.dto;

import java.util.UUID;
import java.math.BigDecimal;
import com.vinhtho.drivingschool.course.entity.Course;

public record CourseView(UUID id, String slug, String name, String licenseClass, String description, BigDecimal tuitionFee, String durationText, Boolean published) {
    public static CourseView from(Course entity) {
        return new CourseView(entity.getId(), entity.getSlug(), entity.getName(), entity.getLicenseClass(), entity.getDescription(), entity.getTuitionFee(), entity.getDurationText(), entity.getPublished());
    }
}
