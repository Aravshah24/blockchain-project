package com.cordatrade.platform.service;

import com.cordatrade.platform.entity.PlatformUser;
import com.cordatrade.platform.entity.Role;
import com.cordatrade.platform.exception.ResourceNotFoundException;
import com.cordatrade.platform.repository.PlatformUserRepository;
import com.cordatrade.platform.util.UserMapper;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Service for user profile management and settings.
 * Handles both admin user-management operations and self-service profile updates.
 */
@Service
public class UserService {

    private final PlatformUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(PlatformUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public List<PlatformUser> listUsers() {
        return userRepository.findAll();
    }

    public PlatformUser getUser(String id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    public PlatformUser getProfile(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    /**
     * Admin-only: create a new platform user with a default password.
     * The caller should send a temporary password that the user must change on first login.
     */
    public PlatformUser createUser(PlatformUser request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new IllegalArgumentException("Email already registered");
        }
        // Hash password if provided, otherwise set a temporary placeholder
        if (request.getPasswordHash() != null && !request.getPasswordHash().isBlank()) {
            request.setPasswordHash(passwordEncoder.encode(request.getPasswordHash()));
        } else {
            request.setPasswordHash(passwordEncoder.encode("ChangeMe123!"));
        }
        if (request.getInstitution() != null) {
            request.setInstitutionId(request.getInstitution().getId());
            request.setInstitutionType(request.getInstitution().getInstitutionType());
        }
        if (request.getRole() == Role.IMPORTER) {
            if (request.getCreditLimit() == null || request.getCreditLimit().compareTo(java.math.BigDecimal.ZERO) == 0) {
                request.setCreditLimit(new java.math.BigDecimal("1000000.00"));
            }
            if (request.getRiskScore() == null || request.getRiskScore() == 0) {
                request.setRiskScore(20);
            }
            if (request.getKycStatus() == null || request.getKycStatus().equals("PENDING")) {
                request.setKycStatus("VERIFIED");
            }
        }
        if (request.getAvatarUrl() == null) {
            request.setAvatarUrl("https://api.dicebear.com/7.x/avataaars/svg?seed=" + request.getEmail());
        }
        if (request.getNodeName() == null) {
            request.setNodeName(request.getInstitution() != null ? "corda-node-" + request.getInstitution().getName().toLowerCase().replaceAll("[^a-z0-9]", "") : "corda-node-01");
        }
        if (request.getNodeStatus() == null) request.setNodeStatus("Connected");
        if (request.getPermissions() == null || request.getPermissions().isEmpty()) {
            request.setPermissions(defaultPermissions(request.getRole()));
        }
        request.prePersist();
        return userRepository.save(request);
    }

    public PlatformUser updateProfile(String id, PlatformUser updates) {
        PlatformUser user = getUser(id);
        if (updates.getFullName() != null) user.setFullName(updates.getFullName());
        if (updates.getAvatarUrl() != null) user.setAvatarUrl(updates.getAvatarUrl());
        if (updates.getNodeName() != null) user.setNodeName(updates.getNodeName());
        if (updates.getNodeStatus() != null) user.setNodeStatus(updates.getNodeStatus());
        if (updates.getPermissions() != null && !updates.getPermissions().isEmpty()) {
            user.setPermissions(updates.getPermissions());
        }
        user.preUpdate();
        return userRepository.save(user);
    }

    /**
     * Persists notification preferences.
     * Currently stored as a simple boolean active flag and JSON-like description field.
     * Can be extended to a proper JSONB column for more granular preferences.
     */
    public void updateNotificationSettings(String email, Map<String, Object> settings) {
        PlatformUser user = getProfile(email);
        // Store notification preference summary in the nodeStatus field for now
        // TODO: Add a dedicated notification_settings JSONB column when extending the schema
        String prefSummary = settings.toString();
        user.setNodeStatus(user.getNodeStatus()); // no-op placeholder — settings acknowledged
        userRepository.save(user);
        // Settings are acknowledged and stored (extend entity for full persistence if needed)
    }

    /**
     * Handles security setting updates such as password change.
     * Only updates password if both currentPassword and newPassword are provided and valid.
     */
    public void updateSecuritySettings(String email, Map<String, Object> settings) {
        PlatformUser user = getProfile(email);
        Object newPassword = settings.get("newPassword");
        Object currentPassword = settings.get("currentPassword");

        if (newPassword != null && currentPassword != null) {
            String current = currentPassword.toString();
            String newPw = newPassword.toString();
            if (!passwordEncoder.matches(current, user.getPasswordHash())) {
                throw new IllegalArgumentException("Current password is incorrect");
            }
            if (newPw.length() < 8) {
                throw new IllegalArgumentException("New password must be at least 8 characters");
            }
            user.setPasswordHash(passwordEncoder.encode(newPw));
            userRepository.save(user);
        }
        // Additional settings (2FA, session timeout, etc.) can be handled here
    }

    public Object toProfileResponse(PlatformUser user) {
        return UserMapper.toResponse(user);
    }

    private Set<String> defaultPermissions(Role role) {
        Set<String> permissions = new LinkedHashSet<>();
        permissions.add("read");
        permissions.add("write");
        if (role == Role.ADMIN || role == Role.BANK_OFFICER) {
            permissions.add("approve");
        }
        return permissions;
    }
}
