package fr.cytech.jeegroupj.dao;

import fr.cytech.jeegroupj.model.InsuranceType;
import fr.cytech.jeegroupj.config.JpaUtil;
import jakarta.persistence.EntityManager;

public class InsuranceTypeDAO extends GenericDAO<InsuranceType> {
    public InsuranceTypeDAO() {
        super(InsuranceType.class);
    }

    /**
     * Finds an insurance type with its available coverages.
     */
    public InsuranceType findByIdWithCoverages(Long typeId) {

        EntityManager em = JpaUtil.getEntityManager();

        try (em) {
            InsuranceType type = em.find(InsuranceType.class, typeId);

            if (type != null) {
                type.getAvailableCoverages().size();
            }

            return type;
        }
    }
}
