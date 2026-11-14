
package fr.cytech.jeegroupj.dto;

import fr.cytech.jeegroupj.model.Contract;
import java.math.BigDecimal;
import java.util.Date;

public record ContractSummary(
    Long id,
    String numero,
    String typeAssurance,
    Date dateDebut,
    Date dateFin,
    BigDecimal prime,
    String statut
) {
    public static ContractSummary fromContract(Contract c) {
        String statutFr = switch (c.getStatus()) {
            case PENDING -> "EN_ATTENTE";
            case ACTIVE -> "ACTIF";
            case SUSPENDED -> "SUSPENDU";
            case EXPIRED -> "EXPIRE";
            case TERMINATED -> "RESILIE";
        };

        return new ContractSummary(
            c.getId(),
            String.valueOf(c.getContractNumber()),
            c.getInsuranceType().getName(),
            java.sql.Date.valueOf(c.getStartDate()),
            java.sql.Date.valueOf(c.getEndDate()),
            c.getPremium(),
            statutFr
        );
    }

    // Accesseurs JavaBean utilisés par les JSP
    public Long getId() { return id; }
    public String getNumero() { return numero; }
    public String getTypeAssurance() { return typeAssurance; }
    public Date getDateDebut() { return dateDebut; }
    public Date getDateFin() { return dateFin; }
    public BigDecimal getPrime() { return prime; }
    public String getStatut() { return statut; }
}
