package fr.cytech.jeegroupj.dao;

import fr.cytech.jeegroupj.config.JpaUtil;
import fr.cytech.jeegroupj.model.Coverage;
import fr.cytech.jeegroupj.model.InsuranceType;
import jakarta.persistence.EntityManager;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class CoverageDAO extends GenericDAO<Coverage> {
    public CoverageDAO() {
        super(Coverage.class);
    }

    /**
     * Returns true if a coverage with this name already exists (case insensitive)
     * @param name coverage name
     * @param excludeId id of a coverage to ignore (the one being edited), or null
     */
    public boolean nameExists(String name, Long excludeId) {
        EntityManager em = JpaUtil.getEntityManager();
        String jpql = "SELECT COUNT(g) FROM Coverage g WHERE LOWER(g.name) = :name"
            + (excludeId != null ? " AND g.id <> :id" : "");
        try (em) {
            var query = em.createQuery(jpql, Long.class).setParameter("name", name.toLowerCase(Locale.ROOT));
            if (excludeId != null) query.setParameter("id", excludeId);
            return query.getSingleResult() > 0L;
        }
    }

    /**
     * Number of contracts using each coverage (coverages without contract are absent from the map)
     */
    public Map<Long, Long> countContractsByCoverage() {
        EntityManager em = JpaUtil.getEntityManager();
        String jpql = "SELECT g.id, COUNT(c) FROM Contract c JOIN c.coverages g GROUP BY g.id";
        try (em) {
            Map<Long, Long> counts = new HashMap<>();
            for (Object[] row : em.createQuery(jpql, Object[].class).getResultList()) {
                counts.put((Long) row[0], (Long) row[1]);
            }
            return counts;
        }
    }

    /**
     * Deletes a coverage: it is first removed from the insurance types that offer it.
     * @throws IllegalArgumentException if the coverage doesn't exist
     * @throws IllegalStateException if the coverage is used by at least one contract
     */
    public void deleteAndDetach(Long coverageId) {
        executeInTransaction(em -> {
            Coverage coverage = em.find(Coverage.class, coverageId);
            if (coverage == null) throw new IllegalArgumentException("Garantie introuvable.");

            long contracts = em.createQuery(
                    "SELECT COUNT(c) FROM Contract c JOIN c.coverages g WHERE g.id = :id", Long.class)
                .setParameter("id", coverageId)
                .getSingleResult();
            if (contracts > 0) {
                throw new IllegalStateException("Cette garantie est utilisée par " + contracts
                    + " contrat(s) et ne peut pas être supprimée.");
            }

            List<InsuranceType> types = em.createQuery(
                    "SELECT t FROM InsuranceType t JOIN t.availableCoverages g WHERE g.id = :id", InsuranceType.class)
                .setParameter("id", coverageId)
                .getResultList();
            for (InsuranceType type : types) {
                type.getAvailableCoverages().remove(coverage);
            }

            em.remove(coverage);
            return null;
        });
    }

    /**
     * Loads the coverages with the given ids inside an existing persistence context.
     * @throws IllegalArgumentException if one of the ids doesn't match a coverage
     */
    static Set<Coverage> loadAll(EntityManager em, Collection<Long> ids) {
        if (ids == null || ids.isEmpty()) return new HashSet<>();
        List<Coverage> found = em.createQuery("SELECT g FROM Coverage g WHERE g.id IN :ids", Coverage.class)
            .setParameter("ids", ids)
            .getResultList();
        if (found.size() != new HashSet<>(ids).size()) {
            throw new IllegalArgumentException("Une des garanties sélectionnées n'existe plus.");
        }
        return new HashSet<>(found);
    }
}
