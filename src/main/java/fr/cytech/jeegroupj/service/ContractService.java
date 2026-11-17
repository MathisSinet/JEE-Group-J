
package fr.cytech.jeegroupj.service;

import fr.cytech.jeegroupj.dao.ContractDAO;
import fr.cytech.jeegroupj.dto.ContractSummary;
import fr.cytech.jeegroupj.model.enums.ContractStatus;
import fr.cytech.jeegroupj.model.Contract;

import java.util.List;
import java.util.Objects;

public class ContractService {

    private final ContractDAO contractDAO = new ContractDAO();

    public List<ContractSummary> getContractsByClientId(
        Long userId, String statut) {

        Objects.requireNonNull(userId, "Identifiant requis");

        ContractStatus filtre = parseStatut(statut);

        return contractDAO.findByUserId(userId)
            .stream()
            .filter(c -> filtre == null
                || c.getStatus() == filtre)
            .map(ContractSummary::fromContract)
            .toList();
    }

    private ContractStatus parseStatut(String statut) {
        if (statut == null || statut.isBlank()) {
            return null;
        }

        return switch (statut) {
            case "EN_ATTENTE" -> ContractStatus.PENDING;
            case "ACTIF" -> ContractStatus.ACTIVE;
            case "SUSPENDU" -> ContractStatus.SUSPENDED;
            case "EXPIRE" -> ContractStatus.EXPIRED;
            case "RESILIE" -> ContractStatus.TERMINATED;
            default -> throw new IllegalArgumentException(
                "Statut invalide");
        };
    }

    /**
     * Returns a contract owned by the specified user.
     */
    public ContractSummary getContractDetail(
        Long contractId, Long userId) {
        Contract contract = contractDAO.findByIdWithDetails(contractId);

        if (contract == null) {
            return null;
        }

        if (!contract.getUser().getId().equals(userId)) {
            return null;
        }

        return ContractSummary.fromContract(contract);
    }

}
