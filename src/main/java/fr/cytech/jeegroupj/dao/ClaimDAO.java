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
}
