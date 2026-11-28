package fr.cytech.jeegroupj.dao;

import fr.cytech.jeegroupj.config.JpaUtil;
import fr.cytech.jeegroupj.model.Payment;
import jakarta.persistence.EntityManager;

import java.util.List;

public class PaymentDAO extends GenericDAO<Payment> {
    public PaymentDAO() {
        super(Payment.class);
    }

    public List<Payment> getFromUserId(Long userId, boolean includeContracts) {
        EntityManager entityManager = JpaUtil.getEntityManager();
        try (entityManager) {
            String jpql = "SELECT p FROM Payment p "
                + (includeContracts ? "JOIN FETCH p.contract " : "")
                + "WHERE p.contract.user.id = :userId "
                + "ORDER BY p.dueDate DESC";

            List<Payment> payments = entityManager
                .createQuery(jpql, entityClass)
                .setParameter("userId", userId)
                .getResultList();
            return payments;
        }
    }

    public List<Payment> getFromUserId(Long userId) {
        return getFromUserId(userId, false);
    }

    public List<Payment> getFromUserIdWithContracts(Long userId) {
        return getFromUserId(userId, true);
    }

    public Payment getNextPaymentForUser(Long userId) {
        EntityManager entityManager = JpaUtil.getEntityManager();
        try (entityManager) {
            String jpql = "SELECT p FROM Payment p "
                + "JOIN FETCH p.contract c "
                + "WHERE c.user.id = :userId AND p.date IS NULL "
                + "ORDER BY p.dueDate ASC LIMIT 1 ";

            return entityManager
                .createQuery(jpql, entityClass)
                .setParameter("userId", userId)
                .getSingleResultOrNull();
        }
    }
}
