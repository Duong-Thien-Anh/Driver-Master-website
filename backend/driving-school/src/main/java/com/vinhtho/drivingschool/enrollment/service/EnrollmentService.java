package com.vinhtho.drivingschool.enrollment.service;

import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;
import com.vinhtho.drivingschool.enrollment.entity.Enrollment;
import com.vinhtho.drivingschool.enrollment.entity.Enrollment.Status;
import com.vinhtho.drivingschool.enrollment.dto.*;
import com.vinhtho.drivingschool.enrollment.repository.EnrollmentRepository;
import com.vinhtho.drivingschool.course.repository.CourseRepository;
import com.vinhtho.drivingschool.schedule.repository.ClassSessionRepository;
import com.vinhtho.drivingschool.common.response.ListPage;
import com.vinhtho.drivingschool.common.config.PublicCache;

@Service
@Transactional
@RequiredArgsConstructor
public class EnrollmentService {
    private final EnrollmentRepository enrollments;
    private final CourseRepository courses;
    private final ClassSessionRepository sessions;
    private final PublicCache cache;

    public UUID register(EnrollmentInput input) {
        courses.findById(input.courseId()).filter(c -> c.getPublished())
            .orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Course unavailable"));
        if (input.classSessionId() != null) {
            sessions.findById(input.classSessionId())
                .filter(s -> input.courseId().equals(s.getCourseId()) && "OPEN".equals(s.getStatus()))
                .orElseThrow(() -> new ResponseStatusException(CONFLICT, "Class unavailable for this course"));
        }
        UUID id = UUID.randomUUID();
        int inserted = enrollments.insertActive(id, input.courseId(), input.classSessionId(),
            input.fullName(), input.phone(), input.email(), input.note());
        if (inserted == 0) throw new ResponseStatusException(CONFLICT, "An active registration already exists");
        return id;
    }

    @Transactional(readOnly=true)
    public ListPage<EnrollmentView> list(Status status, int page, int size) {
        var pageable = ListPage.request(page, size);
        var records = status == null ? enrollments.findAll(pageable) : enrollments.findByStatus(status, pageable);
        return ListPage.from(records.map(EnrollmentView::from));
    }

    public EnrollmentView change(UUID id, Status next) {
        var e = enrollments.forUpdate(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
        var previous = e.getStatus();
        if (next == previous || previous == Status.CANCELLED || (previous == Status.CONFIRMED && next != Status.CANCELLED))
            throw new ResponseStatusException(CONFLICT, "Invalid status transition");
        var session = e.getClassSessionId();
        if (session != null && next == Status.CONFIRMED && enrollments.reserve(session) != 1)
            throw new ResponseStatusException(CONFLICT, "Class is full or closed");
        if (session != null && previous == Status.CONFIRMED && enrollments.release(session) != 1)
            throw new ResponseStatusException(CONFLICT, "Seat unavailable");
        e.changeStatus(next);
        if (session != null) cache.invalidate("schedules");
        return EnrollmentView.from(e);
    }
}
