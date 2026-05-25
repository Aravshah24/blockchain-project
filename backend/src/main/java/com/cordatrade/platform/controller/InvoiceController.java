package com.cordatrade.platform.controller;

import com.cordatrade.platform.dto.AuthDtos.ApiResponse;
import com.cordatrade.platform.entity.InvoiceFinancing;
import com.cordatrade.platform.service.InvoiceFinancingService;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * REST controller for invoice financing operations.
 * Supports multipart file upload, financing requests, and invoice verification.
 *
 * NOTE on multipart: The `request` part is sent as a JSON blob from the frontend.
 * It is received as a raw String and manually deserialized to avoid Spring's
 * inability to auto-deserialize JSON parts in multipart requests without extra config.
 */
@RestController
@RequestMapping("/invoice-financing")
public class InvoiceController {

    private final InvoiceFinancingService invoiceFinancingService;
    private final ObjectMapper objectMapper;

    public InvoiceController(InvoiceFinancingService invoiceFinancingService, ObjectMapper objectMapper) {
        this.invoiceFinancingService = invoiceFinancingService;
        this.objectMapper = objectMapper;
    }

    /**
     * POST /api/invoice-financing — upload an invoice document with metadata.
     * Accepts multipart/form-data with optional file and a JSON `request` part.
     */
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<InvoiceFinancing>> upload(
        @RequestPart(value = "file", required = false) MultipartFile file,
        @RequestPart(value = "request", required = false) String requestJson,
        Authentication authentication
    ) throws Exception {
        InvoiceFinancing body = new InvoiceFinancing();
        if (requestJson != null && !requestJson.isBlank()) {
            // Deserialize the JSON string part manually
            Map<?, ?> map = objectMapper.readValue(requestJson, Map.class);
            if (map.get("invoiceNumber") != null) body.setInvoiceNumber(map.get("invoiceNumber").toString());
            if (map.get("exporterName") != null) body.setExporterName(map.get("exporterName").toString());
            if (map.get("currency") != null) body.setCurrency(map.get("currency").toString());
            if (map.get("requestedAmount") != null) {
                body.setRequestedAmount(new BigDecimal(map.get("requestedAmount").toString()));
            }
        }
        InvoiceFinancing result = invoiceFinancingService.uploadInvoice(file, body, authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Invoice uploaded", Instant.now(), result));
    }

    /** GET /api/invoice-financing — list all invoice financing records */
    @GetMapping
    public ResponseEntity<ApiResponse<List<InvoiceFinancing>>> list() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Invoice financing records", Instant.now(),
            invoiceFinancingService.listInvoices()));
    }

    /**
     * POST /api/invoice-financing/request — request financing for an existing invoice.
     * Body: { invoiceNumber: string, amount: number }
     */
    @PostMapping("/request")
    public ResponseEntity<ApiResponse<InvoiceFinancing>> requestFinancing(
        @RequestBody Map<String, Object> body,
        Authentication authentication
    ) {
        String invoiceNumber = (String) body.get("invoiceNumber");
        BigDecimal amount = body.get("amount") == null
            ? null
            : new BigDecimal(body.get("amount").toString());
        InvoiceFinancing result = invoiceFinancingService.requestFinancing(invoiceNumber, amount, authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Financing requested", Instant.now(), result));
    }

    /**
     * POST /api/invoice-financing/verify — verify invoice authenticity.
     * Body: { invoiceNumber: string }
     */
    @PostMapping("/verify")
    public ResponseEntity<ApiResponse<InvoiceFinancing>> verify(
        @RequestBody Map<String, String> body,
        Authentication authentication
    ) {
        String invoiceNumber = body.get("invoiceNumber");
        InvoiceFinancing result = invoiceFinancingService.verifyInvoice(invoiceNumber, authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Invoice verified", Instant.now(), result));
    }
}
