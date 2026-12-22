package com.vinhtho.drivingschool.news.controller;

import java.util.UUID;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import com.vinhtho.drivingschool.common.response.ListPage;
import com.vinhtho.drivingschool.news.dto.*;
import com.vinhtho.drivingschool.news.service.PostService;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
public class PostController {
    private final PostService service;

    @GetMapping("/posts")
    ListPage<PostView> list(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return service.list(false, page, size);
    }

    @GetMapping("/posts/{slug}")
    PostView detail(@PathVariable String slug) { return service.detail(slug); }

    @GetMapping("/admin/posts")
    ListPage<PostView> adminList(@RequestParam(defaultValue="0") int page, @RequestParam(defaultValue="20") int size) {
        return service.list(true, page, size);
    }

    @GetMapping("/admin/posts/{id}")
    PostView get(@PathVariable UUID id) { return service.get(id); }

    @PostMapping("/admin/posts")
    @ResponseStatus(HttpStatus.CREATED)
    PostView create(@Valid @RequestBody PostInput input) { return service.save(null, input); }

    @PutMapping("/admin/posts/{id}")
    PostView update(@PathVariable UUID id, @Valid @RequestBody PostInput input) { return service.save(id, input); }

    @DeleteMapping("/admin/posts/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable UUID id) { service.delete(id); }
}
