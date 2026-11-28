package fr.cytech.jeegroupj.dao;

import fr.cytech.jeegroupj.config.JpaUtil;
import fr.cytech.jeegroupj.model.InsuranceType;
import jakarta.persistence.EntityManager;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

public class InsuranceTypeDAO extends GenericDAO<InsuranceType> {
    public InsuranceTypeDAO() {
        super(InsuranceType.class);
    }

    /**
     * Returns all insurance types with their available coverages loaded
     */
    public List<InsuranceType> findAllWithCoverages() {
        EntityManager em = JpaUtil.getEntityManager();
        String jpql = "SELECT DISTINCT t FROM InsuranceType t LEFT JOIN FETCH t.availableCoverages ORDER BY t.name";
        try (em) {
            return em.createQuery(jpql, InsuranceType.class).getResultList();
        }
    }

    /**
     * Returns an insurance type with its available coverages loaded, or null if it doesn't exist
     */
    public InsuranceType findByIdWithCoverages(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try (em) {
            InsuranceType type = em.find(InsuranceType.class, id);
            if (type != null) type.getAvailableCoverages().size();
            return type;
        }
    }

    /**
     * Returns true if an insurance type with this name already exists (case insensitive)
     * @param excludeId id of a type to ignore (the one being edited), or null
     */
    public boolean nameExists(String name, Long excludeId) {
        EntityManager em = JpaUtil.getEntityManager();
        String jpql = "SELECT COUNT(t) FROM InsuranceType t WHERE LOWER(t.name) = :name"
            + (excludeId != null ? " AND t.id <> :id" : "");
        try (em) {
            var query = em.createQuery(jpql, Long.class).setParameter("name", name.toLowerCase(Locale.ROOT));
            if (excludeId != null) query.setParameter("id", excludeId);
            return query.getSingleResult() > 0L;
        }
    }

    /**
     * Creates an insurance type with its available coverages
     * @throws IllegalArgumentException if a coverage doesn't exist
     */
    public InsuranceType createWithCoverages(String name, String description, BigDecimal basePremium,
                                             Collection<Long> coverageIds) {
        return executeInTransaction(em -> {
            InsuranceType type = new InsuranceType(name, description, basePremium);
            type.getAvailableCoverages().addAll(CoverageDAO.loadAll(em, coverageIds));
            em.persist(type);
            return type;
        });
    }

    /**
     * Updates an insurance type and replaces its available coverages
     * @throws IllegalArgumentException if the type or a coverage doesn't exist
     */
    public void updateWithCoverages(Long id, String name, String description, BigDecimal basePremium,
                                    Collection<Long> coverageIds) {
        executeInTransaction(em -> {
            InsuranceType type = em.find(InsuranceType.class, id);
            if (type == null) throw new IllegalArgumentException("Type d'assurance introuvable.");
            type.setName(name);
            type.setDescription(description);
            type.setBasePremium(basePremium);
            type.getAvailableCoverages().clear();
            type.getAvailableCoverages().addAll(CoverageDAO.loadAll(em, coverageIds));
            return null;
        });
    }
}
