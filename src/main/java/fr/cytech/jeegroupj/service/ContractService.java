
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

        return getContractsByClientId(userId, parseStatut(statut));
    }

    public List<ContractSummary> getContractsByClientId(Long userId, ContractStatus status) {
        Objects.requireNonNull(userId, "Identifiant requis");

        return contractDAO.findByUserId(userId)
            .stream()
            .filter(c -> status == null
                || c.getStatus() == status)
            .map(ContractSummary::fromContract)
            .toList();
    }

    public List<ContractSummary> getNActiveContractsByClientId(Long userId, int limit) {
        Objects.requireNonNull(userId, "Identifiant requis");

        return contractDAO.findActiveByUserId(userId, limit)
            .stream()
            .map(ContractSummary::fromContract)
            .toList();
    }

    public List<Contract> getContractsByClientIdWithCoverages(
        Long userId, ContractStatus status) {

        return contractDAO.findByUserIdWithCoverages(userId)
            .stream()
            .filter(c -> status == null
                || c.getStatus() == status)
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
     * Returns the details of a contract owned by a user.
     */
    public Contract getContractDetail(Long contractId, Long userId) {

        return contractDAO.findByIdWithDetails(
            contractId, userId);
    }

    public long countContractsFromClient(Long userId) {
        return contractDAO.countByUserId(userId);
    }

    public long countActiveContractsFromClient(Long userId) {
        return contractDAO.countByUserIdAndStatus(userId, ContractStatus.ACTIVE);
    }
}
