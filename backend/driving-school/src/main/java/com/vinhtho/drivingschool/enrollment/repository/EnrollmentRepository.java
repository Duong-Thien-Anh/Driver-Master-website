package com.vinhtho.drivingschool.enrollment.repository;

import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import jakarta.persistence.LockModeType;
import com.vinhtho.drivingschool.enrollment.entity.Enrollment;

public interface EnrollmentRepository extends JpaRepository<Enrollment,UUID> {
    @Modifying
    @Query(nativeQuery=true,value="""
        insert into enrollments(id,course_id,class_session_id,full_name,phone,email,note,status)
        values (:id,:courseId,:sessionId,:name,:phone,:email,:note,'NEW')
        on conflict (course_id,phone) where status <> 'CANCELLED' do nothing
        """)
    int insertActive(UUID id, UUID courseId, UUID sessionId, String name, String phone, String email, String note);

    Page<Enrollment> findByStatus(Enrollment.Status status, Pageable page);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Enrollment e where e.id=:id")
    Optional<Enrollment> forUpdate(UUID id);

    @Modifying
    @Query(nativeQuery=true,value="""
        update class_sessions set enrolled_count=enrolled_count+1, updated_at=now()
        where id=:id and status='OPEN' and enrolled_count<capacity
        """)
    int reserve(UUID id);

    @Modifying
    @Query(nativeQuery=true,value="""
        update class_sessions set enrolled_count=enrolled_count-1, updated_at=now()
        where id=:id and enrolled_count>0
        """)
    int release(UUID id);
}
