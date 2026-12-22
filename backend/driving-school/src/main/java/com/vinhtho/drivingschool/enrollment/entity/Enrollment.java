package com.vinhtho.drivingschool.enrollment.entity;

import com.vinhtho.drivingschool.common.entity.BaseEntity;
import jakarta.persistence.*;
import java.util.UUID;
import lombok.Getter;

@Entity
@Table(name="enrollments")
@Getter
public class Enrollment extends BaseEntity {
    public enum Status { NEW, CONTACTED, CONFIRMED, CANCELLED }
    private UUID courseId, classSessionId;
    private String fullName, phone, email, note;
    @Enumerated(EnumType.STRING)
    private Status status;

    protected Enrollment() {}
    public void changeStatus(Status status) { this.status = status; }
}
