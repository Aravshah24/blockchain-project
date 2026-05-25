package com.cordatrade.platform.controller;

import com.cordatrade.platform.dto.AuthDtos.ApiResponse;
import com.cordatrade.platform.entity.TradeContract;
import com.cordatrade.platform.service.TradeService;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/trades")
public class TradeController {

    private final TradeService tradeService;

    public TradeController(TradeService tradeService) {
        this.tradeService = tradeService;
    }

    @PostMapping("/create")
    public ResponseEntity<ApiResponse<Map<String, Object>>> create(@RequestBody TradeContract request, Authentication authentication) {
        TradeContract trade = tradeService.createTrade(request, authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Trade created", Instant.now(), tradeService.toCompactResponse(trade)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> list() {
        List<Map<String, Object>> trades = tradeService.listTrades().stream().map(tradeService::toCompactResponse).toList();
        return ResponseEntity.ok(new ApiResponse<>(true, "Trade contracts", Instant.now(), trades));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> get(@PathVariable String id) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Trade contract", Instant.now(), tradeService.toCompactResponse(tradeService.getTrade(id))));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> update(@PathVariable String id, @RequestBody TradeContract request) {
        TradeContract updated = tradeService.updateTrade(id, request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Trade contract updated", Instant.now(), tradeService.toCompactResponse(updated)));
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<ApiResponse<Map<String, Object>>> approve(@PathVariable String id, Authentication authentication) {
        TradeContract approved = tradeService.approveTrade(id, authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Trade approved", Instant.now(), tradeService.toCompactResponse(approved)));
    }
}
