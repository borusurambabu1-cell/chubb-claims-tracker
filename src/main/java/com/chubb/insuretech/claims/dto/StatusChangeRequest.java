package com.chubb.insuretech.claims.dto;

import com.chubb.insuretech.claims.entity.ClaimStatus;
import jakarta.validation.constraints.NotNull;

public class StatusChangeRequest {

    @NotNull
    private ClaimStatus status;

    private String reason;

    @NotNull
    private Long version;

    public ClaimStatus getStatus() {
        return status;
    }

    public void setStatus(ClaimStatus status) {
        this.status = status;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Long getVersion() {
        return version;
    }

    public void setVersion(Long version) {
        this.version = version;
    }
}