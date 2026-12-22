
package com.chubb.insuretech.claims.service;


import com.chubb.insuretech.claims.dto.StatusChangeRequest;
import com.chubb.insuretech.claims.entity.*;
import com.chubb.insuretech.claims.exception.*;
import com.chubb.insuretech.claims.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import java.util.List;
import org.springframework.transaction.annotation.Transactional;
import java.util.Map;
import java.util.Set;
import com.chubb.insuretech.claims.dto.ClaimHistoryResponse;
import com.chubb.insuretech.claims.entity.ClaimHistory;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;
import com.chubb.insuretech.claims.dto.ClaimHistoryResponse;
import com.chubb.insuretech.claims.repository.ClaimHistoryRepository;
@Service
public class ClaimService {


    private final ClaimRepository claimRepository;
    private final ClaimHistoryRepository historyRepository;
    private final NotificationOutboxRepository outboxRepository;

    public ClaimService(
            ClaimRepository claimRepository,
            ClaimHistoryRepository historyRepository,
            NotificationOutboxRepository outboxRepository) {

        this.claimRepository = claimRepository;
        this.historyRepository = historyRepository;
        this.outboxRepository = outboxRepository;
    }

    private static final Map<ClaimStatus, Set<ClaimStatus>> ALLOWED_TRANSITIONS =
            Map.of(
                    ClaimStatus.LODGED,
                    Set.of(ClaimStatus.UNDER_ASSESSMENT, ClaimStatus.REJECTED),

                    ClaimStatus.UNDER_ASSESSMENT,
                    Set.of(ClaimStatus.AWAITING_DOCUMENTS,
                            ClaimStatus.APPROVED, ClaimStatus.REJECTED),

                    ClaimStatus.AWAITING_DOCUMENTS,
                    Set.of(ClaimStatus.UNDER_ASSESSMENT),

                    ClaimStatus.APPROVED,
                    Set.of(ClaimStatus.REPAIR_IN_PROGRESS,
                            ClaimStatus.SETTLED),

                    ClaimStatus.REPAIR_IN_PROGRESS,
                    Set.of(ClaimStatus.SETTLED),

                    ClaimStatus.SETTLED,
                    Set.of(),

                    ClaimStatus.REJECTED,
                    Set.of()
            );

    @Transactional
    public Claim changeStatus(
            String claimNumber,
            StatusChangeRequest request,
            String adjusterName) {

        Claim claim = claimRepository.findByClaimNumber(claimNumber)
                .orElseThrow(() ->
                        new ClaimNotFoundException(
                                "Claim not found: " + claimNumber));

        if (!claim.getVersion().equals(request.getVersion())) {
            throw new ClaimConflictException(
                    "Claim was updated by another adjuster. Refresh and try again.");
        }

        ClaimStatus oldStatus = claim.getStatus();
        ClaimStatus newStatus = request.getStatus();

        if (!ALLOWED_TRANSITIONS.get(oldStatus).contains(newStatus)) {
            throw new InvalidStatusTransitionException(
                    "Invalid transition from " + oldStatus + " to " + newStatus);
        }

        if (newStatus == ClaimStatus.REJECTED &&
                (request.getReason() == null ||
                        request.getReason().isBlank())) {

            throw new InvalidStatusTransitionException(
                    "Rejection reason is mandatory.");
        }

        claim.setStatus(newStatus);

        if (newStatus == ClaimStatus.REJECTED) {
            claim.setRejectionReason(request.getReason());
        }

        claimRepository.saveAndFlush(claim);

        ClaimHistory history = new ClaimHistory();
        history.setClaim(claim);
        history.setChangedBy(adjusterName);
        history.setFromStatus(oldStatus);
        history.setToStatus(newStatus);
        history.setReason(request.getReason());

        historyRepository.save(history);

        return claim;
    }
    @Transactional(readOnly = true)
    public Claim getClaimByNumber(String claimNumber) {

        return claimRepository.findByClaimNumber(claimNumber)
                .orElseThrow(() ->
                        new ClaimNotFoundException(
                                "Claim not found: " + claimNumber
                        )
                );
    }

    @Transactional(readOnly = true)
    public List<Claim> getAllClaims() {
        return claimRepository.findAll();
    }
    @Transactional(readOnly = true)
    public List<ClaimHistoryResponse> getClaimHistory(String claimNumber) {

        Claim claim = claimRepository.findByClaimNumber(claimNumber)
                .orElseThrow(() ->
                        new ClaimNotFoundException(
                                "Claim not found: " + claimNumber
                        )
                );

        List<ClaimHistory> histories =
                historyRepository.findByClaimIdOrderByChangedAtDesc(
                        claim.getId()
                );

        return histories.stream()
                .map(history -> {
                    ClaimHistoryResponse response = new ClaimHistoryResponse();

                    response.setId(history.getId());
                    response.setChangedBy(history.getChangedBy());
                    response.setFromStatus(history.getFromStatus());
                    response.setToStatus(history.getToStatus());
                    response.setReason(history.getReason());
                    response.setChangedAt(history.getChangedAt());

                    return response;
                })
                .toList();
    }
}
