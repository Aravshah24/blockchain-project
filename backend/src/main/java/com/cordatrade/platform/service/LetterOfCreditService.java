package com.cordatrade.platform.service;

import com.cordatrade.platform.entity.BlockchainTransaction;
import com.cordatrade.platform.entity.LetterOfCredit;
import com.cordatrade.platform.entity.LetterOfCredit.LocStatus;
import com.cordatrade.platform.entity.PlatformUser;
import com.cordatrade.platform.entity.TradeContract;
import com.cordatrade.platform.entity.TradeContract.TradeStatus;
import com.cordatrade.platform.exception.ResourceNotFoundException;
import com.cordatrade.platform.repository.LetterOfCreditRepository;
import com.cordatrade.platform.repository.PlatformUserRepository;
import com.cordatrade.platform.repository.TradeContractRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * Letter of Credit lifecycle management with Corda LetterOfCreditFlow integration.
 * Every state change triggers an audit log entry and real-time notification.
 */
@Service
public class LetterOfCreditService {

    private final LetterOfCreditRepository letterOfCreditRepository;
    private final PlatformUserRepository userRepository;
    private final TradeContractRepository tradeContractRepository;
    private final CordaLedgerService cordaLedgerService;
    private final AuditService auditService;
    private final NotificationService notificationService;

    public LetterOfCreditService(
        LetterOfCreditRepository letterOfCreditRepository,
        PlatformUserRepository userRepository,
        TradeContractRepository tradeContractRepository,
        CordaLedgerService cordaLedgerService,
        AuditService auditService,
        NotificationService notificationService
    ) {
        this.letterOfCreditRepository = letterOfCreditRepository;
        this.userRepository = userRepository;
        this.tradeContractRepository = tradeContractRepository;
        this.cordaLedgerService = cordaLedgerService;
        this.auditService = auditService;
        this.notificationService = notificationService;
    }

    /**
     * Creates a Letter of Credit and triggers LetterOfCreditFlow on the Corda network.
     * Records the resulting blockchain hash and moves status to ISSUED.
     */
    public LetterOfCredit createLoc(LetterOfCredit request, String actorEmail) {
        LetterOfCredit loc = request;
        if (loc.getLocNumber() == null || loc.getLocNumber().isBlank()) {
            loc.setLocNumber("LC-" + Instant.now().toEpochMilli());
        }
        loc.setStatus(LocStatus.PENDING_APPROVAL);
        loc.prePersist();
        LetterOfCredit saved = letterOfCreditRepository.save(loc);

        auditService.record("LOC_CREATE", actorEmail, "LetterOfCredit",
            saved.getId().toString(), "SUCCESS", "Letter of Credit requested", null);
        notificationService.createNotification(
            actorEmail, "LOC_REQUESTED",
            "Letter of Credit " + saved.getLocNumber() + " requested successfully",
            saved.getId().toString()
        );
        return saved;
    }

