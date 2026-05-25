package com.cordatrade.platform.util;

import com.cordatrade.platform.dto.AuthDtos.UserResponse;
import com.cordatrade.platform.entity.PlatformUser;
import java.util.LinkedHashSet;

public final class UserMapper {
    private UserMapper() {}

    public static UserResponse toResponse(PlatformUser user) {
        String institution = user.getInstitution() != null ? user.getInstitution().getName() : null;
        return new UserResponse(
            user.getId().toString(),
            user.getEmail(),
            user.getFullName(),
            user.getRole(),
            institution,
            user.getAvatarUrl(),
            new LinkedHashSet<>(user.getPermissions()),
            user.getNodeName(),
            user.getNodeStatus()
        );
    }
}
