package com.vinhtho.drivingschool.course.service;

import java.util.UUID;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import tools.jackson.core.type.TypeReference;
import com.vinhtho.drivingschool.common.config.PublicCache;
import com.vinhtho.drivingschool.common.response.ListPage;
import com.vinhtho.drivingschool.course.dto.*;
import com.vinhtho.drivingschool.course.entity.Course;
import com.vinhtho.drivingschool.course.repository.CourseRepository;
import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly=true)
@RequiredArgsConstructor
public class CourseService {
    private final CourseRepository repo;
    private final PublicCache cache;

    public ListPage<CourseView> list(boolean admin, int page, int size) {
        var pageable = ListPage.request(page, size);
        if (admin) return ListPage.from(repo.findAll(pageable).map(CourseView::from));
        return cache.read("courses", "page:" + page + ":" + size, new TypeReference<ListPage<CourseView>>() {},
            () -> ListPage.from(repo.findByPublishedTrue(pageable).map(CourseView::from)));
    }

    public CourseView detail(String slug) {
        return cache.read("courses", "slug:" + slug, new TypeReference<CourseView>() {},
            () -> repo.findBySlugAndPublishedTrue(slug).map(CourseView::from).orElseThrow(this::missing));
    }

    public CourseView get(UUID id) {
        return repo.findById(id).map(CourseView::from).orElseThrow(this::missing);
    }

    @Transactional
    public CourseView save(UUID id, CourseInput input) {
        var entity = id == null ? new Course() : repo.forUpdate(id).orElseThrow(this::missing);
        entity.apply(input);
        cache.invalidate("courses", "schedules");
        return CourseView.from(repo.saveAndFlush(entity));
    }

    @Transactional
    public void delete(UUID id) {
        repo.delete(repo.forUpdate(id).orElseThrow(this::missing));
        cache.invalidate("courses", "schedules");
    }

    private ResponseStatusException missing() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found");
    }
}
