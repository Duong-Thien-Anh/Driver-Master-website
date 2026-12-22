package com.vinhtho.drivingschool.auth.dto;

public record AuthTokens(String accessToken, String refreshToken, long expiresIn) {}
