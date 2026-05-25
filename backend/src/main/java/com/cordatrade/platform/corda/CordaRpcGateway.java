package com.cordatrade.platform.corda;

import java.util.List;
import java.util.Map;

public interface CordaRpcGateway {
    Map<String, Object> startFlow(String flowClassName, Map<String, Object> arguments);
    List<Map<String, Object>> queryVault(String stateTypeName);
    List<Map<String, Object>> fetchTransactions();
    Map<String, Object> getFlowStatus(String flowId);
    Map<String, Object> getNotaryVerification(String txHash);
    boolean isConnected();
}
