package com.cordatrade.platform.entity;

import java.time.LocalDate;
import java.util.List;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.index.Indexed;

@Getter
@Setter
@Document(collection = "shipment_tracking")
public class ShipmentTrackingRecord extends BaseAuditableEntity {

    @Indexed(unique = true)
    private String shipmentNumber;

    @Indexed(unique = true)
    private String orderId;

    private String origin;

    private String destination;

    private String carrier;

    private LocalDate estimatedDelivery;

    private String currentLocation;

    private ShipmentStatus status = ShipmentStatus.IN_TRANSIT;

    private int progress = 0;

    private List<ShipmentTimelineEvent> timeline;

    private String blockchainHash;

    public enum ShipmentStatus {
        IN_TRANSIT,
        PORT_PROCESSING,
        DELIVERED,
        VERIFIED,
        PENDING
    }

    public record ShipmentTimelineEvent(String event, LocalDate date, String status) {}
}
