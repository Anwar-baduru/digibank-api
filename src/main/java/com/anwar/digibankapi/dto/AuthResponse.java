package com.anwar.digibankapi.dto;

public record AuthResponse(
        String userId,
        String name,
        String role,
        String message
) {}
