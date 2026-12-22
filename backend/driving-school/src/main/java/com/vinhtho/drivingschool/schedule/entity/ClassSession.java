package com.vinhtho.drivingschool.schedule.entity;

import java.util.UUID;
import java.time.LocalDate;
import jakarta.persistence.*;
import lombok.Getter;
import com.vinhtho.drivingschool.common.entity.BaseEntity;
import com.vinhtho.drivingschool.schedule.dto.ClassSessionInput;

@Entity
@Table(name="class_sessions")
@Getter
public class ClassSession extends BaseEntity {
    private UUID courseId;
    private LocalDate startDate;
    private String location;
    private Integer capacity;
    private String status;
    private int enrolledCount;

    public void apply(ClassSessionInput input) {
        this.courseId = input.courseId();
        this.startDate = input.startDate();
        this.location = input.location();
        this.capacity = input.capacity();
        this.status = input.status();
    }
}
