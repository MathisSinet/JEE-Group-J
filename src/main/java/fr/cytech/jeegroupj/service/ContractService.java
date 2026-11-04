package fr.cytech.jeegroupj.service;

import fr.cytech.jeegroupj.dto.ContractSummary;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class ContractService {

    public List<ContractSummary> getContractsByClientId(Long clientId) {

        // Données temporaires pour tester la fonctionnalité
        if (!Long.valueOf(1L).equals(clientId)) {
            return List.of();
        }

        return List.of(
            new ContractSummary(
                "CT-2026-0142",
                "Automobile",
                LocalDate.of(2026, 3, 1),
                LocalDate.of(2027, 2, 28),
                new BigDecimal("84.50"),
                "ACTIF"
            ),
            new ContractSummary(
                "CT-2026-0143",
                "Habitation",
                LocalDate.of(2026, 1, 15),
                LocalDate.of(2027, 1, 14),
                new BigDecimal("32.10"),
                "ACTIF"
            )
        );
    }
}
