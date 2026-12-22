package com.vinhtho.drivingschool.news.repository;

import java.util.*;
import java.time.Instant;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import jakarta.persistence.LockModeType;
import com.vinhtho.drivingschool.news.entity.Post;

public interface PostRepository extends JpaRepository<Post,UUID> {
    Page<Post> findByPublishedAtLessThanEqual(Instant now, Pageable pageable);
    Optional<Post> findBySlugAndPublishedAtLessThanEqual(String slug, Instant now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Post e where e.id=:id")
    Optional<Post> forUpdate(UUID id);
}
