package com.vinhtho.drivingschool.schedule.repository;

import java.util.*;
import java.time.Instant;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import jakarta.persistence.LockModeType;
import com.vinhtho.drivingschool.schedule.entity.ClassSession;

public interface ClassSessionRepository extends JpaRepository<ClassSession,UUID> {
    @Query("select s from ClassSession s, Course c where c.id=s.courseId and c.published=true and (:courseId is null or c.id=:courseId)")
    Page<ClassSession> visible(UUID courseId, Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from ClassSession e where e.id=:id")
    Optional<ClassSession> forUpdate(UUID id);
}
