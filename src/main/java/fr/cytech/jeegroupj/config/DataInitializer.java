package fr.cytech.jeegroupj.config;

import fr.cytech.jeegroupj.dao.CoverageDAO;
import fr.cytech.jeegroupj.dao.InsuranceTypeDAO;
import fr.cytech.jeegroupj.model.Coverage;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Creates the default insurance types and coverages when the database is empty.
 * Called by {@link JpaLifecycleListener} right after the JPA is initialized.
 */
public final class DataInitializer {
    private DataInitializer() {}

    public static void seedIfEmpty() {
        InsuranceTypeDAO types = new InsuranceTypeDAO();
        CoverageDAO coverages = new CoverageDAO();
        if (!types.findAll().isEmpty() || !coverages.findAll().isEmpty()) return;

        Map<String, Coverage> c = new LinkedHashMap<>();
        addCoverage(coverages, c, "Responsabilité civile", "Couvre les dommages corporels et matériels causés à des tiers.");
        addCoverage(coverages, c, "Vol", "Indemnise le vol ou la tentative de vol des biens assurés.");
        addCoverage(coverages, c, "Incendie", "Couvre les dommages causés par un incendie, une explosion ou la foudre.");
        addCoverage(coverages, c, "Accident", "Prend en charge les dommages et blessures consécutifs à un accident.");
        addCoverage(coverages, c, "Dégâts des eaux", "Couvre les dommages liés aux fuites, ruptures de canalisations et infiltrations.");
        addCoverage(coverages, c, "Assistance", "Dépannage, rapatriement et aide immédiate en cas d'incident.");

        addType(types, c, "Automobile", "Couvre votre véhicule et vos déplacements.", "45.00",
            "Responsabilité civile", "Vol", "Incendie", "Accident", "Assistance");
        addType(types, c, "Habitation", "Protège votre logement et vos biens.", "25.00",
            "Responsabilité civile", "Vol", "Incendie", "Dégâts des eaux", "Assistance");
        addType(types, c, "Santé", "Complète le remboursement de vos frais de santé.", "60.00",
            "Accident", "Assistance");
        addType(types, c, "Voyage", "Vous accompagne pendant vos déplacements à l'étranger.", "15.00",
            "Vol", "Accident", "Assistance");
        addType(types, c, "Professionnelle", "Protège votre activité, vos locaux et votre matériel.", "80.00",
            "Responsabilité civile", "Vol", "Incendie", "Dégâts des eaux", "Assistance");
    }

    private static void addCoverage(CoverageDAO dao, Map<String, Coverage> map, String name, String description) {
        map.put(name, dao.save(new Coverage(name, description)));
    }

    private static void addType(InsuranceTypeDAO dao, Map<String, Coverage> map, String name, String description,
                                String basePremium, String... coverageNames) {
        List<Long> ids = java.util.Arrays.stream(coverageNames).map(n -> map.get(n).getId()).toList();
        dao.createWithCoverages(name, description, new BigDecimal(basePremium), ids);
    }
}
