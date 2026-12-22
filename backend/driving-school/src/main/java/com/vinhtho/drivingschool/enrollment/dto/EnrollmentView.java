package com.vinhtho.drivingschool.enrollment.dto;

import java.util.UUID;
import com.vinhtho.drivingschool.enrollment.entity.Enrollment;
import com.vinhtho.drivingschool.enrollment.entity.Enrollment.Status;

public record EnrollmentView(UUID id, UUID courseId, UUID classSessionId, String fullName,
        String phone, String email, String note, Status status) {
    public static EnrollmentView from(Enrollment e) {
        return new EnrollmentView(e.getId(), e.getCourseId(), e.getClassSessionId(), e.getFullName(),
            e.getPhone(), e.getEmail(), e.getNote(), e.getStatus());
    }
}
