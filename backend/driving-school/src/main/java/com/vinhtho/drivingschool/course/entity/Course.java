package com.vinhtho.drivingschool.course.entity;

import java.util.UUID;
import java.math.BigDecimal;
import jakarta.persistence.*;
import lombok.Getter;
import com.vinhtho.drivingschool.common.entity.BaseEntity;
import com.vinhtho.drivingschool.course.dto.CourseInput;

@Entity
@Table(name="courses")
@Getter
public class Course extends BaseEntity {
    private String slug;
    private String name;
    private String licenseClass;
    private String description;
    private BigDecimal tuitionFee;
    private String durationText;
    private Boolean published;

    public void apply(CourseInput input) {
        this.slug = input.slug();
        this.name = input.name();
        this.licenseClass = input.licenseClass();
        this.description = input.description();
        this.tuitionFee = input.tuitionFee();
        this.durationText = input.durationText();
        this.published = input.published();
    }
}
