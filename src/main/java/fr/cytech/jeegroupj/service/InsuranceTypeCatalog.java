package fr.cytech.jeegroupj.service;

import fr.cytech.jeegroupj.dao.InsuranceTypeDAO;
import fr.cytech.jeegroupj.model.InsuranceType;
import jakarta.servlet.ServletContext;

import java.text.Normalizer;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Keeps the list of insurance types in the application scope ("typesAssurance")
 * so that public pages (home, footer, login) always display the types configured by the admin.
 * Call {@link #refresh(ServletContext)} after any change of the insurance types.
 */
public final class InsuranceTypeCatalog {
    public static final String ATTRIBUTE = "typesAssurance";

    private InsuranceTypeCatalog() {}

    /** Light view of an insurance type for JSP pages. */
    public static final class Entry {
        private final Long id;
        private final String name;
        private final String image;

        Entry(Long id, String name, String image) {
            this.id = id;
            this.name = name;
            this.image = image;
        }

        public Long getId() { return id; }
        public String getName() { return name; }
        /** Path of the illustration relative to the context path, or null if there isn't any */
        public String getImage() { return image; }
    }

    public static void refresh(ServletContext context) {
        List<Entry> entries = new InsuranceTypeDAO().findAll().stream()
            .sorted(Comparator.comparing(InsuranceType::getId))
            .map(t -> new Entry(t.getId(), t.getName(), imageFor(t.getName())))
            .toList();
        context.setAttribute(ATTRIBUTE, entries);
    }

    private static String imageFor(String name) {
        String n = Normalizer.normalize(name, Normalizer.Form.NFD)
            .replaceAll("\\p{M}", "")
            .toLowerCase(Locale.ROOT);
        if (n.contains("auto")) return "/img/types/auto.png";
        if (n.contains("habitation") || n.contains("logement")) return "/img/types/habitation.jpg";
        if (n.contains("sante")) return "/img/types/sante.jpg";
        if (n.contains("voyage")) return "/img/types/voyage.jpg";
        if (n.contains("pro")) return "/img/types/pro.jpg";
        return null;
    }
}
