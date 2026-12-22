package com.vinhtho.drivingschool.enrollment.controller;

import java.util.UUID;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import com.vinhtho.drivingschool.common.response.ListPage;
import com.vinhtho.drivingschool.enrollment.dto.*;
import com.vinhtho.drivingschool.enrollment.service.EnrollmentService;
import com.vinhtho.drivingschool.enrollment.entity.Enrollment.Status;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class EnrollmentController {
    private final EnrollmentService service;
    record Receipt(UUID id) {}
    record StatusInput(@NotNull Status status) {}

    @PostMapping("/enrollments")
    @ResponseStatus(HttpStatus.CREATED)
    Receipt create(@Valid @RequestBody EnrollmentInput input) { return new Receipt(service.register(input)); }

    @GetMapping("/admin/enrollments")
    ListPage<EnrollmentView> list(@RequestParam(required=false) Status status,
            @RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return service.list(status, page, size);
    }

    @PatchMapping("/admin/enrollments/{id}/status")
    EnrollmentView update(@PathVariable UUID id, @Valid @RequestBody StatusInput input) {
        return service.change(id, input.status());
    }
}
