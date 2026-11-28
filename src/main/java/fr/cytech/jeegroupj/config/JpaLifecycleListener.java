package fr.cytech.jeegroupj.config;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import fr.cytech.jeegroupj.service.InsuranceTypeCatalog;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Class that listens for the server and opens/closes the JPA when the app starts/ends
 */
@WebListener
public class JpaLifecycleListener
implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        JpaUtil.init();
        try {
            DataInitializer.seedIfEmpty();
            InsuranceTypeCatalog.refresh(sce.getServletContext());
        } catch (RuntimeException e) {
            Logger.getLogger(JpaLifecycleListener.class.getName())
                .log(Level.SEVERE, "Initialisation des données impossible", e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        JpaUtil.close();
    }
}
