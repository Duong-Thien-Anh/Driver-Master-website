package com.vinhtho.drivingschool.common.response;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

public record ListPage<T>(List<T> content, long totalElements, int totalPages) {
    public static <T> ListPage<T> from(Page<T> page) {
        return new ListPage<>(page.getContent(), page.getTotalElements(), page.getTotalPages());
    }
    public static PageRequest request(int page, int size) {
        if (page < 0 || size < 1 || size > 100)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid pagination");
        return PageRequest.of(page, size, Sort.by("createdAt", "id"));
    }
}
