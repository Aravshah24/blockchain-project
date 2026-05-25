package com.cordatrade.platform.websocket;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

/**
 * WebSocket STOMP configuration.
 *
 * Topics exposed (subscribe to these from the frontend):
 *   /topic/transactions       — new blockchain transaction events (broadcast on every Corda flow)
 *   /topic/notifications      — global notification feed
 *   /topic/notifications/{email} — per-user notification stream
 *   /topic/fraud-alerts       — new fraud alert events
 *
 * Connection:
 *   ws://localhost:8080/api/ws (or SockJS at same URL)
 */
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // Enable an in-memory message broker for topic-based subscriptions
        registry.enableSimpleBroker("/topic", "/queue");
        // Prefix for messages sent from clients (if any client-to-server messaging is needed)
        registry.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry
            .addEndpoint("/ws")              // WebSocket handshake endpoint: ws://host/api/ws
            .setAllowedOriginPatterns("*")   // CORS — restrict to specific origins in production
            .withSockJS();                   // Fallback for browsers that don't support native WS
    }
}
