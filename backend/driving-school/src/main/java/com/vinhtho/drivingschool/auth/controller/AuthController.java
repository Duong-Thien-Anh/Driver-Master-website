package com.vinhtho.drivingschool.auth.controller;

import com.vinhtho.drivingschool.auth.dto.AuthTokens;
import com.vinhtho.drivingschool.auth.service.AuthService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService auth;
    record Login(@NotBlank @Email @Size(max=254) String email, @NotBlank @Size(max=72) String password) {}
    record Refresh(@NotNull @Pattern(regexp="[A-Za-z0-9_-]{43}") String refreshToken) {}
    @PostMapping("/login")
    ResponseEntity<AuthTokens> login(@Valid @RequestBody Login input) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(auth.login(input.email(),input.password()));
    }
    @PostMapping("/refresh")
    ResponseEntity<AuthTokens> refresh(@Valid @RequestBody Refresh input) {
        return ResponseEntity.ok().cacheControl(CacheControl.noStore()).body(auth.refresh(input.refreshToken()));
    }
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void logout(@Valid @RequestBody Refresh input) { auth.logout(input.refreshToken()); }
}
