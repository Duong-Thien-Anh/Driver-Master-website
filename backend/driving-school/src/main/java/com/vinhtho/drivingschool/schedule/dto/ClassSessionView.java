package com.vinhtho.drivingschool.schedule.dto;

import java.util.UUID;
import java.time.LocalDate;
import com.vinhtho.drivingschool.schedule.entity.ClassSession;

public record ClassSessionView(UUID id, UUID courseId, LocalDate startDate, String location, Integer capacity, String status, int enrolledCount) {
    public static ClassSessionView from(ClassSession entity) {
        return new ClassSessionView(entity.getId(), entity.getCourseId(), entity.getStartDate(), entity.getLocation(), entity.getCapacity(), entity.getStatus(), entity.getEnrolledCount());
    }
}
