package fr.cytech.jeegroupj.dao;

import java.util.List;

import fr.cytech.jeegroupj.config.JpaUtil;
import fr.cytech.jeegroupj.model.ClaimComment;
import fr.cytech.jeegroupj.model.Claim;
import fr.cytech.jeegroupj.model.User;
import jakarta.persistence.EntityManager;

public class ClaimCommentDAO extends GenericDAO<ClaimComment> {
    public ClaimCommentDAO() { super(ClaimComment.class); }
    public List<ClaimComment> findByClaimId(Long claimId) {
        EntityManager em = JpaUtil.getEntityManager();
        try (em) {
            return em.createQuery("SELECT c FROM ClaimComment c JOIN FETCH c.author WHERE c.claim.id = :id ORDER BY c.createdAt", ClaimComment.class)
                .setParameter("id", claimId).getResultList();
        }
    }

    public void create(String content, Long claimId, Long authorId) {
        executeInTransaction(em -> {
            Claim claim = em.find(Claim.class, claimId);
            User author = em.find(User.class, authorId);
            if (claim == null || author == null) throw new IllegalArgumentException("Sinistre ou utilisateur introuvable");
            em.persist(new ClaimComment(content, claim, author));
            return null;
        });
    }
}