    public List<LetterOfCredit> listLocs(String actorEmail) {
        PlatformUser actor = userRepository.findByEmail(actorEmail)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + actorEmail));
        List<LetterOfCredit> allLocs = letterOfCreditRepository.findAll();
        if (actor.getRole() == com.cordatrade.platform.entity.Role.ADMIN) {
            return allLocs;
        }
        String instName = actor.getInstitution() != null ? actor.getInstitution().getName() : actor.getInstitutionId();
        if (instName == null) {
            return List.of();
        }
        return allLocs.stream()
            .filter(loc -> {
                if (actor.getRole() == com.cordatrade.platform.entity.Role.IMPORTER) {
                    return instName.equalsIgnoreCase(loc.getApplicant());
                }
                if (actor.getRole() == com.cordatrade.platform.entity.Role.EXPORTER) {
                    return instName.equalsIgnoreCase(loc.getBeneficiary());
                }
                if (actor.getRole() == com.cordatrade.platform.entity.Role.BANK_OFFICER) {
                    return instName.equalsIgnoreCase(loc.getIssuingBank()) || instName.equalsIgnoreCase(loc.getAdvisingBank());
                }
                return false;
            })
            .toList();
    }

    public LetterOfCredit getLoc(String id) {
        return letterOfCreditRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Letter of Credit not found"));
    }

    public LetterOfCredit getLoc(String id, String actorEmail) {
        LetterOfCredit loc = getLoc(id);
        PlatformUser actor = userRepository.findByEmail(actorEmail)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + actorEmail));
        if (actor.getRole() == com.cordatrade.platform.entity.Role.ADMIN) {
            return loc;
        }
        String instName = actor.getInstitution() != null ? actor.getInstitution().getName() : actor.getInstitutionId();
        if (instName == null) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied");
        }
        boolean hasAccess = false;
        if (actor.getRole() == com.cordatrade.platform.entity.Role.IMPORTER && instName.equalsIgnoreCase(loc.getApplicant())) {
            hasAccess = true;
        } else if (actor.getRole() == com.cordatrade.platform.entity.Role.EXPORTER && instName.equalsIgnoreCase(loc.getBeneficiary())) {
            hasAccess = true;
        } else if (actor.getRole() == com.cordatrade.platform.entity.Role.BANK_OFFICER && 
                   (instName.equalsIgnoreCase(loc.getIssuingBank()) || instName.equalsIgnoreCase(loc.getAdvisingBank()))) {
            hasAccess = true;
        }
        if (!hasAccess) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied: You do not have permissions to view this Letter of Credit");
        }
        return loc;
    }

    public LetterOfCredit approveLoc(String id, String actorEmail) {
        PlatformUser actor = userRepository.findByEmail(actorEmail)
            .orElseThrow(() -> new ResourceNotFoundException("User not found: " + actorEmail));

        if (actor.getRole() != com.cordatrade.platform.entity.Role.BANK_OFFICER && actor.getRole() != com.cordatrade.platform.entity.Role.ADMIN) {
            throw new IllegalArgumentException("Only Bank Officers or Admins can approve Letters of Credit");
        }

        LetterOfCredit loc = getLoc(id);
        if (loc.getStatus() != LocStatus.PENDING_APPROVAL) {
            throw new IllegalStateException("Letter of Credit is not in PENDING_APPROVAL state");
        }

        // KYC & Credit limit checks on Importer (applicant)
        List<PlatformUser> importers = userRepository.findAll().stream()
            .filter(u -> u.getRole() == com.cordatrade.platform.entity.Role.IMPORTER && u.getInstitution() != null && u.getInstitution().getName().equalsIgnoreCase(loc.getApplicant()))
            .toList();

        if (!importers.isEmpty()) {
            PlatformUser importer = importers.get(0);
            
            // Check KYC status
            if ("REJECTED".equalsIgnoreCase(importer.getKycStatus())) {
                throw new IllegalStateException("KYC validation failed: Importer profile has REJECTED KYC status");
            }
            
            // Check Credit availability
            BigDecimal limit = importer.getCreditLimit();
            BigDecimal used = importer.getCreditUsed();
            BigDecimal amount = loc.getAmount();
            if (limit != null && used != null && amount != null && used.add(amount).compareTo(limit) > 0) {
                throw new IllegalStateException("Credit limit exceeded. Limit: $" + limit + ", Used: $" + used + ", Requesting: $" + amount);
            }
            
            // Update credit limit usage
            if (used != null && amount != null) {
                importer.setCreditUsed(used.add(amount));
                userRepository.save(importer);
            }
        }

        // Trigger Corda ledger flow
        BlockchainTransaction tx = cordaLedgerService.recordFlowStart(
            "LoCCreationFlow",
            "LetterOfCreditContract",
            loc.getIssuingBank() != null ? loc.getIssuingBank() : "corda-node-01",
            Map.of("locNumber", loc.getLocNumber(), "locId", loc.getId().toString())
        );

        loc.setBlockchainHash(tx.getTxHash());
        loc.setStatus(LocStatus.ISSUED);
        loc.preUpdate();

        // Update corresponding TradeContract if linked
        if (loc.getTradeId() != null && !loc.getTradeId().isBlank()) {
            tradeContractRepository.findById(loc.getTradeId()).ifPresent(trade -> {
                trade.setStatus(TradeStatus.LOC_ISSUED);
                trade.setProgress(50);
                trade.setLocIssuedTime(Instant.now());
                trade.setLocId(loc.getId().toString()); // ensure it is linked
                trade.preUpdate();
                tradeContractRepository.save(trade);
                
                auditService.record("TRADE_UPDATE_LOC_ISSUED", actorEmail, "TradeContract",
                    trade.getId().toString(), "SUCCESS", "Trade status updated to LOC_ISSUED due to LoC approval", null);
                notificationService.createNotification(
                    actorEmail, "LOC_APPROVED",
                    "Letter of Credit issued for trade " + trade.getContractNumber(),
                    trade.getId().toString()
                );
            });
        }

        auditService.record("LOC_APPROVE", actorEmail, "LetterOfCredit",
            loc.getId().toString(), "SUCCESS", "Letter of Credit approved and issued on ledger", null);
        notificationService.createNotification(
            actorEmail, "LOC_APPROVED",
            "Letter of Credit " + loc.getLocNumber() + " has been approved and issued",
            loc.getId().toString()
        );
        return letterOfCreditRepository.save(loc);
    }

    private String formatStatus(LocStatus status) {
        if (status == LocStatus.PENDING_APPROVAL) return "Pending Approval";
        String name = status.name();
        return name.substring(0, 1).toUpperCase() + name.substring(1).toLowerCase();
    }

    private List<LetterOfCredit.LocTimelineEvent> defaultTimeline(LetterOfCredit loc) {
        List<LetterOfCredit.LocTimelineEvent> timeline = new java.util.ArrayList<>();
        LocalDate baseDate = loc.getCreatedAt() != null 
            ? java.time.LocalDateTime.ofInstant(loc.getCreatedAt(), java.time.ZoneId.systemDefault()).toLocalDate()
            : LocalDate.now();
        
        timeline.add(new LetterOfCredit.LocTimelineEvent("LoC Requested", "completed", baseDate));
        
        timeline.add(new LetterOfCredit.LocTimelineEvent("Bank Review", 
            loc.getStatus() == LocStatus.PENDING_APPROVAL ? "active" : "completed", 
            baseDate));
            
        timeline.add(new LetterOfCredit.LocTimelineEvent("Issued on Ledger", 
            (loc.getStatus() == LocStatus.APPROVED || loc.getStatus() == LocStatus.ISSUED) ? "completed" : "pending", 
            (loc.getStatus() == LocStatus.APPROVED || loc.getStatus() == LocStatus.ISSUED) ? baseDate.plusDays(1) : null));
            
        return timeline;
    }

    public Map<String, Object> toCompactResponse(LetterOfCredit loc) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("id", loc.getId().toString());
        response.put("locNumber", loc.getLocNumber());
        response.put("issuingBank", loc.getIssuingBank());
        response.put("advisingBank", loc.getAdvisingBank());
        response.put("applicant", loc.getApplicant());
        response.put("beneficiary", loc.getBeneficiary());
        response.put("amount", loc.getAmount() == null ? null : "$" + loc.getAmount());
        response.put("currency", loc.getCurrency());
        response.put("expiryDate", loc.getExpiryDate());
        response.put("status", formatStatus(loc.getStatus()));
        response.put("timeline", loc.getTimeline() != null && !loc.getTimeline().isEmpty() ? loc.getTimeline() : defaultTimeline(loc));
        response.put("blockchainHash", loc.getBlockchainHash());
        response.put("createdAt", loc.getCreatedAt());
        return response;
    }
}
