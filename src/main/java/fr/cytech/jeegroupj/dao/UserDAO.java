package fr.cytech.jeegroupj.dao;

import fr.cytech.jeegroupj.config.JpaUtil;
import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.model.enums.UserType;
import jakarta.persistence.EntityManager;

import java.util.List;

public class UserDAO extends GenericDAO<User> {
    public UserDAO() {
        super(User.class);
    }

    /**
     * Returns true if a user with the given email exists
     * @param email email
     * @return true if a user with the given email exists
     */
    public boolean emailExists(String email) {
        EntityManager em = JpaUtil.getEntityManager();
        String jpql = "SELECT COUNT(u) FROM User u WHERE email = :email";
        try (em) {
            return em.createQuery(jpql, Long.class)
                .setParameter("email", email)
                .getSingleResult() > 0L;
        }
    }

    /**
     * Returns the user matching the given email
     * @param email user email
     * @return the user, or null if no such use exists
     */
    public User findByEmail(String email) {
        EntityManager em = JpaUtil.getEntityManager();
        String jpql = "SELECT u FROM User u WHERE u.email = :email";
        try (em) {
            return em.createQuery(jpql, User.class)
                .setParameter("email", email)
                .getSingleResultOrNull();
        }
    }

    /**
     * Returns all users of a given type
     * @param type user type
     * @return list of all users of a given type
     */
    public List<User> findByType(UserType type) {
        EntityManager em = JpaUtil.getEntityManager();
        String jpql = "SELECT u FROM User u WHERE u.userType = :usertype";
        try (em) {
            return em.createQuery(jpql, User.class)
                .setParameter("usertype", type)
                .getResultList();
        }
    }
}
