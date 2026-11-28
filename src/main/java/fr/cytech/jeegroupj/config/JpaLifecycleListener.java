package fr.cytech.jeegroupj.config;

import fr.cytech.jeegroupj.service.ContractService;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@WebListener
public class JpaLifecycleListener implements ServletContextListener {

    private ScheduledExecutorService scheduler;

    @Override
    public void contextInitialized(ServletContextEvent event) {
        JpaUtil.init();
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleWithFixedDelay(() -> {
            try {
                ContractService contractService = new ContractService();
                int count = contractService.expireOutdatedContracts();
                if (count > 0) {
                    event.getServletContext().log(
                        count + " contract(s) expired automatically");
                }

            } catch (Exception exception) {
                event.getServletContext().log("Contract expiration check failed", exception);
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
