package fr.cytech.jeegroupj.config;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;

/**
 * JPA utils
 */
public final class JpaUtil {
    /**
     * Object used to manipulate the persistance
     */
    private static EntityManagerFactory emf;

    private JpaUtil() {}

    /**
     * Initializes the connection
     */
    public static synchronized void init() {
        if (emf != null && emf.isOpen()) {
            return;
        }

        Map<String, Object> properties = new HashMap<>();

        properties.put(
                "jakarta.persistence.jdbc.user",
                requiredEnv("JEE_J_USERNAME")
        );

        properties.put(
                "jakarta.persistence.jdbc.password",
                requiredEnv("JEE_J_PASSWORD")
        );

        emf = Persistence.createEntityManagerFactory(
                "JEEJPU",
                properties
        );

        dropNotNullConstraint("payment", "date");
        dropNotNullConstraint("payment", "method");
    }

    /**
     * Required environment variable
     * @param name environment variable name
     * @return the environment variable value
     * @throws IllegalStateException if the environment variable doesn't exist
     */
    private static String requiredEnv(String name) {
        String value = System.getenv(name);

        if (value == null || value.isBlank()) {
            throw new IllegalStateException(
                    "Variable d'environnement absente : " + name
            );
        }

        return value;
    }

    /**
     * Get the entity manager factory
     * @return the entity manager factory
     * @throws IllegalStateException if the emf isn't initialized
     */
    public static EntityManagerFactory getEntityManagerFactory() {
        if (emf == null || !emf.isOpen()) {
            // init();
            throw new IllegalStateException(
                    "JPA n'est pas initialisé"
            );
        }

        return emf;
    }

    /**
     * Get a new entity manager
     * @return a new entity manager
     */
    public static EntityManager getEntityManager() {
        return getEntityManagerFactory().createEntityManager();
    }

    /**
     * Closes the entity manager factory
     */
    public static synchronized void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }

        emf = null;
    }

    private static void dropNotNullConstraint(String table, String column) {
        String lookupSql = "SELECT COLUMN_TYPE, IS_NULLABLE " +
            "FROM information_schema.COLUMNS " +
            "WHERE TABLE_SCHEMA = DATABASE() " +
            "AND TABLE_NAME = '" + table +"' " +
            "AND COLUMN_NAME = '" + column + "'";

        try (EntityManager em = getEntityManager()) {
            em.getTransaction().begin();

            Object[] result = (Object[]) em.createNativeQuery(lookupSql, Object[].class)
                .getSingleResult();

            if (result != null && "NO".equalsIgnoreCase(String.valueOf(result[1]))) {
                String columnType = String.valueOf(result[0]);

                String alterSql = "ALTER TABLE " + table + " MODIFY COLUMN `" + column + "` " + columnType + " NULL";
                em.createNativeQuery(alterSql).executeUpdate();
            }

            em.getTransaction().commit();
        }
        catch (Exception e) {
            System.err.println("Could not alter column constraint: " + e.getMessage());
        }
    }
}
