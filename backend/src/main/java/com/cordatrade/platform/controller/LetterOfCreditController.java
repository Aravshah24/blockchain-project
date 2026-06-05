package com.cordatrade.platform.controller;

import com.cordatrade.platform.dto.AuthDtos.ApiResponse;
import com.cordatrade.platform.entity.LetterOfCredit;
import com.cordatrade.platform.service.LetterOfCreditService;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for Letter of Credit operations.
 * Supports creation, listing, individual retrieval, and approval workflows.
 */
@RestController
@RequestMapping("/loc")
public class LetterOfCreditController {

    private final LetterOfCreditService letterOfCreditService;

    public LetterOfCreditController(LetterOfCreditService letterOfCreditService) {
        this.letterOfCreditService = letterOfCreditService;
    }

    /** POST /api/loc/create — create a new Letter of Credit and trigger Corda flow */
    @PostMapping("/create")
    public ResponseEntity<ApiResponse<Map<String, Object>>> create(
        @RequestBody LetterOfCredit request,
        Authentication authentication
    ) {
        LetterOfCredit loc = letterOfCreditService.createLoc(request, authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "LoC created", Instant.now(),
            letterOfCreditService.toCompactResponse(loc)));
    }

    /** GET /api/loc — list all Letters of Credit */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> list(Authentication authentication) {
        List<Map<String, Object>> locs = letterOfCreditService.listLocs(authentication.getName())
            .stream().map(letterOfCreditService::toCompactResponse).toList();
        return ResponseEntity.ok(new ApiResponse<>(true, "Letters of credit", Instant.now(), locs));
    }

    /** GET /api/loc/{id} — get Letter of Credit by ID */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getById(@PathVariable String id, Authentication authentication) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Letter of Credit", Instant.now(),
            letterOfCreditService.toCompactResponse(letterOfCreditService.getLoc(id, authentication.getName()))));
    }

    /** POST /api/loc/{id}/approve — approve a Letter of Credit */
    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<Map<String, Object>>> approve(
        @PathVariable String id,
        Authentication authentication
    ) {
        LetterOfCredit approved = letterOfCreditService.approveLoc(id, authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "LoC approved", Instant.now(),
            letterOfCreditService.toCompactResponse(approved)));
    }
}
