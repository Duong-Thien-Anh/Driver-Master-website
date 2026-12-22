package com.vinhtho.drivingschool.course.repository;

import java.util.*;
import java.time.Instant;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import jakarta.persistence.LockModeType;
import com.vinhtho.drivingschool.course.entity.Course;

public interface CourseRepository extends JpaRepository<Course,UUID> {
    Page<Course> findByPublishedTrue(Pageable pageable);
    Optional<Course> findBySlugAndPublishedTrue(String slug);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Course e where e.id=:id")
    Optional<Course> forUpdate(UUID id);
}
