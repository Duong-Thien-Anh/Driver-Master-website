package com.vinhtho.drivingschool.news.service;

import java.util.UUID;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import tools.jackson.core.type.TypeReference;
import com.vinhtho.drivingschool.common.config.PublicCache;
import com.vinhtho.drivingschool.common.response.ListPage;
import com.vinhtho.drivingschool.news.dto.*;
import com.vinhtho.drivingschool.news.entity.Post;
import com.vinhtho.drivingschool.news.repository.PostRepository;
import lombok.RequiredArgsConstructor;

@Service
@Transactional(readOnly=true)
@RequiredArgsConstructor
public class PostService {
    private final PostRepository repo;
    private final PublicCache cache;

    public ListPage<PostView> list(boolean admin, int page, int size) {
        var pageable = ListPage.request(page, size);
        if (admin) return ListPage.from(repo.findAll(pageable).map(PostView::from));
        return cache.read("posts", "page:" + page + ":" + size, new TypeReference<ListPage<PostView>>() {},
            () -> ListPage.from(repo.findByPublishedAtLessThanEqual(Instant.now(), pageable).map(PostView::from)));
    }

    public PostView detail(String slug) {
        return cache.read("posts", "slug:" + slug, new TypeReference<PostView>() {},
            () -> repo.findBySlugAndPublishedAtLessThanEqual(slug, Instant.now()).map(PostView::from).orElseThrow(this::missing));
    }

    public PostView get(UUID id) {
        return repo.findById(id).map(PostView::from).orElseThrow(this::missing);
    }

    @Transactional
    public PostView save(UUID id, PostInput input) {
        var entity = id == null ? new Post() : repo.forUpdate(id).orElseThrow(this::missing);
        entity.apply(input);
        cache.invalidate("posts");
        return PostView.from(repo.saveAndFlush(entity));
    }

    @Transactional
    public void delete(UUID id) {
        repo.delete(repo.forUpdate(id).orElseThrow(this::missing));
        cache.invalidate("posts");
    }

    private ResponseStatusException missing() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Record not found");
    }
}
