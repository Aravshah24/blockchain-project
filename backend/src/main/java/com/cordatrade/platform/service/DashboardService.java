package com.cordatrade.platform.service;

import com.cordatrade.platform.entity.BlockchainTransaction;
import com.cordatrade.platform.entity.FraudAlert;
import com.cordatrade.platform.entity.LetterOfCredit;
import com.cordatrade.platform.entity.Settlement;
import com.cordatrade.platform.entity.TradeContract;
import com.cordatrade.platform.entity.PlatformUser;
import com.cordatrade.platform.entity.Role;
import com.cordatrade.platform.repository.BlockchainTransactionRepository;
import com.cordatrade.platform.repository.FraudAlertRepository;
import com.cordatrade.platform.repository.LetterOfCreditRepository;
import com.cordatrade.platform.repository.SettlementRepository;
import com.cordatrade.platform.repository.TradeContractRepository;
import com.cordatrade.platform.repository.PlatformUserRepository;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;

/**
 * Aggregates real data from all repositories to power the dashboard.
 * All queries are read-only and derived from actual DB records — no mock data.
 * Results are filtered based on the authenticated user's role and institution.
 */
@Service
public class DashboardService {

    private final TradeContractRepository tradeContractRepository;
    private final LetterOfCreditRepository letterOfCreditRepository;
    private final BlockchainTransactionRepository blockchainTransactionRepository;
    private final FraudAlertRepository fraudAlertRepository;
    private final SettlementRepository settlementRepository;
    private final PlatformUserRepository userRepository;

    public DashboardService(
        TradeContractRepository tradeContractRepository,
        LetterOfCreditRepository letterOfCreditRepository,
        BlockchainTransactionRepository blockchainTransactionRepository,
        FraudAlertRepository fraudAlertRepository,
        SettlementRepository settlementRepository,
        PlatformUserRepository userRepository
    ) {
        this.tradeContractRepository = tradeContractRepository;
        this.letterOfCreditRepository = letterOfCreditRepository;
        this.blockchainTransactionRepository = blockchainTransactionRepository;
        this.fraudAlertRepository = fraudAlertRepository;
        this.settlementRepository = settlementRepository;
        this.userRepository = userRepository;
    }

