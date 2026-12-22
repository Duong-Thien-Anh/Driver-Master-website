package com.vinhtho.drivingschool.common.entity;

import jakarta.persistence.*;
import lombok.Getter;
import java.time.Instant;
import java.util.UUID;

@MappedSuperclass
@Getter
public abstract class BaseEntity {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    protected UUID id;
    @Column(nullable = false, updatable = false)
    protected Instant createdAt;
    @Column(nullable = false)
    protected Instant updatedAt;
    @PrePersist void created() { createdAt = updatedAt = Instant.now(); }
    @PreUpdate void changed() { updatedAt = Instant.now(); }
}
