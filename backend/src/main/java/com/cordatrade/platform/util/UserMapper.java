package com.cordatrade.platform.util;

import com.cordatrade.platform.dto.AuthDtos.UserResponse;
import com.cordatrade.platform.entity.PlatformUser;
import java.util.LinkedHashSet;

public final class UserMapper {
    private UserMapper() {}

    public static UserResponse toResponse(PlatformUser user) {
        String institution = user.getInstitution() != null ? user.getInstitution().getName() : null;
        String instId = user.getInstitution() != null ? user.getInstitution().getId() : user.getInstitutionId();
        String instType = user.getInstitution() != null ? user.getInstitution().getInstitutionType() : user.getInstitutionType();
        return new UserResponse(
            user.getId().toString(),
            user.getEmail(),
            user.getFullName(),
            user.getRole(),
            institution,
            instId,
            instType,
            user.getCreditLimit(),
            user.getCreditUsed(),
            user.getRiskScore(),
            user.getKycStatus(),
            user.getAvatarUrl(),
            new LinkedHashSet<>(user.getPermissions()),
            user.getNodeName(),
            user.getNodeStatus()
        );
    }
}
