
package fr.cytech.jeegroupj.dto;

import fr.cytech.jeegroupj.model.Claim;
import fr.cytech.jeegroupj.model.Contract;
import fr.cytech.jeegroupj.model.Payment;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;

public record ContractSummary(
    Long id,
    String contractNumber,
    String insuranceType,
    Date startDate,
    Date endDate,
    BigDecimal premium,
    String status,
    List<Payment> payments,
    List<Claim> claims
) {

    public static ContractSummary fromContract(Contract contract) {

        // Convert the status for display in the French UI.
        String displayStatus = switch (contract.getStatus()) {
            case PENDING -> "EN_ATTENTE";
            case ACTIVE -> "ACTIF";
            case SUSPENDED -> "SUSPENDU";
            case EXPIRED -> "EXPIRE";
            case TERMINATED -> "RESILIE";
        };

        return new ContractSummary(
            contract.getId(),
            String.valueOf(contract.getContractNumber()),
            contract.getInsuranceType().getName(),
            java.sql.Date.valueOf(contract.getStartDate()),
            java.sql.Date.valueOf(contract.getEndDate()),
            contract.getPremium(),
            displayStatus,
            contract.getPayments(),
            contract.getClaims()

        );
    }

    // JavaBean getters for JSP Expression Language.

    public Long getId() {
        return id;
    }

    public String getContractNumber() {
        return contractNumber;
    }

    public String getInsuranceType() {
        return insuranceType;
    }

    public Date getStartDate() {
        return startDate;
    }

    public Date getEndDate() {
        return endDate;
    }

    public BigDecimal getPremium() {
        return premium;
    }

    public String getStatus() {
        return status;
    }

    public List<Claim> getClaims() {
        return claims;
    }

    public List<Payment> getPayment() {
        return payments;
    }
}
