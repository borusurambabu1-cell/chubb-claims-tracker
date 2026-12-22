package com.chubb.insuretech.claims.controller;

import com.chubb.insuretech.claims.dto.StatusChangeRequest;
import com.chubb.insuretech.claims.entity.Claim;
import com.chubb.insuretech.claims.service.ClaimService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import com.chubb.insuretech.claims.dto.ClaimHistoryResponse;
@RestController
@RequestMapping("/api/claims")
public class ClaimController {

    private final ClaimService claimService;

    public ClaimController(ClaimService claimService) {
        this.claimService = claimService;
    }
    @GetMapping("/{claimNumber}/history")
    public List<ClaimHistoryResponse> getClaimHistory(
            @PathVariable String claimNumber) {

        return claimService.getClaimHistory(claimNumber);
    }
    @PutMapping("/{claimNumber}/status")
    public Claim changeStatus(
            @PathVariable String claimNumber,
            @Valid @RequestBody StatusChangeRequest request) {

        return claimService.changeStatus(
                claimNumber,
                request,
                "ADJUSTER"
        );
    }
    @GetMapping
    public List<Claim> getAllClaims() {
        return claimService.getAllClaims();
    }

    @GetMapping("/{claimNumber}")
    public Claim getClaimByNumber(
            @PathVariable String claimNumber) {

        return claimService.getClaimByNumber(claimNumber);
    }
}