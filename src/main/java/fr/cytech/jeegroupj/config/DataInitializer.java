package fr.cytech.jeegroupj.config;

import fr.cytech.jeegroupj.dao.CoverageDAO;
import fr.cytech.jeegroupj.dao.InsuranceTypeDAO;
import fr.cytech.jeegroupj.model.Coverage;
import fr.cytech.jeegroupj.model.InsuranceType;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.logging.Logger;

/**
 * Adds the default coverages and insurance types that are missing from the database.
 * Each item is identified by its name (case insensitive): if it already exists it is left untouched,
 * otherwise it is created. It can therefore be run at every startup.
 * Called by {@link JpaLifecycleListener} right after the JPA is initialized.
 */
public final class DataInitializer {
    private static final Logger LOGGER = Logger.getLogger(DataInitializer.class.getName());

    private DataInitializer() {}

    public static void seedIfEmpty() {
        InsuranceTypeDAO types = new InsuranceTypeDAO();
        CoverageDAO coverages = new CoverageDAO();

        // Coverages and types that already exist, indexed by lower-case name
        Map<String, Coverage> knownCoverages = new HashMap<>();
        for (Coverage coverage : coverages.findAll()) {
            knownCoverages.put(key(coverage.getName()), coverage);
        }
        Set<String> knownTypes = new HashSet<>();
        for (InsuranceType type : types.findAll()) {
            knownTypes.add(key(type.getName()));
        }

        addCoverage(coverages, knownCoverages, "Responsabilité civile", "Couvre les dommages corporels et matériels causés à des tiers.");
        addCoverage(coverages, knownCoverages, "Vol", "Indemnise le vol ou la tentative de vol des biens assurés.");
        addCoverage(coverages, knownCoverages, "Incendie", "Couvre les dommages causés par un incendie, une explosion ou la foudre.");
        addCoverage(coverages, knownCoverages, "Accident", "Prend en charge les dommages et blessures consécutifs à un accident.");
        addCoverage(coverages, knownCoverages, "Dégâts des eaux", "Couvre les dommages liés aux fuites, ruptures de canalisations et infiltrations.");
        addCoverage(coverages, knownCoverages, "Assistance", "Dépannage, rapatriement et aide immédiate en cas d'incident.");

        addType(types, knownTypes, knownCoverages, "Automobile", "Couvre votre véhicule et vos déplacements.", "45.00",
            "Responsabilité civile", "Vol", "Incendie", "Accident", "Assistance");
        addType(types, knownTypes, knownCoverages, "Habitation", "Protège votre logement et vos biens.", "25.00",
            "Responsabilité civile", "Vol", "Incendie", "Dégâts des eaux", "Assistance");
        addType(types, knownTypes, knownCoverages, "Santé", "Complète le remboursement de vos frais de santé.", "60.00",
            "Accident", "Assistance");
        addType(types, knownTypes, knownCoverages, "Voyage", "Vous accompagne pendant vos déplacements à l'étranger.", "15.00",
            "Vol", "Accident", "Assistance");
        addType(types, knownTypes, knownCoverages, "Professionnelle", "Protège votre activité, vos locaux et votre matériel.", "80.00",
            "Responsabilité civile", "Vol", "Incendie", "Dégâts des eaux", "Assistance");
    }

    /** Creates the coverage only if no coverage with this name exists. */
    private static void addCoverage(CoverageDAO dao, Map<String, Coverage> known, String name, String description) {
        if (known.containsKey(key(name))) return;
        known.put(key(name), dao.save(new Coverage(name, description)));
        LOGGER.info("Garantie ajoutée : " + name);
    }

    /** Creates the type (with its coverages) only if no type with this name exists. */
    private static void addType(InsuranceTypeDAO dao, Set<String> knownTypes, Map<String, Coverage> knownCoverages,
                                String name, String description, String basePremium, String... coverageNames) {
        if (knownTypes.contains(key(name))) return;
        List<Long> ids = java.util.Arrays.stream(coverageNames)
            .map(n -> knownCoverages.get(key(n)))
            .filter(java.util.Objects::nonNull)
            .map(Coverage::getId)
            .toList();
        dao.createWithCoverages(name, description, new BigDecimal(basePremium), ids);
        knownTypes.add(key(name));
        LOGGER.info("Type d'assurance ajouté : " + name);
    }

    private static String key(String name) {
        return name.trim().toLowerCase(Locale.ROOT);
    }
}