package fr.cytech.jeegroupj.config;

import fr.cytech.jeegroupj.service.ContractService;
import fr.cytech.jeegroupj.service.PaymentService;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import fr.cytech.jeegroupj.service.InsuranceTypeCatalog;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@WebListener
public class JpaLifecycleListener implements ServletContextListener {
    private ServletContext context;
    private ScheduledExecutorService scheduler;

    private void initializeData() {
        try {
            DataInitializer.seedIfEmpty();
            InsuranceTypeCatalog.refresh(context);
        } catch (RuntimeException e) {
            context.log("[ERREUR] Initialisation des données impossible", e);
        }
    }

    private void databaseSchedule() {
        try {
            ContractService contractService = new ContractService();
            int count = contractService.expireOutdatedContracts();
            if (count > 0) {
                context.log(
                    count + " contract(s) expired automatically");
            }

        } catch (Exception exception) {
            context.log("Contract expiration check failed", exception);
        }
        try {
            int count = PaymentService.updateLatePayments();
            if (count > 0) {
                context.log(
                    count + " payment(s) became late");
            }

        } catch (Exception exception) {
            context.log("Late payment check failed", exception);
        }
    }

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        JpaUtil.init();
        this.context = sce.getServletContext();
        initializeData();
        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleWithFixedDelay(this::databaseSchedule, 0, 1, TimeUnit.HOURS);
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        if (scheduler != null) {
            scheduler.shutdownNow();
            try {
                scheduler.awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        }
        JpaUtil.close();
    }
}
