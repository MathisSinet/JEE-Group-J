package fr.cytech.jeegroupj.dao;

import fr.cytech.jeegroupj.config.JpaUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;
import java.util.function.Function;

public abstract class GenericDAO<T> {
    protected final Class<T> entityClass;

    public GenericDAO(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    protected <R> R executeInTransaction(Function<EntityManager, R> action) {
        EntityManager em = JpaUtil.getEntityManager();
        EntityTransaction tx = em.getTransaction();

        try {
            tx.begin();

            R result = action.apply(em);

            tx.commit();

            return result;

        } catch (RuntimeException e) {

            if (tx.isActive()) {
                tx.rollback();
            }

            throw e;

        } finally {
            em.close();
        }
    }

    // CREATE
    protected T save(EntityManager em, T entity) {
        em.persist(entity);
        return entity;
    }
    public T save(T entity) {
        return executeInTransaction(em -> save(em, entity));
    }

    // READ
    protected T findById(EntityManager em, Long id) {
        return em.find(entityClass, id);
    }
    public T findById(Long id) {
        EntityManager em = JpaUtil.getEntityManager();
        try {
            return findById(em, id);
        }
        finally {
            em.close();
        }
    }

    // READ ALL
    protected List<T> findAll(EntityManager em) {
        String jpql = "SELECT e FROM " + entityClass.getSimpleName() + " e";

        return em.createQuery(jpql, entityClass)
            .getResultList();
    }
    public List<T> findAll() {
        EntityManager em = JpaUtil.getEntityManager();

        try {
            return findAll(em);
        }
        finally {
            em.close();
        }
    }

    // UPDATE
    protected T update(EntityManager em, T entity) {
        return em.merge(entity);
    }
    public T update(T entity) {
        return executeInTransaction(em -> update(em, entity));
    }

    // DELETE
    protected Object delete(EntityManager em, T entity) {
        T managedEntity = em.merge(entity);
        em.remove(managedEntity);
        return null;
    }
    public void delete(T entity) {
        executeInTransaction(em -> delete(em, entity));
    }

    // DELETE BY ID
    protected Object deleteById(EntityManager em, Long id) {
        T entity = em.find(entityClass, id);
        if (entity != null) {
            em.remove(entity);
        }
        return null;
    }
    public void deleteById(Long id) {
        executeInTransaction(em -> deleteById(em, id));
    }
}
