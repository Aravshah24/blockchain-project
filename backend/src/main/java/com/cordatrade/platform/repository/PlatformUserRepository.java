package com.cordatrade.platform.repository;

import com.cordatrade.platform.entity.PlatformUser;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface PlatformUserRepository extends MongoRepository<PlatformUser, String> {
    Optional<PlatformUser> findByEmail(String email);
    boolean existsByEmail(String email);
}
