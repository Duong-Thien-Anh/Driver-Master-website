package com.vinhtho.drivingschool.common.security;

import jakarta.servlet.http.*;
import java.util.List;
import org.springframework.context.annotation.Configuration;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class RateLimits implements WebMvcConfigurer {
    private static final DefaultRedisScript<Long> COUNT = new DefaultRedisScript<>("""
        local count=redis.call('INCR',KEYS[1])
        if count==1 then redis.call('EXPIRE',KEYS[1],ARGV[1]) end
        return count
        """, Long.class);
    private final StringRedisTemplate redis;

    public RateLimits(StringRedisTemplate redis) { this.redis = redis; }

    @Override public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(limit("enroll",5,600)).addPathPatterns("/api/v1/enrollments");
        registry.addInterceptor(limit("login",10,900)).addPathPatterns("/api/v1/auth/login");
    }

    private HandlerInterceptor limit(String name, int limit, int seconds) {
        return new HandlerInterceptor() {
            @Override public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
                if (!"POST".equals(req.getMethod())) return true;
                String key = "rate:" + name + ":" + req.getRemoteAddr();
                try {
                    Long count = redis.execute(COUNT, List.of(key), Integer.toString(seconds));
                    if (count == null) throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE);
                    if (count > limit) throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS);
                } catch (DataAccessException unavailable) {
                    throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Please retry later");
                }
                return true;
            }
        };
    }
}