    private PlatformUser getUserByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new com.cordatrade.platform.exception.ResourceNotFoundException("User not found: " + email));
    }

    private boolean checkAccess(TradeContract trade, PlatformUser user) {
        if (user.getRole() == Role.ADMIN) {
            return true;
        }
        String instName = user.getInstitution() != null ? user.getInstitution().getName() : user.getInstitutionId();
        if (instName == null) {
            return false;
        }
        if (user.getRole() == Role.IMPORTER) {
            return instName.equalsIgnoreCase(trade.getImporterName());
        }
        if (user.getRole() == Role.EXPORTER) {
            return instName.equalsIgnoreCase(trade.getExporterName());
        }
        if (user.getRole() == Role.BANK_OFFICER) {
            return instName.equalsIgnoreCase(trade.getFinancingBank()) || instName.equalsIgnoreCase(trade.getSettlementBank());
        }
        if (user.getRole() == Role.SHIPPING_AGENCY) {
            return true;
        }
        return false;
    }

    private boolean checkAccess(LetterOfCredit loc, PlatformUser actor) {
        if (actor.getRole() == Role.ADMIN) {
            return true;
        }
        String instName = actor.getInstitution() != null ? actor.getInstitution().getName() : actor.getInstitutionId();
        if (instName == null) {
            return false;
        }
        if (actor.getRole() == Role.IMPORTER) {
            return instName.equalsIgnoreCase(loc.getApplicant());
        }
        if (actor.getRole() == Role.EXPORTER) {
            return instName.equalsIgnoreCase(loc.getBeneficiary());
        }
        if (actor.getRole() == Role.BANK_OFFICER) {
            return instName.equalsIgnoreCase(loc.getIssuingBank()) || instName.equalsIgnoreCase(loc.getAdvisingBank());
        }
        return false;
    }

    private boolean checkAccess(Settlement settlement, PlatformUser actor) {
        if (actor.getRole() == Role.ADMIN) {
            return true;
        }
        String instName = actor.getInstitution() != null ? actor.getInstitution().getName() : actor.getInstitutionId();
        if (instName == null) {
            return false;
        }
        if (actor.getRole() == Role.BANK_OFFICER) {
            return instName.equalsIgnoreCase(settlement.getFromBank()) || instName.equalsIgnoreCase(settlement.getToBank());
        }
        if (settlement.getReferenceId() == null) {
            return false;
        }
        return tradeContractRepository.findById(settlement.getReferenceId())
            .map(trade -> {
                if (actor.getRole() == Role.IMPORTER) {
                    return instName.equalsIgnoreCase(trade.getImporterName());
                }
                if (actor.getRole() == Role.EXPORTER) {
                    return instName.equalsIgnoreCase(trade.getExporterName());
                }
                return false;
            })
            .orElse(false);
    }

    private boolean checkAccess(BlockchainTransaction tx, PlatformUser actor) {
        if (actor.getRole() == Role.ADMIN) {
            return true;
        }
        if (actor.getNodeName() != null && actor.getNodeName().equalsIgnoreCase(tx.getNodeName())) {
            return true;
        }
        if ("corda-node-01".equalsIgnoreCase(tx.getNodeName())) {
            return true;
        }
        return false;
    }

    private boolean checkAccess(FraudAlert alert, PlatformUser actor) {
        return actor.getRole() == Role.ADMIN || actor.getRole() == Role.BANK_OFFICER;
    }

    /** Returns key platform metrics for the dashboard stat cards */
    public Map<String, Object> getStats(String actorEmail) {
        PlatformUser actor = getUserByEmail(actorEmail);
        List<TradeContract> visibleTrades = tradeContractRepository.findAll().stream()
            .filter(t -> checkAccess(t, actor))
            .toList();

        long activeTrades = visibleTrades.stream()
            .filter(t -> t.getStatus() == TradeContract.TradeStatus.TRADE_APPROVED
                || t.getStatus() == TradeContract.TradeStatus.LOC_REQUESTED
                || t.getStatus() == TradeContract.TradeStatus.LOC_ISSUED
                || t.getStatus() == TradeContract.TradeStatus.SHIPMENT_STARTED
                || t.getStatus() == TradeContract.TradeStatus.SHIPMENT_DELIVERED
                || t.getStatus() == TradeContract.TradeStatus.SETTLEMENT_RELEASED)
            .count();

        long pendingApprovals = visibleTrades.stream()
            .filter(t -> t.getStatus() == TradeContract.TradeStatus.CREATED
                || t.getStatus() == TradeContract.TradeStatus.LOC_REQUESTED)
            .count();

        long totalTransactions = blockchainTransactionRepository.findAll().stream()
            .filter(tx -> checkAccess(tx, actor))
            .count();

        long activeLocs = letterOfCreditRepository.findAll().stream()
            .filter(l -> checkAccess(l, actor))
            .filter(l -> l.getStatus() == LetterOfCredit.LocStatus.APPROVED
                || l.getStatus() == LetterOfCredit.LocStatus.VERIFIED
                || l.getStatus() == LetterOfCredit.LocStatus.ISSUED)
            .count();

        long fraudAlerts = fraudAlertRepository.findAll().stream()
            .filter(a -> checkAccess(a, actor))
            .count();

        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("activeTradeContracts", metric(activeTrades, 0, "up"));
        stats.put("pendingApprovals", metric(pendingApprovals, 0, "up"));
        stats.put("totalTransactions", metric(totalTransactions, 0, "up"));
        stats.put("fraudAlerts", metric(fraudAlerts, 0, "up"));
        stats.put("activeLettersOfCredit", metric(activeLocs, 0, "up"));
        return stats;
    }

    /** Returns the most recent blockchain transactions for the dashboard table */
    public List<Map<String, Object>> getTransactionHistory(int limit, String actorEmail) {
        PlatformUser actor = getUserByEmail(actorEmail);
        return blockchainTransactionRepository.findAll().stream()
            .filter(tx -> checkAccess(tx, actor))
            .sorted(Comparator.comparing(BlockchainTransaction::getOccurredAt).reversed())
            .limit(limit)
            .map(tx -> {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", tx.getFlowId());
                row.put("type", tx.getFlowType());
                row.put("counterparty", tx.getNodeName());
                row.put("amount", "N/A");
                row.put("currency", "USD");
                row.put("status", tx.getStatus().name());
                row.put("timestamp", tx.getOccurredAt());
                row.put("bank", tx.getNodeName());
                return row;
            }).collect(Collectors.toList());
    }

    /** Returns the most recent fraud alerts as activity feed items */
    public List<Map<String, Object>> getActivities(int limit, String actorEmail) {
        PlatformUser actor = getUserByEmail(actorEmail);
        return fraudAlertRepository.findAll().stream()
            .filter(alert -> checkAccess(alert, actor))
            .sorted(Comparator.comparing(FraudAlert::getDetectedAt,
                Comparator.nullsLast(Comparator.reverseOrder())))
            .limit(limit)
            .map(alert -> {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("id", alert.getAlertCode());
                row.put("action", alert.getType());
                row.put("description", alert.getMessage());
                row.put("timestamp", alert.getDetectedAt());
                row.put("icon", "AlertTriangle");
                row.put("color", alert.getSeverity().name().toLowerCase());
                return row;
            }).collect(Collectors.toList());
    }

    /** Returns real chart data aggregated from DB records. */
    public Map<String, Object> getChartData(String actorEmail) {
        PlatformUser actor = getUserByEmail(actorEmail);
        Map<String, Object> charts = new LinkedHashMap<>();
        charts.put("monthlyTransactions", buildMonthlyTransactions(actor));
        charts.put("settlementTrends", buildSettlementTrends(actor));
        charts.put("fraudDetection", buildFraudDetectionTrends(actor));
        charts.put("tradeCategories", buildTradeCategories(actor));
        return charts;
    }

    // ─────────────────────────────────────────────────────────────────
    // Private aggregation helpers
    // ─────────────────────────────────────────────────────────────────

    /** Groups blockchain transactions by month label (e.g. "Jan", "Feb") */
    private List<Map<String, Object>> buildMonthlyTransactions(PlatformUser actor) {
        DateTimeFormatter monthFmt = DateTimeFormatter.ofPattern("MMM").withZone(ZoneId.systemDefault());
        Map<String, Long> counts = new TreeMap<>();

        blockchainTransactionRepository.findAll().stream()
            .filter(tx -> checkAccess(tx, actor))
            .forEach(tx -> {
                if (tx.getOccurredAt() != null) {
                    String month = monthFmt.format(tx.getOccurredAt());
                    counts.merge(month, 1L, Long::sum);
                }
            });

        List<Map<String, Object>> result = new ArrayList<>();
        counts.forEach((month, count) -> {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("month", month);
            entry.put("volume", count);
            result.add(entry);
        });
        return result;
    }

    /** Groups settlements by month, split by COMPLETED vs PENDING */
    private List<Map<String, Object>> buildSettlementTrends(PlatformUser actor) {
        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("MMM dd").withZone(ZoneId.systemDefault());
        Map<String, long[]> trends = new TreeMap<>(); // [settled, pending]

        settlementRepository.findAll().stream()
            .filter(s -> checkAccess(s, actor))
            .forEach(s -> {
                if (s.getCreatedAt() != null) {
                    String date = dateFmt.format(s.getCreatedAt());
                    trends.computeIfAbsent(date, k -> new long[]{0, 0});
                    if (s.getStatus() == Settlement.SettlementStatus.COMPLETED) {
                        trends.get(date)[0]++;
                    } else {
                        trends.get(date)[1]++;
                    }
                }
            });

        List<Map<String, Object>> result = new ArrayList<>();
        trends.forEach((date, counts) -> {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("date", date);
            entry.put("settled", counts[0]);
            entry.put("pending", counts[1]);
            result.add(entry);
        });
        return result;
    }

    /** Groups fraud alerts by week number for trend chart */
    private List<Map<String, Object>> buildFraudDetectionTrends(PlatformUser actor) {
        DateTimeFormatter weekFmt = DateTimeFormatter.ofPattern("'W'ww yyyy").withZone(ZoneId.systemDefault());
        Map<String, long[]> trends = new TreeMap<>(); // [detected, resolved/prevented]

        fraudAlertRepository.findAll().stream()
            .filter(alert -> checkAccess(alert, actor))
            .forEach(alert -> {
                if (alert.getDetectedAt() != null) {
                    String week = weekFmt.format(alert.getDetectedAt());
                    trends.computeIfAbsent(week, k -> new long[]{0, 0});
                    trends.get(week)[0]++;
                    if (alert.getStatus() == FraudAlert.AlertStatus.RESOLVED) {
                        trends.get(week)[1]++;
                    }
                }
            });

        List<Map<String, Object>> result = new ArrayList<>();
        trends.forEach((week, counts) -> {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("week", week);
            entry.put("detected", counts[0]);
            entry.put("prevented", counts[1]);
            result.add(entry);
        });
        return result;
    }

    /**
     * Derives trade categories from the productDetails field.
     * Groups trade contracts by the first word of productDetails as category label.
     */
    private List<Map<String, Object>> buildTradeCategories(PlatformUser actor) {
        Map<String, Long> categoryCounts = new TreeMap<>();
        tradeContractRepository.findAll().stream()
            .filter(t -> checkAccess(t, actor))
            .forEach(trade -> {
                String details = trade.getProductDetails();
                String category = (details != null && !details.isBlank())
                    ? details.split("[\\s,;]+")[0]
                    : "Other";
                categoryCounts.merge(category, 1L, Long::sum);
            });

        List<Map<String, Object>> result = new ArrayList<>();
        categoryCounts.forEach((category, count) -> {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("category", category);
            entry.put("value", count);
            result.add(entry);
        });
        return result;
    }

    private Map<String, Object> metric(long value, double change, String trend) {
        Map<String, Object> metric = new LinkedHashMap<>();
        metric.put("value", value);
        metric.put("change", change);
        metric.put("trend", trend);
        return metric;
    }
}
