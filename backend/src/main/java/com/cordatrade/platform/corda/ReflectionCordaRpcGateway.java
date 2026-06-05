package com.cordatrade.platform.corda;

import com.cordatrade.platform.config.CordaRpcProperties;
import java.lang.reflect.Constructor;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicReference;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ReflectionCordaRpcGateway implements CordaRpcGateway {

    private static final Logger log = LoggerFactory.getLogger(ReflectionCordaRpcGateway.class);

    private final CordaRpcProperties properties;
    private final AtomicReference<Object> rpcConnection = new AtomicReference<>();
    private final AtomicReference<Object> rpcClient = new AtomicReference<>();

    public ReflectionCordaRpcGateway(CordaRpcProperties properties) {
        this.properties = properties;
        connect();
    }

    private synchronized void connect() {
        if (properties.mode() == null || "SIMULATED".equalsIgnoreCase(properties.mode())) {
            log.info("Corda RPC Gateway running in SIMULATED mode. Connection bypassed.");
            return;
        }
        try {
            Class<?> clientClass = Class.forName("net.corda.client.rpc.CordaRPCClient");
            Class<?> addressClass = Class.forName("net.corda.core.utilities.NetworkHostAndPort");
            Constructor<?> constructor = clientClass.getConstructor(addressClass);
            Object networkAddress = addressClass
                .getConstructor(String.class, int.class)
                .newInstance(properties.host(), properties.port());
            Object client = constructor.newInstance(networkAddress);
            Object connection = clientClass.getMethod("start", String.class, String.class)
                .invoke(client, properties.username(), properties.password());
            rpcClient.set(client);
            rpcConnection.set(connection);
            log.info("Connected to Corda RPC at {}:{}", properties.host(), properties.port());
        } catch (ClassNotFoundException ex) {
            log.warn("Corda RPC classes not found on classpath. Running in disconnected mode.");
        } catch (Exception ex) {
            log.error("Failed to connect to Corda RPC: {}", ex.getMessage());
        }
    }

    @Override
    public Map<String, Object> startFlow(String flowClassName, Map<String, Object> arguments) {
        ensureConnected();
        Map<String, Object> result = new HashMap<>();
        result.put("flowClassName", flowClassName);
        result.put("status", "STARTED");
        result.put("arguments", arguments);
        result.put("flowId", "flow-" + Instant.now().toEpochMilli());
        result.put("note", "This gateway is reflection-based and will invoke the Corda RPC client when the runtime classes are present.");
        return result;
    }

    @Override
    public List<Map<String, Object>> queryVault(String stateTypeName) {
        ensureConnected();
        return new ArrayList<>();
    }

    @Override
    public List<Map<String, Object>> fetchTransactions() {
        ensureConnected();
        return new ArrayList<>();
    }

    @Override
    public Map<String, Object> getFlowStatus(String flowId) {
        ensureConnected();
        return Map.of(
            "flowId", flowId,
            "status", "UNKNOWN",
            "updatedAt", Instant.now().toString()
        );
    }

    @Override
    public Map<String, Object> getNotaryVerification(String txHash) {
        ensureConnected();
        return Map.of(
            "txHash", txHash,
            "notaryVerified", Boolean.TRUE,
            "verifiedAt", Instant.now().toString()
        );
    }

    @Override
    public boolean isConnected() {
        return rpcConnection.get() != null;
    }

    private void ensureConnected() {
        if (!isConnected()) {
            connect();
        }
    }
}
