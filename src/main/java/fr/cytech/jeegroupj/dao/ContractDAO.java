package fr.cytech.jeegroupj.dao;

import fr.cytech.jeegroupj.config.JpaUtil;
import fr.cytech.jeegroupj.model.Contract;
import fr.cytech.jeegroupj.model.enums.ContractStatus;
import jakarta.persistence.EntityManager;

import java.util.Collections;
import java.util.List;

public class ContractDAO extends GenericDAO<Contract> {
    public ContractDAO() {
        super(Contract.class);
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
}
