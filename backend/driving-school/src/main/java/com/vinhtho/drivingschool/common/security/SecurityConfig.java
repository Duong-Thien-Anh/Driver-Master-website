package com.vinhtho.drivingschool.common.security;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.*;
import jakarta.servlet.http.HttpServletResponse;
import tools.jackson.databind.ObjectMapper;

@Configuration
public class SecurityConfig {
    @Bean BCryptPasswordEncoder passwords() { return new BCryptPasswordEncoder(); }

    @Bean SecretKey signingKey(@Value("${JWT_SECRET}") String secret) {
        byte[] bytes = secret.getBytes(StandardCharsets.UTF_8);
        if (bytes.length < 32) throw new IllegalArgumentException("JWT_SECRET requires at least 32 bytes");
        return new SecretKeySpec(bytes, "HmacSHA256");
    }
    @Bean JwtEncoder encoder(SecretKey key) { return new NimbusJwtEncoder(new ImmutableSecret<>(key)); }
    @Bean JwtDecoder decoder(SecretKey key) {
        var decoder = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer("driving-school"));
        return decoder;
    }

    @Bean CorsConfigurationSource origins(@Value("${CORS_ALLOWED_ORIGINS:http://localhost:3000}") String origins) {
        var cors = new CorsConfiguration();
        var allowed = Arrays.stream(origins.split(",")).map(String::strip).filter(s -> !s.isEmpty()).toList();
        if (allowed.contains("*")) throw new IllegalArgumentException("CORS requires explicit origins");
        cors.setAllowedOrigins(allowed);
        cors.setAllowedMethods(List.of("GET","POST","PUT","PATCH","DELETE","OPTIONS"));
        cors.setAllowedHeaders(List.of("Content-Type","Authorization"));
        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/v1/**", cors);
        return source;
    }

    @Bean SecurityFilterChain security(HttpSecurity http, CorsConfigurationSource origins, ObjectMapper mapper) throws Exception {
        var entry = (org.springframework.security.web.AuthenticationEntryPoint) (req,res,e) -> {
            res.setHeader("WWW-Authenticate", "Bearer");
            problem(res,mapper,HttpStatus.UNAUTHORIZED);
        };
        return http.csrf(c -> c.disable()).cors(c -> c.configurationSource(origins))
            .sessionManagement(c -> c.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(c -> c.dispatcherTypeMatchers(jakarta.servlet.DispatcherType.ERROR).permitAll()
                    .requestMatchers("/actuator/health").permitAll()
                .requestMatchers(HttpMethod.GET,"/swagger-ui.html","/swagger-ui/**","/v3/api-docs","/v3/api-docs/**","/v3/api-docs.yaml").permitAll()
                .requestMatchers(HttpMethod.GET,"/actuator/health","/api/v1/courses","/api/v1/courses/*",
                    "/api/v1/class-sessions","/api/v1/posts","/api/v1/posts/*").permitAll()
                .requestMatchers(HttpMethod.POST,"/api/v1/enrollments","/api/v1/auth/login",
                    "/api/v1/auth/refresh","/api/v1/auth/logout").permitAll()
                .requestMatchers("/api/v1/admin/**").hasAuthority("SCOPE_admin").anyRequest().denyAll())
            .oauth2ResourceServer(c -> c.jwt(j -> {}).authenticationEntryPoint(entry))
            .exceptionHandling(c -> c.authenticationEntryPoint(entry)
                .accessDeniedHandler((req,res,e) -> problem(res,mapper,HttpStatus.FORBIDDEN))).build();
    }

    private static void problem(HttpServletResponse res, ObjectMapper mapper, HttpStatus status) throws java.io.IOException {
        res.setStatus(status.value());
        res.setContentType(MediaType.APPLICATION_PROBLEM_JSON_VALUE);
        mapper.writeValue(res.getOutputStream(),ProblemDetail.forStatus(status));
    }
}

