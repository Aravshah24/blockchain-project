package com.cordatrade.platform.repository;

import com.cordatrade.platform.entity.TradeDocument;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TradeDocumentRepository extends MongoRepository<TradeDocument, String> {
    List<TradeDocument> findByTradeId(String tradeId);
    List<TradeDocument> findByLocId(String locId);
    List<TradeDocument> findByShipmentId(String shipmentId);
}
