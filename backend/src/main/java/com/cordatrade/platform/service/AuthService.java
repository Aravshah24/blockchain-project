package com.cordatrade.platform.service;

import com.cordatrade.platform.dto.AuthDtos.ApiResponse;
import com.cordatrade.platform.dto.AuthDtos.LoginRequest;
import com.cordatrade.platform.dto.AuthDtos.RefreshRequest;
import com.cordatrade.platform.dto.AuthDtos.RegisterRequest;
import com.cordatrade.platform.dto.AuthDtos.TokenResponse;
import com.cordatrade.platform.entity.Institution;
import com.cordatrade.platform.entity.PlatformUser;
import com.cordatrade.platform.entity.RefreshToken;
import com.cordatrade.platform.entity.Role;
import com.cordatrade.platform.exception.ResourceNotFoundException;
import com.cordatrade.platform.repository.InstitutionRepository;
import com.cordatrade.platform.repository.PlatformUserRepository;
import com.cordatrade.platform.repository.RefreshTokenRepository;
import com.cordatrade.platform.security.JwtProperties;
import com.cordatrade.platform.security.JwtService;
import com.cordatrade.platform.util.UserMapper;
import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Set;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final PlatformUserRepository userRepository;
    private final InstitutionRepository institutionRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final JwtProperties jwtProperties;
    private final AuditService auditService;

    public AuthService(
        AuthenticationManager authenticationManager,
        PlatformUserRepository userRepository,
        InstitutionRepository institutionRepository,
        RefreshTokenRepository refreshTokenRepository,
        PasswordEncoder passwordEncoder,
        JwtService jwtService,
        JwtProperties jwtProperties,
        AuditService auditService
    ) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.institutionRepository = institutionRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.jwtProperties = jwtProperties;
        this.auditService = auditService;
    }

    public TokenResponse login(LoginRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        PlatformUser user = userRepository.findByEmail(request.email())
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        if (user.getRole() != request.role()) {
            throw new IllegalArgumentException("Role mismatch for provided user");
        }

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);
        storeRefreshToken(user, refreshToken);
        auditService.record("LOGIN", user.getEmail(), "AUTH", user.getId().toString(), "SUCCESS", "User logged in", null);
        return new TokenResponse(accessToken, refreshToken, "Bearer", jwtProperties.accessTokenTtlMinutes() * 60, UserMapper.toResponse(user));
    }

    public TokenResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists");
        }

        final Role userRole = request.role();
        Institution institution = null;
        if (request.institution() != null && !request.institution().isBlank()) {
            final String instType = userRole == Role.IMPORTER ? "IMPORTER" :
                                    userRole == Role.EXPORTER ? "EXPORTER" :
                                    userRole == Role.BANK_OFFICER ? "BANK" :
                                    userRole == Role.SHIPPING_AGENCY ? "SHIPPING_AGENCY" : "ADMIN";
            institution = institutionRepository.findByName(request.institution())
                .orElseGet(() -> {
                    Institution created = new Institution();
                    created.setName(request.institution());
                    created.setInstitutionType(instType);
                    created.setActive(true);
                    created.prePersist();
                    return institutionRepository.save(created);
                });
        }

        PlatformUser user = new PlatformUser();
        user.setEmail(request.email());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setFullName(request.fullName());
        user.setRole(userRole);
        user.setInstitution(institution);
        if (institution != null) {
            user.setInstitutionId(institution.getId());
            user.setInstitutionType(institution.getInstitutionType());
        }
        
        // Initialize default risk profile for Importers
        if (userRole == Role.IMPORTER) {
            user.setCreditLimit(new java.math.BigDecimal("1000000.00"));
            user.setCreditUsed(java.math.BigDecimal.ZERO);
            user.setRiskScore(20);
            user.setKycStatus("VERIFIED");
        } else {
            user.setCreditLimit(java.math.BigDecimal.ZERO);
            user.setCreditUsed(java.math.BigDecimal.ZERO);
            user.setRiskScore(0);
            user.setKycStatus("NOT_APPLICABLE");
        }

        user.setAvatarUrl("https://api.dicebear.com/7.x/avataaars/svg?seed=" + request.email());
        user.setNodeName(institution != null ? "corda-node-" + institution.getName().toLowerCase().replaceAll("[^a-z0-9]", "") : "corda-node-01");
        user.setNodeStatus("Connected");
        user.setPermissions(defaultPermissions(userRole));
        user.prePersist();
        PlatformUser saved = userRepository.save(user);

        String accessToken = jwtService.generateAccessToken(saved);
        String refreshToken = jwtService.generateRefreshToken(saved);
        storeRefreshToken(saved, refreshToken);
        auditService.record("REGISTER", saved.getEmail(), "AUTH", saved.getId().toString(), "SUCCESS", "User registered", null);
        return new TokenResponse(accessToken, refreshToken, "Bearer", jwtProperties.accessTokenTtlMinutes() * 60, UserMapper.toResponse(saved));
    }

    public TokenResponse refresh(RefreshRequest request) {
        RefreshToken token = refreshTokenRepository.findByToken(request.refreshToken())
            .orElseThrow(() -> new IllegalArgumentException("Invalid refresh token"));
        if (token.isRevoked() || token.getExpiresAt().isBefore(Instant.now())) {
            throw new IllegalArgumentException("Refresh token expired or revoked");
        }

        PlatformUser user = token.getUser();
        String accessToken = jwtService.generateAccessToken(user);
        String newRefreshToken = jwtService.generateRefreshToken(user);
        token.setRevoked(true);
        token.preUpdate();
        refreshTokenRepository.save(token);
        storeRefreshToken(user, newRefreshToken);
        return new TokenResponse(accessToken, newRefreshToken, "Bearer", jwtProperties.accessTokenTtlMinutes() * 60, UserMapper.toResponse(user));
    }

    private void storeRefreshToken(PlatformUser user, String tokenValue) {
        RefreshToken refreshToken = new RefreshToken();
        refreshToken.setUser(user);
        refreshToken.setToken(tokenValue);
        refreshToken.setExpiresAt(Instant.now().plusSeconds(jwtProperties.refreshTokenTtlDays() * 24 * 60 * 60));
        refreshToken.prePersist();
        refreshTokenRepository.save(refreshToken);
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
