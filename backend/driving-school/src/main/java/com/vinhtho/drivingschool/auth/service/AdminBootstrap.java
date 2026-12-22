package com.vinhtho.drivingschool.auth.service;

import com.vinhtho.drivingschool.auth.entity.AdminUser;
import com.vinhtho.drivingschool.auth.repository.AdminRepository;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class AdminBootstrap implements ApplicationRunner {
    private final AdminRepository users;
    private final JdbcTemplate db;
    private final BCryptPasswordEncoder passwords;
    @Value("${ADMIN_EMAIL:}") private String email;
    @Value("${ADMIN_PASSWORD:}") private String password;

    @Override @Transactional
    public void run(ApplicationArguments args) {
        db.execute("lock table users in share row exclusive mode");
        if (users.count() != 0) return;
        if (email.isBlank() || password.isBlank() || password.getBytes(StandardCharsets.UTF_8).length > 72)
            throw new IllegalStateException("Set ADMIN_EMAIL and ADMIN_PASSWORD (up to 72 bytes) for first startup");
        users.save(new AdminUser(email.strip().toLowerCase(Locale.ROOT),passwords.encode(password)));
    }
}
