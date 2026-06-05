package com.cordatrade.platform.service;

import com.cordatrade.platform.entity.TradeDocument;
import com.cordatrade.platform.repository.TradeDocumentRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class TradeDocumentService {

    private final TradeDocumentRepository tradeDocumentRepository;
    private final Path fileStorageLocation;

    public TradeDocumentService(
        TradeDocumentRepository tradeDocumentRepository,
        @Value("${app.uploads.directory:./uploads}") String uploadDir
    ) {
        this.tradeDocumentRepository = tradeDocumentRepository;
        this.fileStorageLocation = Paths.get(uploadDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create the directory where the uploaded files will be stored.", ex);
        }
    }

    public TradeDocument storeDocument(MultipartFile file, String fileType, String tradeId, String locId, String shipmentId, String actorEmail) {
        String originalFileName = file.getOriginalFilename();
        if (originalFileName == null) originalFileName = "file_" + System.currentTimeMillis();
        
        String cleanFileName = Paths.get(originalFileName).getFileName().toString();
        String storedFileName = UUID.randomUUID().toString() + "_" + cleanFileName;

        try {
            Path targetLocation = this.fileStorageLocation.resolve(storedFileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);

            TradeDocument doc = new TradeDocument();
            doc.setFileName(originalFileName);
            doc.setFileType(fileType);
            doc.setFilePath(targetLocation.toString());
            doc.setFileSize(file.getSize());
            doc.setContentType(file.getContentType());
            doc.setTradeId(tradeId);
            doc.setLocId(locId);
            doc.setShipmentId(shipmentId);
            doc.setUploadedBy(actorEmail);
            doc.prePersist();
            return tradeDocumentRepository.save(doc);
        } catch (IOException ex) {
            throw new RuntimeException("Could not store file " + originalFileName + ". Please try again!", ex);
        }
    }

    public List<TradeDocument> getDocumentsForTrade(String tradeId) {
        return tradeDocumentRepository.findByTradeId(tradeId);
    }

    public List<TradeDocument> getDocumentsForLoc(String locId) {
        return tradeDocumentRepository.findByLocId(locId);
    }

    public List<TradeDocument> getDocumentsForShipment(String shipmentId) {
        return tradeDocumentRepository.findByShipmentId(shipmentId);
    }

    public TradeDocument getDocument(String id) {
        return tradeDocumentRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Document not found with id " + id));
    }

    public byte[] loadDocumentFile(TradeDocument doc) {
        try {
            Path filePath = Paths.get(doc.getFilePath());
            return Files.readAllBytes(filePath);
        } catch (IOException ex) {
            throw new RuntimeException("File not found or not readable: " + doc.getFileName(), ex);
        }
    }
}
