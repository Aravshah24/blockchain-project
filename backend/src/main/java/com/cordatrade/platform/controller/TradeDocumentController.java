package com.cordatrade.platform.controller;

import com.cordatrade.platform.dto.AuthDtos.ApiResponse;
import com.cordatrade.platform.entity.TradeDocument;
import com.cordatrade.platform.service.TradeDocumentService;
import java.time.Instant;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/documents")
public class TradeDocumentController {

    private final TradeDocumentService tradeDocumentService;

    public TradeDocumentController(TradeDocumentService tradeDocumentService) {
        this.tradeDocumentService = tradeDocumentService;
    }

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<TradeDocument>> uploadFile(
        @RequestParam("file") MultipartFile file,
        @RequestParam("fileType") String fileType,
        @RequestParam(value = "tradeId", required = false) String tradeId,
        @RequestParam(value = "locId", required = false) String locId,
        @RequestParam(value = "shipmentId", required = false) String shipmentId,
        Authentication authentication
    ) {
        TradeDocument stored = tradeDocumentService.storeDocument(file, fileType, tradeId, locId, shipmentId, authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Document uploaded successfully", Instant.now(), stored));
    }

    @GetMapping("/trade/{tradeId}")
    public ResponseEntity<ApiResponse<List<TradeDocument>>> getByTrade(@PathVariable String tradeId) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Trade documents", Instant.now(), tradeDocumentService.getDocumentsForTrade(tradeId)));
    }

    @GetMapping("/loc/{locId}")
    public ResponseEntity<ApiResponse<List<TradeDocument>>> getByLoc(@PathVariable String locId) {
        return ResponseEntity.ok(new ApiResponse<>(true, "LoC documents", Instant.now(), tradeDocumentService.getDocumentsForLoc(locId)));
    }

    @GetMapping("/shipment/{shipmentId}")
    public ResponseEntity<ApiResponse<List<TradeDocument>>> getByShipment(@PathVariable String shipmentId) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Shipment documents", Instant.now(), tradeDocumentService.getDocumentsForShipment(shipmentId)));
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadDocument(@PathVariable String id) {
        TradeDocument doc = tradeDocumentService.getDocument(id);
        byte[] data = tradeDocumentService.loadDocumentFile(doc);
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(doc.getContentType() != null ? doc.getContentType() : "application/octet-stream"))
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + doc.getFileName() + "\"")
            .body(data);
    }
}
