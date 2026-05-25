package com.cordatrade.platform.repository;

import com.cordatrade.platform.entity.ShipmentTrackingRecord;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ShipmentTrackingRepository extends MongoRepository<ShipmentTrackingRecord, String> {
    Optional<ShipmentTrackingRecord> findByShipmentNumber(String shipmentNumber);
    Optional<ShipmentTrackingRecord> findByOrderId(String orderId);
}
