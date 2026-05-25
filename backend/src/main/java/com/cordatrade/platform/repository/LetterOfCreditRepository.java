package com.cordatrade.platform.repository;

import com.cordatrade.platform.entity.LetterOfCredit;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface LetterOfCreditRepository extends MongoRepository<LetterOfCredit, String> {
    Optional<LetterOfCredit> findByLocNumber(String locNumber);
    boolean existsByLocNumber(String locNumber);
}
