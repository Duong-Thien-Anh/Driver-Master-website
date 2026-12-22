package com.vinhtho.drivingschool.schedule.controller;

import java.util.UUID;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.vinhtho.drivingschool.common.response.ListPage;
import com.vinhtho.drivingschool.schedule.dto.*;
import com.vinhtho.drivingschool.schedule.service.ClassSessionService;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class ClassSessionController {
    private final ClassSessionService service;

    @GetMapping("/class-sessions")
    ListPage<ClassSessionView> list(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size, @RequestParam(required=false) UUID courseId) {
        return service.list(false, page, size, courseId);
    }

    @GetMapping("/admin/class-sessions")
    ListPage<ClassSessionView> adminList(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return service.list(true, page, size, null);
    }

    @GetMapping("/admin/class-sessions/{id}")
    ClassSessionView get(@PathVariable UUID id) { return service.get(id); }

    @PostMapping("/admin/class-sessions")
    @ResponseStatus(HttpStatus.CREATED)
    ClassSessionView create(@Valid @RequestBody ClassSessionInput input) { return service.save(null, input); }

    @PutMapping("/admin/class-sessions/{id}")
    ClassSessionView update(@PathVariable UUID id, @Valid @RequestBody ClassSessionInput input) { return service.save(id, input); }

    @DeleteMapping("/admin/class-sessions/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable UUID id) { service.delete(id); }
}
