package fr.cytech.jeegroupj.dao;

import fr.cytech.jeegroupj.config.JpaUtil;
import fr.cytech.jeegroupj.model.TestModel;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;

/**
 * Interface between the service and the persistance API
 */
public class TestModelDAO {
    /**
     * Commit a new object in the database
     * @param model new model
     * @return model
     */
    public TestModel create(TestModel model) {
        EntityManager em = JpaUtil
                .getEntityManagerFactory()
                .createEntityManager();

        EntityTransaction tx = em.getTransaction();

        //noinspection TryFinallyCanBeTryWithResources
        try {
            tx.begin();
            em.persist(model);
            tx.commit();
            return model;
        }
        catch (RuntimeException e) {
            if (tx.isActive()) {
                tx.rollback();
            }
            throw e;
        }
        finally {
            em.close();
        }
    }

    public List<TestModel> findAll() {
        EntityManager em = JpaUtil
                .getEntityManagerFactory()
                .createEntityManager();

        try (em) {
            return em.createQuery(
                    "SELECT u FROM TestModel u ORDER BY u.id",
                    TestModel.class
            ).getResultList();
        }
    }
}
