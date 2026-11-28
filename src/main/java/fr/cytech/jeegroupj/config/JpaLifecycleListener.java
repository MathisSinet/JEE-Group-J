package fr.cytech.jeegroupj.config;

import fr.cytech.jeegroupj.service.ContractService;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import fr.cytech.jeegroupj.service.InsuranceTypeCatalog;

import java.util.logging.Level;
import java.util.logging.Logger;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@WebListener
public class JpaLifecycleListener implements ServletContextListener {

    private ScheduledExecutorService scheduler;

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
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleWithFixedDelay(() -> {
            try {
                ContractService contractService = new ContractService();
                int count = contractService.expireOutdatedContracts();
                if (count > 0) {
                    sce.getServletContext().log(
                        count + " contract(s) expired automatically");
                }

            } catch (Exception exception) {
                sce.getServletContext().log("Contract expiration check failed", exception);
            }
        }, 0, 1, TimeUnit.HOURS);
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        if (scheduler != null) {
            scheduler.shutdownNow();
            try {scheduler.awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        }
        JpaUtil.close();
    }
}
