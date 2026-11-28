package fr.cytech.jeegroupj.dao;

import fr.cytech.jeegroupj.config.JpaUtil;
import fr.cytech.jeegroupj.model.Claim;
import jakarta.persistence.EntityManager;

import java.util.List;

public class ClaimDAO extends GenericDAO<Claim> {
    public ClaimDAO() {
        super(Claim.class);
    }

    public List<Claim> findAllWithRelations() {
        EntityManager em = JpaUtil.getEntityManager();
        try (em) {
            return em.createQuery(
                    "SELECT c FROM Claim c JOIN FETCH c.contract contract JOIN FETCH contract.user JOIN FETCH c.claimType ORDER BY c.date DESC",
                    Claim.class)
                .getResultList();
        }
    }

    public List<Claim> getFromUserId(Long userId, boolean includeContracts) {
        EntityManager entityManager = JpaUtil.getEntityManager();
        try (entityManager) {
            String jpql = "SELECT c FROM Claim c "
                + (includeContracts ? "JOIN FETCH c.contract " : "")
                + "WHERE c.contract.user.id = :userId "
                + "ORDER BY c.date DESC";

            List<Claim> claims = entityManager
                .createQuery(jpql, Claim.class)
                .setParameter("userId", userId)
                .getResultList();
            return claims;
        }
    }

    public List<Claim> getFromUserId(Long userId) {
        return getFromUserId(userId, false);
    }

    public List<Claim> getFromUserIdWithContracts(Long userId) {
        return getFromUserId(userId, true);
    }

    public Claim findByIdAndUserIdWithDetails(Long claimId, Long userId) {
        EntityManager em = JpaUtil.getEntityManager();
        try (em) {
            String jpql = "SELECT c FROM Claim c "
                + "JOIN FETCH c.contract contract "
                + "JOIN FETCH contract.insuranceType "
                + "JOIN FETCH c.claimType "
                + "WHERE c.id = :claimId AND contract.user.id = :userId";

            Claim claim = em.createQuery(jpql, Claim.class)
                .setParameter("claimId", claimId)
                .setParameter("userId", userId)
                .getResultStream()
                .findFirst()
                .orElse(null);

            if (claim != null) {
                claim.getContract().getCoverages().size();
            }
            return claim;
        }
    }
}
