package com.vinhtho.drivingschool.auth.service;

import java.nio.charset.StandardCharsets;
import java.security.*;
import java.time.*;
import java.util.*;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.dao.DataAccessException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;
import com.vinhtho.drivingschool.auth.entity.AdminUser;
import com.vinhtho.drivingschool.auth.repository.AdminRepository;
import com.vinhtho.drivingschool.auth.dto.AuthTokens;

@Service
public class AuthService {
    private final AdminRepository users;
    private final BCryptPasswordEncoder passwords;
    private final StringRedisTemplate redis;
    private final JwtEncoder encoder;
    private final SecureRandom random = new SecureRandom();
    private final String dummyHash;

    public AuthService(AdminRepository users, BCryptPasswordEncoder passwords, StringRedisTemplate redis, JwtEncoder encoder) {
        this.users=users;
        this.passwords=passwords;
        this.redis=redis;
        this.encoder=encoder;
        dummyHash=passwords.encode(UUID.randomUUID().toString());
    }
    public AuthTokens login(String email, String password) {
        var user=users.findByEmailAndActiveTrue(email.strip().toLowerCase(Locale.ROOT));
        if (password.getBytes(StandardCharsets.UTF_8).length > 72 ||
                !passwords.matches(password,user.map(AdminUser::getPasswordHash).orElse(dummyHash)) || user.isEmpty())
            throw new ResponseStatusException(UNAUTHORIZED,"Invalid credentials");
        return issue(user.get());
    }
    public AuthTokens refresh(String token) {
        String id=redis.opsForValue().getAndDelete(key(token));
        if (id == null) throw new ResponseStatusException(UNAUTHORIZED,"Invalid refresh token");
        return issue(users.findById(UUID.fromString(id)).filter(AdminUser::isActive)
            .orElseThrow(() -> new ResponseStatusException(UNAUTHORIZED)));
    }
    public void logout(String token) { redis.delete(key(token)); }

    private AuthTokens issue(AdminUser user) {
        var now=Instant.now();
        var claims=JwtClaimsSet.builder().issuer("driving-school").subject(user.getId().toString())
            .issuedAt(now).expiresAt(now.plusSeconds(900)).claim("scope","admin").id(UUID.randomUUID().toString()).build();
        var header=JwsHeader.with(MacAlgorithm.HS256).build();
        String access=encoder.encode(JwtEncoderParameters.from(header,claims)).getTokenValue();
        byte[] bytes=new byte[32];
        random.nextBytes(bytes);
        String refresh=Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        redis.opsForValue().set(key(refresh),user.getId().toString(),Duration.ofDays(7));
        return new AuthTokens(access,refresh,900);
    }

    private String key(String token) {
        try {
            return "refresh:"+HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                .digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException impossible) { throw new IllegalStateException(impossible); }
    }
}
