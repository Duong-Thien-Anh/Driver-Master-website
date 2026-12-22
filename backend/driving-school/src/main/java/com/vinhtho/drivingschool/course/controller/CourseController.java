package com.vinhtho.drivingschool.course.controller;

import java.util.UUID;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.vinhtho.drivingschool.common.response.ListPage;
import com.vinhtho.drivingschool.course.dto.*;
import com.vinhtho.drivingschool.course.service.CourseService;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class CourseController {
    private final CourseService service;

    @GetMapping("/courses")
    ListPage<CourseView> list(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return service.list(false, page, size);
    }

    @GetMapping("/courses/{slug}")
    CourseView detail(@PathVariable String slug) { return service.detail(slug); }

    @GetMapping("/admin/courses")
    ListPage<CourseView> adminList(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return service.list(true, page, size);
    }

    @GetMapping("/admin/courses/{id}")
    CourseView get(@PathVariable UUID id) { return service.get(id); }

    @PostMapping("/admin/courses")
    @ResponseStatus(HttpStatus.CREATED)
    CourseView create(@Valid @RequestBody CourseInput input) { return service.save(null, input); }

    @PutMapping("/admin/courses/{id}")
    CourseView update(@PathVariable UUID id, @Valid @RequestBody CourseInput input) { return service.save(id, input); }

    @DeleteMapping("/admin/courses/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable UUID id) { service.delete(id); }
}
