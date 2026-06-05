package com.cordatrade.platform.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.corda")
public record CordaRpcProperties(
    String mode, // SIMULATED or CORDA
    String host,
    int port,
    String username,
    String password,
    int reconnectAttempts,
    long reconnectDelayMs
) {}
