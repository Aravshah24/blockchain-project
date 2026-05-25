package com.cordatrade.platform.repository;

import com.cordatrade.platform.entity.PlatformUser;
import com.cordatrade.platform.entity.RefreshToken;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface RefreshTokenRepository extends MongoRepository<RefreshToken, String> {
    Optional<RefreshToken> findByToken(String token);
    long deleteByUser(PlatformUser user);
}
