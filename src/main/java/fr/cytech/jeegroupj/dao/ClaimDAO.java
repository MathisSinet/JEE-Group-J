package fr.cytech.jeegroupj.dao;

import fr.cytech.jeegroupj.config.JpaUtil;
import fr.cytech.jeegroupj.model.Claim;
import jakarta.persistence.EntityManager;

import java.util.List;

public class ClaimDAO extends GenericDAO<Claim> {
    public ClaimDAO() {
        super(Claim.class);
    }

    public List<Claim> getFromUserId(Long userId) {
        EntityManager entityManager = JpaUtil.getEntityManager();
        try (entityManager) {
            String jpql = "SELECT c FROM Claim c "
                + "WHERE c.contract.user.id = :userId "
                + "ORDER BY c.date DESC";

            List<Claim> claims = entityManager
                .createQuery(jpql, Claim.class)
                .setParameter("userId", userId)
                .getResultList();
            return claims;
        }
    }
}
