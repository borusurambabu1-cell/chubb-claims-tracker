package com.chubb.insuretech.claims.config;

import com.chubb.insuretech.claims.entity.Claim;
import com.chubb.insuretech.claims.entity.ClaimStatus;
import com.chubb.insuretech.claims.repository.ClaimRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final ClaimRepository claimRepository;

    public DataInitializer(ClaimRepository claimRepository) {
        this.claimRepository = claimRepository;
    }

    @Override
    public void run(String... args) {

        if (claimRepository.findByClaimNumber("CLM-1001").isEmpty()) {
            Claim claim = new Claim();
            claim.setClaimNumber("CLM-1001");
            claim.setCustomerName("Priya N.");
            claim.setEmail("priya@example.test");
            claim.setPhone("+10000000001");
            claim.setEmailOptIn(true);
            claim.setSmsOptIn(true);
            claim.setStatus(ClaimStatus.LODGED);

            claimRepository.save(claim);
        }

        if (claimRepository.findByClaimNumber("CLM-1002").isEmpty()) {
            Claim claim = new Claim();
            claim.setClaimNumber("CLM-1002");
            claim.setCustomerName("Marcus T.");
            claim.setEmail("marcus@example.test");
            claim.setPhone(null);
            claim.setEmailOptIn(true);
            claim.setSmsOptIn(false);
            claim.setStatus(ClaimStatus.UNDER_ASSESSMENT);

            claimRepository.save(claim);
        }

        if (claimRepository.findByClaimNumber("CLM-1003").isEmpty()) {
            Claim claim = new Claim();
            claim.setClaimNumber("CLM-1003");
            claim.setCustomerName("Elena R.");
            claim.setEmail(null);
            claim.setPhone(null);
            claim.setEmailOptIn(false);
            claim.setSmsOptIn(false);
            claim.setStatus(ClaimStatus.AWAITING_DOCUMENTS);

            claimRepository.save(claim);
        }

        System.out.println("Sample claims initialized successfully!");
    }
}