
package fr.cytech.jeegroupj.service;

import fr.cytech.jeegroupj.dao.ContractDAO;
import fr.cytech.jeegroupj.dto.ContractSummary;
import fr.cytech.jeegroupj.model.enums.ContractStatus;
import fr.cytech.jeegroupj.model.Contract;

import java.util.List;
import java.util.Objects;

import java.util.ArrayList;
import fr.cytech.jeegroupj.dao.UserDAO;
import fr.cytech.jeegroupj.dao.InsuranceTypeDAO;
import fr.cytech.jeegroupj.dao.CoverageDAO;
import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.model.InsuranceType;
import fr.cytech.jeegroupj.model.Coverage;
import fr.cytech.jeegroupj.model.enums.UserType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.time.ZoneId;

public class ContractService {

    private final ContractDAO contractDAO = new ContractDAO();

    public Contract getByIdWithCoverages(Long id) {
        return contractDAO.findByIdWithAvailableCoverages(id);
    }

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


    /**
     * Searches contracts using optional filters.
     */
    public List<Contract> searchContracts(
        String query,
        String status,
        String insuranceType) {

        List<Contract> results = new ArrayList<>();

        // Prepare the search text.
        String search = "";

        if (query != null) {
            search = query.trim().toLowerCase();
        }

        // Convert the selected status.
        ContractStatus selectedStatus = null;

        if (status != null && !status.isBlank()) {
            selectedStatus = ContractStatus.valueOf(status);
        }

        // Retrieve all contracts from the database.
        List<Contract> contracts = contractDAO.findAll();

        for (Contract contract : contracts) {

            // Search by contract number or client name.
            String contractNumber =
                String.valueOf(contract.getContractNumber());

            String clientName =
                (contract.getUser().getFirstname() + " "
                    + contract.getUser().getLastname()).toLowerCase();

            if (!search.isEmpty()
                && !contractNumber.contains(search)
                && !clientName.contains(search)) {
                continue;
            }

            // Filter by status.
            if (selectedStatus != null
                && contract.getStatus() != selectedStatus) {
                continue;
            }

            // Filter by insurance type.
            if (insuranceType != null
                && !insuranceType.isBlank()
                && !contract.getInsuranceType().getName()
                .equalsIgnoreCase(insuranceType)) {
                continue;
            }

            results.add(contract);
        }

        return results;
    }

    /**
     * Creates a contract for a client.
     */
    public void createContract(
        Long contractNumber,
        Long clientId,
        Long typeId,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal premium,
        String[] coverageIds) {

        // Validate contract information.
        if (contractNumber == null || contractNumber <= 0) {
            throw new IllegalArgumentException(
                "Invalid contract number");
        }
        if (startDate == null || endDate == null
            || !endDate.isAfter(startDate)) {
            throw new IllegalArgumentException(
                "End date must be after start date");
        }
        if (premium == null
            || premium.signum() <= 0
            || premium.scale() > 2
            || premium.precision() > 12) {
            throw new IllegalArgumentException(
                "Invalid premium");
        }
        if (contractDAO.contractNumberExists(contractNumber)) {
            throw new IllegalArgumentException(
                "Contract number already exists");
        }
        // Retrieve the client and insurance type.
        User client = new UserDAO().findById(clientId);
        InsuranceType type =
            new InsuranceTypeDAO().findByIdWithCoverages(typeId);
        if (client == null
            || client.getUserType() != UserType.CLIENT
            || type == null) {
            throw new IllegalArgumentException(
                "Invalid client or insurance type");
        }
        // Create the contract.
        Contract contract = new Contract(
            contractNumber,
            startDate,
            endDate,
            premium,
            ContractStatus.PENDING,
            client,
            type
        );

        // At least one coverage must be selected.
        if (coverageIds == null || coverageIds.length == 0) {
            throw new IllegalArgumentException(
                "At least one coverage is required");
        }

        CoverageDAO coverageDAO = new CoverageDAO();

        for (String id : coverageIds) {
            Coverage coverage =
                coverageDAO.findById(Long.parseLong(id));

            if (coverage == null) {
                throw new IllegalArgumentException(
                    "Invalid coverage");
            }
            boolean allowed = type.getAvailableCoverages()
                .stream()
                .anyMatch(available ->
                    available.getId().equals(coverage.getId()));

            if (!allowed) {
                throw new IllegalArgumentException(
                    "Coverage is not available for this insurance type");
            }
            contract.getCoverages().add(coverage);
        }

        // Save the contract to MySQL.
        contractDAO.save(contract);
    }

