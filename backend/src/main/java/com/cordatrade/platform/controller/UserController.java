package com.cordatrade.platform.controller;

import com.cordatrade.platform.dto.AuthDtos.ApiResponse;
import com.cordatrade.platform.entity.PlatformUser;
import com.cordatrade.platform.service.UserService;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for user management and profile operations.
 * Admin-level endpoints (list all, create user) are guarded by ADMIN role.
 * Profile endpoints (me, update, settings) are available to all authenticated users.
 */
@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    /** GET /api/users — list all platform users (admin only) */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'BANK_OFFICER')")
    public ResponseEntity<ApiResponse<List<?>>> list() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Users", Instant.now(),
            userService.listUsers().stream().map(userService::toProfileResponse).toList()));
    }

    /** GET /api/users/me — get the current authenticated user's profile */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<?>> me(Authentication authentication) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Profile", Instant.now(),
            userService.toProfileResponse(userService.getProfile(authentication.getName()))));
    }

    /** GET /api/users/{id} — get a specific user by ID */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'BANK_OFFICER')")
    public ResponseEntity<ApiResponse<?>> getById(@PathVariable String id) {
        return ResponseEntity.ok(new ApiResponse<>(true, "User", Instant.now(),
            userService.toProfileResponse(userService.getUser(id))));
    }

    /** POST /api/users — create a new platform user (admin only) */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> create(@RequestBody PlatformUser request) {
        PlatformUser created = userService.createUser(request);
        return ResponseEntity.ok(new ApiResponse<>(true, "User created", Instant.now(),
            userService.toProfileResponse(created)));
    }

    /** PUT /api/users/{id} — update a user's profile fields */
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<?>> update(
        @PathVariable String id,
        @RequestBody PlatformUser request,
        Authentication authentication
    ) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Profile updated", Instant.now(),
            userService.toProfileResponse(userService.updateProfile(id, request))));
    }

    /**
     * POST /api/users/me/notification-settings — persist user notification preferences.
     * Body is a free-form map of settings; stored as JSON on the user entity.
     */
    @PostMapping("/me/notification-settings")
    public ResponseEntity<ApiResponse<?>> updateNotificationSettings(
        @RequestBody Map<String, Object> settings,
        Authentication authentication
    ) {
        userService.updateNotificationSettings(authentication.getName(), settings);
        return ResponseEntity.ok(new ApiResponse<>(true, "Notification settings saved", Instant.now(), null));
    }

    /**
     * POST /api/users/me/security-settings — update password / 2FA preferences.
     * Body can include: { currentPassword, newPassword } or { twoFactorEnabled: true/false }
     */
    @PostMapping("/me/security-settings")
    public ResponseEntity<ApiResponse<?>> updateSecuritySettings(
        @RequestBody Map<String, Object> settings,
        Authentication authentication
    ) {
        userService.updateSecuritySettings(authentication.getName(), settings);
        return ResponseEntity.ok(new ApiResponse<>(true, "Security settings saved", Instant.now(), null));
    }
}
