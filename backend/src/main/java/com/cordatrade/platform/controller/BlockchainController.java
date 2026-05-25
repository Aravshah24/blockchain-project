package com.cordatrade.platform.controller;

import com.cordatrade.platform.dto.AuthDtos.ApiResponse;
import com.cordatrade.platform.service.BlockchainService;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/blockchain")
public class BlockchainController {

    private final BlockchainService blockchainService;

    public BlockchainController(BlockchainService blockchainService) {
        this.blockchainService = blockchainService;
    }

    @GetMapping("/transactions")
    public ResponseEntity<ApiResponse<List<Map<String, Object>>>> transactions() {
        List<Map<String, Object>> transactions = blockchainService.listTransactions().stream().map(blockchainService::toCompactResponse).toList();
        return ResponseEntity.ok(new ApiResponse<>(true, "Blockchain transactions", Instant.now(), transactions));
    }

    @GetMapping("/transaction/{hash}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> transaction(@PathVariable String hash) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Blockchain transaction", Instant.now(), blockchainService.toCompactResponse(blockchainService.getTransactionByHash(hash))));
    }

    @GetMapping("/flows")
    public ResponseEntity<ApiResponse<Map<String, Object>>> flows() {
        return ResponseEntity.ok(new ApiResponse<>(true, "Flows", Instant.now(), blockchainService.getFlows()));
    }

    @GetMapping("/flow-status/{flowId}")
    public ResponseEntity<ApiResponse<Map<String, Object>>> flowStatus(@PathVariable String flowId) {
        return ResponseEntity.ok(new ApiResponse<>(true, "Flow status", Instant.now(), blockchainService.getFlowStatus(flowId)));
    }
}
