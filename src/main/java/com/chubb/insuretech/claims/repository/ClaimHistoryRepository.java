
package com.chubb.insuretech.claims.repository;

import com.chubb.insuretech.claims.entity.ClaimHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClaimHistoryRepository extends JpaRepository<ClaimHistory, Long> {

    List<ClaimHistory> findByClaimIdOrderByChangedAtDesc(Long claimId);

}