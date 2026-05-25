package com.cordatrade.platform.repository;

import com.cordatrade.platform.entity.InvoiceFinancing;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface InvoiceFinancingRepository extends MongoRepository<InvoiceFinancing, String> {
    Optional<InvoiceFinancing> findByInvoiceNumber(String invoiceNumber);
    boolean existsByInvoiceNumber(String invoiceNumber);
}
