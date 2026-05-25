package com.cordatrade.platform.service;

import com.cordatrade.platform.entity.BlockchainTransaction;
import com.cordatrade.platform.entity.BlockchainTransaction.TransactionStatus;
import com.cordatrade.platform.repository.BlockchainTransactionRepository;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

/**
 * Manages the Corda ledger integration layer.
 * Records Corda flow invocations as local BlockchainTransaction records and
 * broadcasts new transaction events over WebSocket for real-time dashboard updates.
 */
@Service
public class CordaLedgerService {

    private final com.cordatrade.platform.corda.CordaRpcGateway cordaRpcGateway;
    private final BlockchainTransactionRepository blockchainTransactionRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public CordaLedgerService(
        com.cordatrade.platform.corda.CordaRpcGateway cordaRpcGateway,
        BlockchainTransactionRepository blockchainTransactionRepository,
        SimpMessagingTemplate messagingTemplate
    ) {
        this.cordaRpcGateway = cordaRpcGateway;
        this.blockchainTransactionRepository = blockchainTransactionRepository;
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Records the start of a Corda flow by calling the RPC gateway and persisting
     * the resulting transaction reference. Broadcasts the new tx over WebSocket.
     *
     * @param flowType     e.g. "TradeCreationFlow", "InterbankSettlementFlow"
     * @param contractType e.g. "TradeFinanceContract", "SettlementContract"
     * @param nodeName     target Corda node identifier
     * @param payload      key-value arguments passed to the flow
     */
    public BlockchainTransaction recordFlowStart(
        String flowType, String contractType, String nodeName, Map<String, Object> payload
    ) {
        Map<String, Object> flowResult = cordaRpcGateway.startFlow(flowType, payload);

        BlockchainTransaction tx = new BlockchainTransaction();
        tx.setTxHash(String.valueOf(flowResult.getOrDefault("txHash", UUID.randomUUID().toString())));
        tx.setFlowId(String.valueOf(flowResult.getOrDefault("flowId", UUID.randomUUID().toString())));
        tx.setFlowType(flowType);
        tx.setNodeName(nodeName);
        tx.setContractType(contractType);
        tx.setStatus(TransactionStatus.PENDING_VALIDATION);
        tx.setNotaryVerified(false);
        tx.setPayloadJson(payload.toString());
        tx.setOccurredAt(Instant.now());
        tx.prePersist();
        BlockchainTransaction saved = blockchainTransactionRepository.save(tx);

        // Broadcast new blockchain transaction to all dashboard subscribers in real-time
        try {
            messagingTemplate.convertAndSend("/topic/transactions", Map.of(
                "id", saved.getId().toString(),
                "hash", saved.getTxHash(),
                "flowType", saved.getFlowType(),
                "nodeName", saved.getNodeName(),
                "status", saved.getStatus().name(),
                "occurredAt", saved.getOccurredAt().toString()
            ));
        } catch (Exception ex) {
            // WebSocket broadcast failure must not fail the transaction recording
        }
        return saved;
    }

    public List<BlockchainTransaction> getTransactions() {
        return blockchainTransactionRepository.findAll();
    }

    public BlockchainTransaction getTransactionByHash(String hash) {
        return blockchainTransactionRepository.findByTxHash(hash)
            .orElseThrow(() -> new IllegalArgumentException("Transaction not found"));
    }

    public Map<String, Object> getFlowStatus(String flowId) {
        return cordaRpcGateway.getFlowStatus(flowId);
    }

    public Map<String, Object> getNotaryVerification(String txHash) {
        return cordaRpcGateway.getNotaryVerification(txHash);
    }
}
