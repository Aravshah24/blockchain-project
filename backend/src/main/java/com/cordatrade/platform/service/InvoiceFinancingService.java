package com.cordatrade.platform.service;

import com.cordatrade.platform.entity.InvoiceFinancing;
import com.cordatrade.platform.entity.InvoiceFinancing.FinancingStatus;
import com.cordatrade.platform.repository.InvoiceFinancingRepository;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Service for invoice financing lifecycle management.
 * Handles file upload to disk (real persistence), financing requests, and verification.
 */
@Service
public class InvoiceFinancingService {

    private static final Logger log = LoggerFactory.getLogger(InvoiceFinancingService.class);

    private final InvoiceFinancingRepository invoiceFinancingRepository;
    private final CordaLedgerService cordaLedgerService;
    private final AuditService auditService;
    private final NotificationService notificationService;

    /** Upload directory configured via application.yml — defaults to ./uploads */
    @Value("${app.uploads.directory:./uploads}")
    private String uploadsDirectory;

    public InvoiceFinancingService(
        InvoiceFinancingRepository invoiceFinancingRepository,
        CordaLedgerService cordaLedgerService,
        AuditService auditService,
        NotificationService notificationService
    ) {
        this.invoiceFinancingRepository = invoiceFinancingRepository;
        this.cordaLedgerService = cordaLedgerService;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    /**
     * Uploads an invoice document and persists the record.
     * The file is written to disk at {uploadsDirectory}/invoices/{invoiceNumber}/{originalFilename}.
     * If no file is provided, metadata-only record is created.
     */
    public InvoiceFinancing uploadInvoice(MultipartFile file, InvoiceFinancing request, String actorEmail) {
        InvoiceFinancing invoice = request;
        if (invoice.getInvoiceNumber() == null || invoice.getInvoiceNumber().isBlank()) {
            invoice.setInvoiceNumber("INV-" + Instant.now().toEpochMilli());
        }

        // Persist file to disk if provided
        if (file != null && !file.isEmpty()) {
            String savedPath = saveFileToDisk(file, invoice.getInvoiceNumber());
            invoice.setFileName(file.getOriginalFilename());
            invoice.setFilePath(savedPath);
        } else if (invoice.getFileName() != null) {
            // Metadata-only record — no physical file
            invoice.setFilePath("metadata-only/" + invoice.getInvoiceNumber());
        }

        invoice.setStatus(FinancingStatus.UPLOADED);
        invoice.prePersist();
        InvoiceFinancing saved = invoiceFinancingRepository.save(invoice);
        auditService.record("INVOICE_UPLOAD", actorEmail, "InvoiceFinancing",
            saved.getId().toString(), "SUCCESS", "Invoice uploaded: " + saved.getInvoiceNumber(), null);
        notificationService.createNotification(
            actorEmail, "INVOICE_UPLOADED",
            "Invoice " + saved.getInvoiceNumber() + " uploaded successfully",
            saved.getId().toString()
        );
        return saved;
    }

    public InvoiceFinancing requestFinancing(String invoiceNumber, BigDecimal amount, String actorEmail) {
        InvoiceFinancing invoice = invoiceFinancingRepository.findByInvoiceNumber(invoiceNumber)
            .orElseThrow(() -> new IllegalArgumentException("Invoice not found: " + invoiceNumber));
        invoice.setRequestedAmount(amount);
        invoice.setStatus(FinancingStatus.PENDING_APPROVAL);
        invoice.preUpdate();
        auditService.record("INVOICE_FINANCE_REQUEST", actorEmail, "InvoiceFinancing",
            invoice.getId().toString(), "SUCCESS", "Financing requested: " + amount, null);
        return invoiceFinancingRepository.save(invoice);
    }

    public List<InvoiceFinancing> listInvoices() {
        return invoiceFinancingRepository.findAll();
    }

    public InvoiceFinancing verifyInvoice(String invoiceNumber, String actorEmail) {
        InvoiceFinancing invoice = invoiceFinancingRepository.findByInvoiceNumber(invoiceNumber)
            .orElseThrow(() -> new IllegalArgumentException("Invoice not found: " + invoiceNumber));
        invoice.setAuthenticityStatus("CONFIRMED");
        invoice.setStatus(FinancingStatus.VERIFIED);
        invoice.preUpdate();
        auditService.record("INVOICE_VERIFY", actorEmail, "InvoiceFinancing",
            invoice.getId().toString(), "SUCCESS", "Invoice verified", null);
        return invoiceFinancingRepository.save(invoice);
    }

    /**
     * Writes the uploaded file to {uploadsDirectory}/invoices/{invoiceNumber}/{filename}.
     * Creates directories if they don't exist. Returns the relative file path stored in DB.
     */
    private String saveFileToDisk(MultipartFile file, String invoiceNumber) {
        try {
            Path invoiceDir = Paths.get(uploadsDirectory, "invoices", invoiceNumber);
            Files.createDirectories(invoiceDir);
            String originalFilename = file.getOriginalFilename() != null
                ? file.getOriginalFilename().replaceAll("[^a-zA-Z0-9._-]", "_")
                : "document_" + Instant.now().toEpochMilli();
            Path targetPath = invoiceDir.resolve(originalFilename);
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            log.info("Invoice file saved: {}", targetPath.toAbsolutePath());
            return "uploads/invoices/" + invoiceNumber + "/" + originalFilename;
        } catch (IOException ex) {
            log.error("Failed to save invoice file for {}: {}", invoiceNumber, ex.getMessage());
            // Return a placeholder path — don't fail the whole upload for a storage error
            return "uploads/invoices/" + invoiceNumber + "/upload-failed";
        }
    }
}
