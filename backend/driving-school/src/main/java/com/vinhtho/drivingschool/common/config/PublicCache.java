package com.vinhtho.drivingschool.common.config;

import java.time.Duration;
import java.util.UUID;
import java.util.function.Supplier;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

@Component
public class PublicCache {
    private static final Duration TTL = Duration.ofMinutes(10);
    private final StringRedisTemplate redis;
    private final ObjectMapper mapper;

    public PublicCache(StringRedisTemplate redis, ObjectMapper mapper) {
        this.redis = redis;
        this.mapper = mapper;
    }

    public <T> T read(String group, String params, TypeReference<T> type, Supplier<T> load) {
        String key;
        try {
            String versionKey = "cache:" + group + ":version";
            String version = redis.opsForValue().get(versionKey);
            if (version == null) {
                redis.opsForValue().setIfAbsent(versionKey, UUID.randomUUID().toString(), TTL);
                version = redis.opsForValue().get(versionKey);
            }
            key = "cache:" + group + ":" + version + ":" + params;
            String cached = redis.opsForValue().get(key);
            if (cached != null) return mapper.readValue(cached, type);
        } catch (DataAccessException | tools.jackson.core.JacksonException unavailable) {
            return load.get();
        }
        T value = load.get();
        try {
            redis.opsForValue().set(key, mapper.writeValueAsString(value), TTL);
        } catch (DataAccessException unavailable) {
            // A successful database read remains available during a cache outage.
        }
        return value;
    }

    public void invalidate(String... groups) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() {
                for (String group : groups) {
                    try { redis.delete("cache:" + group + ":version"); }
                    catch (DataAccessException unavailable) { /* Entries expire after ten minutes. */ }
                }
            }
        });
    }
}
