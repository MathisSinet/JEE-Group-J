package fr.cytech.jeegroupj.dao;

import fr.cytech.jeegroupj.config.JpaUtil;
import fr.cytech.jeegroupj.model.Payment;
import fr.cytech.jeegroupj.model.Contract;
import fr.cytech.jeegroupj.model.enums.PaymentMethod;
import fr.cytech.jeegroupj.model.enums.PaymentStatus;
import jakarta.persistence.EntityManager;

import java.util.List;

public class PaymentDAO extends GenericDAO<Payment> {
    public PaymentDAO() {
        super(Payment.class);
    }

    public List<Payment> findAllWithRelations() {
        EntityManager em = JpaUtil.getEntityManager();
        try (em) {
            return em.createQuery("SELECT p FROM Payment p JOIN FETCH p.contract c JOIN FETCH c.user ORDER BY p.dueDate DESC", Payment.class)
                .getResultList();
        }
    }

    public void create(java.math.BigDecimal amount, java.time.LocalDate date, PaymentMethod method, Long contractId) {
        executeInTransaction(em -> {
            Contract contract = em.find(Contract.class, contractId);
            if (contract == null) throw new IllegalArgumentException("Contrat introuvable");
            em.persist(new Payment(amount, date, date, method, PaymentStatus.DONE, contract));
            return null;
        });
    }

    public void recordPayment(Long paymentId, java.time.LocalDate date, PaymentMethod method) {
        executeInTransaction(em -> {
            Payment payment = em.find(Payment.class, paymentId);
            if (payment == null) throw new IllegalArgumentException("Paiement introuvable");
            if (payment.getStatus() == PaymentStatus.DONE) throw new IllegalStateException("Ce paiement a déjà été enregistré");
            payment.setDate(date);
            payment.setMethod(method);
            payment.setStatus(PaymentStatus.DONE);
            return payment;
        });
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

    public int updateLatePayments() {
        try (EntityManager entityManager = JpaUtil.getEntityManager()) {
            String jpql = "";
            return entityManager
                .createQuery("UPDATE Payment p "
                    + "SET p.status = LATE "
                    + "WHERE p.status = PENDING AND p.dueDate < CURRENT DATE")
                .executeUpdate();
        }
    }
}
