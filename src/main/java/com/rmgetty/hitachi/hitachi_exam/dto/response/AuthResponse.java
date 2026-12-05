package com.rmgetty.hitachi.hitachi_exam.dto.response;

public record AuthResponse(
        String accessToken,
        String tokenType
) {}
