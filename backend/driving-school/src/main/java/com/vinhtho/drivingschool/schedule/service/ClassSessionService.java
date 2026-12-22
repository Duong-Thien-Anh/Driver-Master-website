package com.vinhtho.drivingschool.schedule.service;

import java.util.UUID;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import tools.jackson.core.type.TypeReference;
import com.vinhtho.drivingschool.common.config.PublicCache;
import com.vinhtho.drivingschool.common.response.ListPage;
import com.vinhtho.drivingschool.schedule.dto.*;
import com.vinhtho.drivingschool.schedule.entity.ClassSession;
import com.vinhtho.drivingschool.schedule.repository.ClassSessionRepository;
import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly=true)
@RequiredArgsConstructor
public class ClassSessionService {
    private final ClassSessionRepository repo;
    private final PublicCache cache;

    public ListPage<ClassSessionView> list(boolean admin, int page, int size, UUID courseId) {
        var pageable = ListPage.request(page, size);
        if (admin) return ListPage.from(repo.findAll(pageable).map(ClassSessionView::from));
        return cache.read("schedules", "page:" + page + ":" + size + ":" + courseId, new TypeReference<ListPage<ClassSessionView>>() {},
            () -> ListPage.from(repo.visible(courseId, pageable).map(ClassSessionView::from)));
    }

    public ClassSessionView get(UUID id) {
        return repo.findById(id).map(ClassSessionView::from).orElseThrow(this::missing);
    }

    @Transactional
    public ClassSessionView save(UUID id, ClassSessionInput input) {
        var entity = id == null ? new ClassSession() : repo.forUpdate(id).orElseThrow(this::missing);
        entity.apply(input);
        cache.invalidate("schedules");
        return ClassSessionView.from(repo.saveAndFlush(entity));
    }

    @Transactional
    public void delete(UUID id) {
        repo.delete(repo.forUpdate(id).orElseThrow(this::missing));
        cache.invalidate("schedules");
    }

    private ResponseStatusException missing() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found");
    }
}