    /**
     * Returns a contract for the agent edit form.
     */
    public Contract getContractForEdit(Long contractId) {
        return contractDAO.findByIdForEdit(contractId);
    }


    /**
     * Validates and updates an existing contract.
     */
    public boolean updateContract(
        Long contractId,
        Long clientId,
        Long typeId,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal premium,
        String[] coverageIds) {

        // Validate identifiers.
        if (contractId == null || contractId <= 0
            || clientId == null || clientId <= 0
            || typeId == null || typeId <= 0) {
            throw new IllegalArgumentException(
                "Invalid identifiers");
        }

        // Validate dates.
        if (startDate == null || endDate == null
            || !endDate.isAfter(startDate)) {
            throw new IllegalArgumentException(
                "End date must be after start date");
        }

        // Validate the premium.
        if (premium == null
            || premium.signum() <= 0
            || premium.scale() > 2
            || premium.precision() > 12) {
            throw new IllegalArgumentException(
                "Invalid premium");
        }

        // Convert coverage IDs.
        Set<Long> selectedCoverageIds = new HashSet<>();

        if (coverageIds != null) {
            for (String id : coverageIds) {

                Long coverageId = Long.parseLong(id);

                if (coverageId <= 0) {
                    throw new IllegalArgumentException(
                        "Invalid coverage identifier");
                }

                selectedCoverageIds.add(coverageId);
            }
        }

        // Update the contract.
        return contractDAO.updateDetails(
            contractId,
            clientId,
            typeId,
            startDate,
            endDate,
            premium,
            selectedCoverageIds
        );
    }


    /**
     * Suspends an existing contract.
     */
    public boolean suspendContract(Long contractId) {

        if (contractId == null || contractId <= 0) {
            throw new IllegalArgumentException(
                "Invalid contract identifier");
        }

        return contractDAO.suspendContract(contractId);
    }

    /**
     * Terminates an existing contract.
     */
    public boolean terminateContract(Long contractId) {

        if (contractId == null || contractId <= 0) {
            throw new IllegalArgumentException(
                "Invalid contract identifier");
        }
        return contractDAO.terminateContract(contractId);
    }


    /**
     * Validates and renews a contract.
     */
    public boolean renewContract(Long contractId, LocalDate newEndDate) {
        if (contractId == null || contractId <= 0) {
            throw new IllegalArgumentException(
                "Invalid contract identifier");
        }
        if (newEndDate == null) {
            throw new IllegalArgumentException(
                "A new end date is required");
        }
        return contractDAO.renewContract(contractId, newEndDate);
    }


    /**
     * Updates the status of outdated contracts.
     */
    public int expireOutdatedContracts() {

        LocalDate today =
            LocalDate.now(ZoneId.of("Europe/Paris"));

        return contractDAO.expireOutdatedContracts(today);
    }

    /**
     * Activates or reactivates a contract.
     */
    public boolean activateContract(Long contractId) {

        if (contractId == null || contractId <= 0) {
            throw new IllegalArgumentException(
                "Invalid contract identifier");
        }

        LocalDate today =
            LocalDate.now(ZoneId.of("Europe/Paris"));

        return contractDAO.activateContract(contractId, today);
    }

    public long countContractsFromClient(Long userId) {
        return contractDAO.countByUserId(userId);
    }

    public long countActiveContractsFromClient(Long userId) {
        return contractDAO.countByUserIdAndStatus(userId, ContractStatus.ACTIVE);
    }

    public List<Contract> allContracts() {
        return new ContractDAO().findAll();
    }

    public List<Contract> allContractsWithCoverages() {
        return new ContractDAO().findAllWithCoverages();
    }

    public List<Contract> allWithRelations() { return contractDAO.findAllWithRelations(); }

    public long countByInsuranceType(Long insuranceTypeId) {
        return contractDAO.findByInsuranceType(insuranceTypeId).size();
    }

    public long countByCoverage(Long coverageId) {
        return contractDAO.countByCoverage(coverageId);
    }
}