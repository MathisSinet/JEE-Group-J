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
     * Returns the user matching the given credentials
     * @param email user email
     * @param passwordHash user password hash
     * @return the user, or null if the credentials are invalid
     */
    public User findByCredentials(String email, String passwordHash) {
        EntityManager em = JpaUtil.getEntityManager();
        String jpql = "SELECT u FROM User u WHERE u.email = :email AND u.password = :password";
        try (em) {
            return em.createQuery(jpql, User.class)
                .setParameter("email", email)
                .setParameter("password", passwordHash)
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
