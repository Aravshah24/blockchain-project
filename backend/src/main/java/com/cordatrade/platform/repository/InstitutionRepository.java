package com.cordatrade.platform.repository;

import com.cordatrade.platform.entity.Institution;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface InstitutionRepository extends MongoRepository<Institution, String> {
    Optional<Institution> findByName(String name);
}
