package com.cordatrade.platform.service;

import com.cordatrade.platform.entity.BlockchainTransaction;
import com.cordatrade.platform.repository.BlockchainTransactionRepository;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class BlockchainService {

    private final BlockchainTransactionRepository blockchainTransactionRepository;
    private final CordaLedgerService cordaLedgerService;

    public BlockchainService(BlockchainTransactionRepository blockchainTransactionRepository, CordaLedgerService cordaLedgerService) {
        this.blockchainTransactionRepository = blockchainTransactionRepository;
        this.cordaLedgerService = cordaLedgerService;
    }

    public List<BlockchainTransaction> listTransactions() {
        return blockchainTransactionRepository.findAll();
    }

    public BlockchainTransaction getTransactionByHash(String hash) {
        return blockchainTransactionRepository.findByTxHash(hash)
            .orElseThrow(() -> new IllegalArgumentException("Blockchain transaction not found"));
    }

    public Map<String, Object> getFlows() {
        return Map.of(
            "tradeCreationFlow", "TradeCreationFlow",
            "letterOfCreditFlow", "LetterOfCreditFlow",
            "invoiceFinancingFlow", "InvoiceFinancingFlow",
            "shipmentVerificationFlow", "ShipmentVerificationFlow",
            "interbankSettlementFlow", "InterbankSettlementFlow",
            "fraudCheckFlow", "FraudCheckFlow"
        );
    }

    public Map<String, Object> getFlowStatus(String flowId) {
        return cordaLedgerService.getFlowStatus(flowId);
    }

    public Map<String, Object> getNotaryVerification(String txHash) {
        return cordaLedgerService.getNotaryVerification(txHash);
    }

    public Map<String, Object> toCompactResponse(BlockchainTransaction tx) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", tx.getId().toString());
        response.put("hash", tx.getTxHash());
        response.put("flowId", tx.getFlowId());
        response.put("nodeName", tx.getNodeName());
        response.put("contractType", tx.getContractType());
        response.put("notaryValidation", tx.isNotaryVerified());
        response.put("timestamp", tx.getOccurredAt());
        response.put("status", tx.getStatus().name().replace('_', ' '));
        return response;
    }
}
