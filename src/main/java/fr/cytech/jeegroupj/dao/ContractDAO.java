package fr.cytech.jeegroupj.dao;

import fr.cytech.jeegroupj.config.JpaUtil;
import fr.cytech.jeegroupj.model.Contract;
import fr.cytech.jeegroupj.model.Coverage;
import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.model.InsuranceType;
import fr.cytech.jeegroupj.model.enums.ContractStatus;
import fr.cytech.jeegroupj.model.enums.UserType;
import jakarta.persistence.EntityManager;

import java.util.List;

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

    public Contract create(Long number, java.time.LocalDate start, java.time.LocalDate end,
                           java.math.BigDecimal premium, Long userId, Long typeId, List<Long> coverageIds) {
        return executeInTransaction(em -> {
            User user = em.find(User.class, userId);
            InsuranceType type = em.find(InsuranceType.class, typeId);
            if (user == null || user.getUserType() != UserType.CLIENT || type == null) throw new IllegalArgumentException("Client ou type introuvable");
            Contract contract = new Contract(number, start, end, premium, ContractStatus.PENDING, user, type);
            if (coverageIds != null) for (Long id : coverageIds) {
                Coverage coverage = em.find(Coverage.class, id);
                if (coverage != null) contract.getCoverages().add(coverage);
            }
            em.persist(contract);
            return contract;
        });
    }

    public Contract findByIdWithCoverages(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try (em) {
            return em.createQuery("SELECT DISTINCT c FROM Contract c LEFT JOIN FETCH c.coverages WHERE c.id = :id", Contract.class)
                .setParameter("id", id).getSingleResultOrNull();
        }
    }

    public void associateCoverage(Long contractId, Long coverageId) {
        executeInTransaction(em -> {
            Contract contract = em.find(Contract.class, contractId);
            Coverage coverage = em.find(Coverage.class, coverageId);
            if (contract == null || coverage == null) throw new IllegalArgumentException("Contrat ou garantie introuvable");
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
}
