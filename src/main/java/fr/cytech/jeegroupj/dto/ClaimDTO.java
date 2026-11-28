package fr.cytech.jeegroupj.dto;

import fr.cytech.jeegroupj.model.Claim;
import fr.cytech.jeegroupj.model.Contract;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ClaimDTO(
    Long id,
    LocalDate date,
    String description,
    BigDecimal estimatedDeductible,
    String status,
    ContractSummary contract,
    String claimType
) {
    public static ClaimDTO fromClaim(Claim claim, ContractSummary contract) {
        // Convert the status for display in the French UI.
        String displayStatus = switch (claim.getStatus()) {
            case DECLARED -> "DECLARE";
            case ANALYZED -> "EN_ANALYSE";
            case ACCEPTED -> "ACCEPTE";
            case REFUSED -> "REFUSE";
            case COMPENSATED -> "INDEMNISE";
        };

        return new ClaimDTO(
            claim.getId(),
            claim.getDate(),
            claim.getDescription(),
            claim.getEstimatedDeductible(),
            displayStatus,
            contract,
            claim.getClaimType().getName()
        );
    }

    public static ClaimDTO fromClaim(Claim claim, Contract contract) {
        return fromClaim(claim, ContractSummary.fromContract(contract));
    }

    public static ClaimDTO fromClaim(Claim claim) {
        return fromClaim(claim, (ContractSummary) null);
    }

    public Long getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getEstimatedDeductible() {
        return estimatedDeductible;
    }

    public String getStatus() {
        return status;
    }

    public ContractSummary getContract() {
        return contract;
    }

    public String getClaimType() {
        return claimType;
    }
}
