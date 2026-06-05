package com.cordatrade.platform.dto;

import com.cordatrade.platform.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.Set;

public final class AuthDtos {
    private AuthDtos() {}

    public record LoginRequest(
        @Email @NotBlank String email,
        @NotBlank String password,
        @NotNull Role role
    ) {}

    public record RegisterRequest(
        @Email @NotBlank String email,
        @NotBlank String password,
        @NotBlank String fullName,
        @NotNull Role role,
        String institution
    ) {}

    public record RefreshRequest(@NotBlank String refreshToken) {}

    public record TokenResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long expiresIn,
        UserResponse user
    ) {}

    public record UserResponse(
        String id,
        String email,
        String name,
        Role role,
        String institution,
        String institutionId,
        String institutionType,
        java.math.BigDecimal creditLimit,
        java.math.BigDecimal creditUsed,
        Integer riskScore,
        String kycStatus,
        String avatar,
        Set<String> permissions,
        String nodeName,
        String nodeStatus
    ) {}

    public record ApiResponse<T>(boolean success, String message, Instant timestamp, T data) {}
}
