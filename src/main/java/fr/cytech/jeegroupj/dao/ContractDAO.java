package fr.cytech.jeegroupj.dao;

import fr.cytech.jeegroupj.config.JpaUtil;
import fr.cytech.jeegroupj.model.Contract;
import fr.cytech.jeegroupj.model.Coverage;
import fr.cytech.jeegroupj.model.enums.ContractStatus;
import jakarta.persistence.EntityManager;
import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.model.InsuranceType;
import fr.cytech.jeegroupj.model.Coverage;
import fr.cytech.jeegroupj.model.enums.UserType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import java.util.HashSet;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ContractDAO extends GenericDAO<Contract> {
    public ContractDAO() {
        super(Contract.class);
    }

    public List<Contract> findAllWithRelations() {
        EntityManager em = JpaUtil.getEntityManager();
        try (em) {
            return em.createQuery("SELECT c FROM Contract c JOIN FETCH c.user JOIN FETCH c.insuranceType ORDER BY c.id DESC", Contract.class)
                .getResultList();
        }
    }

    public Long nextContractNumber() {
        EntityManager em = JpaUtil.getEntityManager();
        try (em) {
            Long max = em.createQuery("SELECT MAX(c.contractNumber) FROM Contract c", Long.class).getSingleResult();
            return max == null ? 1L : max + 1L;
        }
    }

    public Contract findByIdWithCoverages(Long contractId) {
        return findByIdForEdit(contractId);
    }

    public void associateCoverage(Long contractId, Long coverageId) {
        executeInTransaction(em -> {
            Contract contract = em.find(Contract.class, contractId);
            Coverage coverage = em.find(Coverage.class, coverageId);
            if (contract == null || coverage == null) throw new IllegalArgumentException("Contrat ou garantie introuvable");
            boolean allowed = contract.getInsuranceType().getAvailableCoverages().stream()
                .anyMatch(item -> item.getId().equals(coverageId));
            if (!allowed) throw new IllegalArgumentException("Cette garantie n'est pas disponible pour le type d'assurance.");
            contract.getCoverages().add(coverage);
            return null;
        });
    }

    /**
     * Returns true if a contract with the given contract number exists
     * @param num number
     * @return true if a contract with the given contract number exists
     */
    public boolean contractNumberExists(Long num) {
        EntityManager em = JpaUtil.getEntityManager();
        String jpql = "SELECT COUNT(c) FROM Contract c WHERE contractNumber = :num";
        try (em) {
            return em.createQuery(jpql, Long.class)
                .setParameter("num", num)
                .getSingleResult() > 0L;
        }
    }

    /**
     * Returns a contract from a contract number, or null if it doesn't exist
     * @param contractNumber contract number
     * @return the contract or null if it doesn't exist
     */
    public Contract findByContractNumber(Long contractNumber) {
        EntityManager em = JpaUtil.getEntityManager();
        String jpql = "SELECT c FROM Contract c WHERE c.contractNumber = :num";
        try (em) {
            return em.createQuery(jpql, Contract.class)
                .setParameter("num", contractNumber)
                .getSingleResultOrNull();
        }
    }

    /**
     * Returns all contracts from a given user
     * @param userId user id
     * @return all contracts from the user
     */
    public List<Contract> findByUserId(Long userId) {
        EntityManager em = JpaUtil.getEntityManager();
        String jpql = "SELECT c FROM Contract c WHERE c.user.id = :userId";
        try (em) {
            return em.createQuery(jpql, Contract.class)
                .setParameter("userId", userId)
                .getResultList();
        }
    }

    public List<Contract> findActiveByUserId(Long userId, int limit) {
        if (limit <= 0) return Collections.emptyList();
        EntityManager em = JpaUtil.getEntityManager();
        String jpql = "SELECT c FROM Contract c "
            + "WHERE c.user.id = :userId AND c.status = ACTIVE "
            + "ORDER BY c.startDate DESC LIMIT :limit ";
        try (em) {
            return em.createQuery(jpql, Contract.class)
                .setParameter("userId", userId)
                .setParameter("limit", limit)
                .getResultList();
        }
    }

    public List<Contract> findByUserIdWithCoverages(Long userId) {
        EntityManager em = JpaUtil.getEntityManager();
        String jpql = "SELECT c FROM Contract c "
            + "JOIN FETCH c.coverages "
            + "WHERE c.user.id = :userId";
        try (em) {
            return em.createQuery(jpql, Contract.class)
                .setParameter("userId", userId)
                .getResultList();
        }
    }

    /**
     * Returns all contracts from a given insurance type
     * @param insuranceTypeId insurance type id
     * @return all contracts from the insurance type
     */
    public List<Contract> findByInsuranceType(Long insuranceTypeId) {
        EntityManager em = JpaUtil.getEntityManager();
        String jpql = "SELECT c FROM Contract c WHERE c.insuranceType.id = :insuranceType";
        try (em) {
            return em.createQuery(jpql, Contract.class)
                .setParameter("insuranceType", insuranceTypeId)
                .getResultList();
        }
    }

    /**
     * Returns all contracts with a given status
     * @param status status
     * @return all contracts with the status
     */
    public List<Contract> findByStatus(ContractStatus status) {
        EntityManager em = JpaUtil.getEntityManager();
        String jpql = "SELECT c FROM Contract c WHERE c.status = :status";
        try (em) {
            return em.createQuery(jpql, Contract.class)
                .setParameter("status", status)
                .getResultList();
        }
    }


    /**
     * Finds a contract owned by a user and loads its details.
     */
    public Contract findByIdWithDetails(Long contractId, Long userId) {
        EntityManager entityManager = JpaUtil.getEntityManager();
        try (entityManager) {
            String jpql = "SELECT c FROM Contract c "
                + "WHERE c.id = :contractId "
                + "AND c.user.id = :userId";

            Contract contract = entityManager
                .createQuery(jpql, Contract.class)
                .setParameter("contractId", contractId)
                .setParameter("userId", userId)
                .getResultStream()
                .findFirst()
                .orElse(null);
            if (contract != null) {
                // Load related data before closing the EntityManager.
                contract.getCoverages().size();
                contract.getPayments().size();
                for (var claim : contract.getClaims()) {
                    claim.getClaimType().getName();
                }
            }
            return contract;
        }
    }

    /**
     * Finds a contract and loads its coverages for editing.
     */
    public Contract findByIdForEdit(Long contractId) {
        EntityManager em = JpaUtil.getEntityManager();
        try (em) {
            Contract contract = em.find(Contract.class, contractId);
            if (contract != null) {
                contract.getCoverages().size();
            }
            return contract;
        }
    }


    /**
     * Updates an existing contract.
     *
     * @return true if the contract was updated,
     *         false if it does not exist
     */
    public boolean updateDetails(
        Long contractId,
        Long clientId,
        Long typeId,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal premium,
        Set<Long> coverageIds) {

        return executeInTransaction(em -> {

            // Find the existing contract.
            Contract contract =
                em.find(Contract.class, contractId);

            if (contract == null) {
                return false;
            }

            // Retrieve the selected client and insurance type.
            User client = em.find(User.class, clientId);

            InsuranceType type =
                em.find(InsuranceType.class, typeId);

            if (client == null
                || client.getUserType() != UserType.CLIENT
                || type == null) {
                throw new IllegalArgumentException(
                    "Invalid client or insurance type");
            }

            // Retrieve the selected coverages.

            if (coverageIds == null || coverageIds.isEmpty()) {
                throw new IllegalArgumentException(
                    "At least one coverage is required");
            }

            Set<Coverage> selectedCoverages = new HashSet<>();


            for (Long coverageId : coverageIds) {

                Coverage coverage = em.find(Coverage.class, coverageId);

                // Check that the coverage exists.
                if (coverage == null) {
                    throw new IllegalArgumentException(
                        "Invalid coverage");
                }

                // Check that the coverage is allowed for this insurance type.
                boolean allowed = type.getAvailableCoverages()
                    .stream()
                    .anyMatch(available ->
                        available.getId().equals(coverageId));

                if (!allowed) {
                    throw new IllegalArgumentException(
                        "Coverage is not available for this insurance type");
                }

                selectedCoverages.add(coverage);
            }


            // Update the contract fields.
            contract.setUser(client);
            contract.setInsuranceType(type);
            contract.setStartDate(startDate);
            contract.setEndDate(endDate);
            contract.setPremium(premium);

            // Replace the selected coverages.
            contract.getCoverages().clear();
            contract.getCoverages().addAll(selectedCoverages);

            return true;
        });
    }


    /**
     * Suspends an active contract.
     *
     * @return false if the contract does not exist
     */
    public boolean suspendContract(Long contractId) {

        return executeInTransaction(em -> {
            Contract contract =
                em.find(Contract.class, contractId);

            if (contract == null) {
                return false;
            }
            if (contract.getStatus() != ContractStatus.ACTIVE) {
                throw new IllegalStateException(
                    "Only active contracts can be suspended");
            }
            contract.setStatus(ContractStatus.SUSPENDED);
            return true;
        });
    }


    /**
     * Activates a pending or suspended contract.
     */
    public boolean activateContract(Long contractId, LocalDate today) {

        return executeInTransaction(em -> {

            Contract contract = em.find(Contract.class, contractId);

            if (contract == null) {
                return false;
            }

            ContractStatus status = contract.getStatus();

            // Check the current contract status.
            if (status != ContractStatus.PENDING
                && status != ContractStatus.SUSPENDED) {
                throw new IllegalStateException(
                    "Contract cannot be activated");
            }

            // Check the contract validity period.
            if (contract.getStartDate().isAfter(today)
                || contract.getEndDate().isBefore(today)) {
                throw new IllegalStateException(
                    "Contract is outside its validity period");
            }

            contract.setStatus(ContractStatus.ACTIVE);

            return true;
        });
    }


    /**
     * Terminates a contract.
     *
     * @return false if the contract does not exist
     */
    public boolean terminateContract(Long contractId) {
        return executeInTransaction(em -> {
            Contract contract =
                em.find(Contract.class, contractId);
            if (contract == null) {
                return false;
            }
            ContractStatus status = contract.getStatus();
            if (status != ContractStatus.PENDING && status != ContractStatus.ACTIVE && status != ContractStatus.SUSPENDED) {
                throw new IllegalStateException("Contract cannot be terminated");
            }
            contract.setStatus(ContractStatus.TERMINATED);
            return true;
        });
    }


    public Contract findByIdAndUserId(Long contractId, Long userId) {
        EntityManager em = JpaUtil.getEntityManager();
        String jpql = "SELECT c FROM Contract c "
            + "WHERE c.id = :contractId "
            + "AND c.user.id = :userId";
        try (em) {
            return em
                .createQuery(jpql, Contract.class)
                .setParameter("contractId", contractId)
                .setParameter("userId", userId)
                .getSingleResultOrNull();
        }
    }


    /**
     * Renews an expired contract by extending its end date.
     */
    public boolean renewContract(Long contractId, LocalDate newEndDate) {
        return executeInTransaction(em -> {
            Contract contract = em.find(Contract.class, contractId);
            if (contract == null) {
                return false;
            }
            // Prevent modifications to terminated contracts.
            if (contract.getStatus() == ContractStatus.TERMINATED) {
                throw new IllegalStateException(
                    "Terminated contracts cannot be modified");
            }

            if (contract.getStatus() != ContractStatus.EXPIRED) {
                throw new IllegalStateException(
                    "Only expired contracts can be renewed");
            }
            if (newEndDate == null
                || !newEndDate.isAfter(LocalDate.now())
                || !newEndDate.isAfter(contract.getEndDate())) {
                throw new IllegalArgumentException(
                    "Invalid renewal end date");
            }
            contract.setEndDate(newEndDate);
            contract.setStatus(ContractStatus.ACTIVE);

            return true;
        });
    }

    public long countByUserId(Long userId) {
        EntityManager em = JpaUtil.getEntityManager();
        String jpql = "SELECT Count(c) FROM Contract c "
            + "WHERE c.user.id = :userId";
        try (em) {
            return em.createQuery(jpql, Long.class)
                .setParameter("userId", userId)
                .getSingleResult();
        }
    }

    public long countByUserIdAndStatus(Long userId, ContractStatus status) {
        EntityManager em = JpaUtil.getEntityManager();
        String jpql = "SELECT Count(c) FROM Contract c "
            + "WHERE c.user.id = :userId AND c.status = :status";
        try (em) {
            return em.createQuery(jpql, Long.class)
                .setParameter("userId", userId)
                .setParameter("status", status)
                .getSingleResult();
        }
    }

    /**
     * Returns all contracts with their coverages loaded (to display them without lazy loading errors).
     */
    public List<Contract> findAllWithCoverages() {
        EntityManager em = JpaUtil.getEntityManager();
        String jpql = "SELECT DISTINCT c FROM Contract c LEFT JOIN FETCH c.coverages ORDER BY c.contractNumber";
        try (em) {
            return em.createQuery(jpql, Contract.class).getResultList();
        }
    }

    /**
     * Returns a contract with its coverages and the coverages available for its insurance type.
     * @return the contract or null if it doesn't exist
     */
    public Contract findByIdWithAvailableCoverages(Long contractId) {
        EntityManager em = JpaUtil.getEntityManager();
        try (em) {
            Contract contract = em.find(Contract.class, contractId);
            if (contract != null) {
                contract.getCoverages().size();
                contract.getInsuranceType().getAvailableCoverages().size();
            }
            return contract;
        }
    }

    /**
     * Replaces the coverages of a contract.
     * Every coverage must be available for the insurance type of the contract.
     * @throws IllegalArgumentException if the contract or a coverage doesn't exist, or a coverage isn't available
     */
    public void updateCoverages(Long contractId, Collection<Long> coverageIds) {
        executeInTransaction(em -> {
            Contract contract = em.find(Contract.class, contractId);
            if (contract == null) throw new IllegalArgumentException("Contrat introuvable.");

            Set<Long> allowed = contract.getInsuranceType().getAvailableCoverages().stream()
                .map(Coverage::getId)
                .collect(Collectors.toSet());
            Set<Coverage> wanted = CoverageDAO.loadAll(em, coverageIds);
            for (Coverage coverage : wanted) {
                if (!allowed.contains(coverage.getId())) {
                    throw new IllegalArgumentException(
                        "La garantie « " + coverage.getName() + " » n'est pas proposée pour ce type d'assurance.");
                }
            }

            contract.getCoverages().clear();
            contract.getCoverages().addAll(wanted);
            return null;
        });
    }

    /**
     * Expires contracts whose end date has passed.
     *
     * @return the number of updated contracts
     */
    public int expireOutdatedContracts(LocalDate today) {

        return executeInTransaction(em -> {

            String jpql = """
            UPDATE Contract c
            SET c.status = :expired
            WHERE c.endDate < :today
            AND c.status IN (:pending, :active, :suspended)
            """;

            return em.createQuery(jpql)
                .setParameter("expired", ContractStatus.EXPIRED)
                .setParameter("today", today)
                .setParameter("pending", ContractStatus.PENDING)
                .setParameter("active", ContractStatus.ACTIVE)
                .setParameter("suspended", ContractStatus.SUSPENDED)
                .executeUpdate();
        });
    }

    public long countByCoverage(Long coverageId) {
        String jpql = "SELECT COUNT(c) FROM Contract c " +
            "JOIN c.coverages cov " +
            "WHERE cov.id = :id";
        try (EntityManager em = JpaUtil.getEntityManager()) {
            return em.createQuery(jpql, Long.class)
                .setParameter("id", coverageId)
                .getSingleResult();
        }
    }
}


