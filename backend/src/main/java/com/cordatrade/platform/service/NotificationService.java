package com.cordatrade.platform.service;

import com.cordatrade.platform.entity.Notification;
import com.cordatrade.platform.repository.NotificationRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

/**
 * Service for creating, persisting and broadcasting notifications via WebSocket.
 * Other services should call createNotification() to trigger both DB persistence and real-time push.
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    private final NotificationRepository notificationRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public NotificationService(NotificationRepository notificationRepository, SimpMessagingTemplate messagingTemplate) {
        this.notificationRepository = notificationRepository;
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Creates and broadcasts a notification for a recipient.
     * Called from TradeService, LetterOfCreditService, FraudService, SettlementService.
     *
     * @param recipientEmail email of the intended notification recipient
     * @param category       event category e.g. TRADE_APPROVED, SETTLEMENT_INITIATED
     * @param message        human-readable message
     * @param referenceId    entity ID related to this notification (tradeId, fraudAlertId, etc.)
     */
    public Notification createNotification(String recipientEmail, String category, String message, String referenceId) {
        Notification notification = new Notification();
        notification.setRecipientEmail(recipientEmail);
        notification.setTitle(formatTitle(category));
        notification.setMessage(message);
        notification.setCategory(category);
        notification.setReferenceId(referenceId);
        notification.setReadFlag(false);
        notification.prePersist();
        return publish(notification);
    }

    public Notification publish(Notification notification) {
        if (notification.getId() == null) {
            notification.prePersist();
        } else {
            notification.preUpdate();
        }
        Notification saved = notificationRepository.save(notification);
        try {
            // Push real-time notification via WebSocket to recipient-specific topic
            messagingTemplate.convertAndSend("/topic/notifications/" + saved.getRecipientEmail(), saved);
            // Also push to global notification feed for dashboards
            messagingTemplate.convertAndSend("/topic/notifications", saved);
        } catch (Exception ex) {
            // WebSocket failure should not prevent notification from being persisted
            log.warn("WebSocket notification delivery failed for {}: {}", saved.getRecipientEmail(), ex.getMessage());
        }
        return saved;
    }

    public List<Notification> listForRecipient(String recipientEmail) {
        return notificationRepository.findByRecipientEmailOrderByCreatedAtDesc(recipientEmail);
    }

    public Notification markRead(String notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new IllegalArgumentException("Notification not found"));
        notification.setReadFlag(true);
        notification.preUpdate();
        return notificationRepository.save(notification);
    }

    private String formatTitle(String category) {
        if (category == null) return "Notification";
        String lower = category.replace('_', ' ').toLowerCase();
        String[] words = lower.split(" ");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty()) {
                sb.append(Character.toUpperCase(word.charAt(0)));
                if (word.length() > 1) sb.append(word.substring(1));
                sb.append(' ');
            }
        }
        return sb.toString().trim();
    }
}
