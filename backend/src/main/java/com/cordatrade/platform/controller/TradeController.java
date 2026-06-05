package com.cordatrade.platform.controller;

import com.cordatrade.platform.dto.AuthDtos.ApiResponse;
import com.cordatrade.platform.entity.TradeContract;
import com.cordatrade.platform.service.TradeService;
import java.time.Instant;
import java.util.List;
import java.util.Map;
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
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> list(Authentication authentication) {
        List<Map<String, Object>> trades = tradeService.listTrades(authentication.getName()).stream().map(tradeService::toCompactResponse).toList();
        return ResponseEntity.ok(new ApiResponse<>(true, "Trade contracts", Instant.now(), trades));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> get(@PathVariable String id, Authentication authentication) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Trade contract", Instant.now(), tradeService.toCompactResponse(tradeService.getTrade(id, authentication.getName()))));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> update(@PathVariable String id, @RequestBody TradeContract request) {
        TradeContract updated = tradeService.updateTrade(id, request);
        return ResponseEntity.ok(new ApiResponse<>(true, "Trade contract updated", Instant.now(), tradeService.toCompactResponse(updated)));
    }

    @PostMapping("/{id}/exporter-approve")
    public ResponseEntity<ApiResponse<Map<String, Object>>> exporterApprove(@PathVariable String id, Authentication authentication) {
        TradeContract approved = tradeService.approveTrade(id, authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Trade approved by exporter", Instant.now(), tradeService.toCompactResponse(approved)));
    }

    @PostMapping("/{id}/request-loc")
    public ResponseEntity<ApiResponse<Map<String, Object>>> requestLoc(@PathVariable String id, Authentication authentication) {
        TradeContract locRequested = tradeService.requestLoc(id, authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Letter of Credit requested", Instant.now(), tradeService.toCompactResponse(locRequested)));
    }

    @PostMapping("/{id}/bank-approve-loc")
    public ResponseEntity<ApiResponse<Map<String, Object>>> bankApproveLoc(@PathVariable String id, Authentication authentication) {
        TradeContract locIssued = tradeService.issueLoc(id, authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Letter of Credit issued", Instant.now(), tradeService.toCompactResponse(locIssued)));
    }

    @PostMapping("/{id}/ship-goods")
    public ResponseEntity<ApiResponse<Map<String, Object>>> shipGoods(@PathVariable String id, @RequestBody Map<String, String> body, Authentication authentication) {
        String shipmentNumber = body.get("shipmentNumber");
        String carrier = body.get("carrier");
        String origin = body.get("origin");
        String destination = body.get("destination");
        TradeContract shipped = tradeService.shipGoods(id, shipmentNumber, carrier, origin, destination, authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Goods shipped, tracking record created", Instant.now(), tradeService.toCompactResponse(shipped)));
    }

    @PostMapping("/{id}/confirm-delivery")
    public ResponseEntity<ApiResponse<Map<String, Object>>> confirmDelivery(@PathVariable String id, Authentication authentication) {
        TradeContract delivered = tradeService.confirmDelivery(id, authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Delivery confirmed", Instant.now(), tradeService.toCompactResponse(delivered)));
    }

    @PostMapping("/{id}/release-settlement")
    public ResponseEntity<ApiResponse<Map<String, Object>>> releaseSettlement(@PathVariable String id, Authentication authentication) {
        TradeContract settled = tradeService.releaseSettlement(id, authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Settlement released and processed", Instant.now(), tradeService.toCompactResponse(settled)));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<ApiResponse<Map<String, Object>>> complete(@PathVariable String id, Authentication authentication) {
        TradeContract completed = tradeService.completeTrade(id, authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Trade contract completed", Instant.now(), tradeService.toCompactResponse(completed)));
    }

    @PostMapping("/{id}/reject")
    public ResponseEntity<ApiResponse<Map<String, Object>>> reject(@PathVariable String id, @RequestBody Map<String, String> body, Authentication authentication) {
        TradeContract rejected = tradeService.rejectTrade(id, body.get("reason"), authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Trade contract rejected", Instant.now(), tradeService.toCompactResponse(rejected)));
    }

    @GetMapping("/{id}/timeline")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> timeline(@PathVariable String id, Authentication authentication) {
        List<Map<String, Object>> timeline = tradeService.getTradeTimeline(id, authentication.getName());
        return ResponseEntity.ok(new ApiResponse<>(true, "Trade timeline", Instant.now(), timeline));
    }
}
