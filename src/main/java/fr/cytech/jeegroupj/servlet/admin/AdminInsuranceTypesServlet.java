package fr.cytech.jeegroupj.servlet.admin;

import fr.cytech.jeegroupj.dao.ContractDAO;
import fr.cytech.jeegroupj.dao.CoverageDAO;
import fr.cytech.jeegroupj.dao.InsuranceTypeDAO;
import fr.cytech.jeegroupj.model.Coverage;
import fr.cytech.jeegroupj.model.InsuranceType;
import fr.cytech.jeegroupj.service.InsuranceTypeCatalog;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@WebServlet(name = "adminInsuranceTypesServlet", urlPatterns = "/admin/types-assurance")
public class AdminInsuranceTypesServlet extends HttpServlet {
    private final InsuranceTypeDAO insuranceTypes = new InsuranceTypeDAO();
    private final CoverageDAO coverages = new CoverageDAO();
    private final ContractDAO contracts = new ContractDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("adminMessage", req.getSession().getAttribute("adminMessage"));
        req.getSession().removeAttribute("adminMessage");

        List<InsuranceType> types = insuranceTypes.findAllWithCoverages();
        Map<Long, List<Coverage>> coveragesByType = new HashMap<>();
        for (InsuranceType t : types) coveragesByType.put(t.getId(), sortedCoverages(t.getAvailableCoverages()));
        req.setAttribute("typesAssurance", types);
        req.setAttribute("garantiesParType", coveragesByType);
        req.setAttribute("garanties", sortedCoverages(coverages.findAll()));

        Set<Long> checked = new HashSet<>();
        String id = req.getParameter("edit");
        if (id != null && !id.isBlank()) {
            try {
                InsuranceType type = insuranceTypes.findByIdWithCoverages(Long.valueOf(id));
                if (type == null) {
                    req.setAttribute("erreur", "Type d'assurance introuvable.");
                } else {
                    req.setAttribute("typeModifie", type);
                    type.getAvailableCoverages().forEach(g -> checked.add(g.getId()));
                }
            } catch (NumberFormatException ignored) {
                req.setAttribute("erreur", "Identifiant de type invalide.");
            }
        }
        req.setAttribute("garantiesCochees", checked);
        req.getRequestDispatcher("/WEB-INF/views/admin/types-assurance.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String destination = "/admin/types-assurance";
        try {
            if ("delete".equals(req.getParameter("action"))) deleteInsuranceType(req);
            else saveInsuranceType(req);
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("adminMessage", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + destination);
    }

    private void deleteInsuranceType(HttpServletRequest req) {
        long id = Long.parseLong(req.getParameter("id"));
        InsuranceType type = insuranceTypes.findById(id);
        if (type == null) throw new IllegalArgumentException("Type d'assurance introuvable.");
        if (!contracts.findByInsuranceType(id).isEmpty()) {
            throw new IllegalStateException("Ce type est utilisé par un contrat et ne peut pas être supprimé.");
        }
        insuranceTypes.delete(type);
        InsuranceTypeCatalog.refresh(getServletContext());
        req.getSession().setAttribute("adminMessage", "Type d'assurance supprimé.");
    }

    private void saveInsuranceType(HttpServletRequest req) {
        String name = req.getParameter("name");
        String description = req.getParameter("description");
        String premium = req.getParameter("basePremium");
        if (name == null || name.isBlank() || name.length() > 50 || description == null || description.isBlank() || description.length() > 255) {
            throw new IllegalArgumentException("Nom (50 caractères maximum) et description (255 caractères maximum) sont obligatoires.");
        }
        BigDecimal amount;
        try {
            amount = new BigDecimal(premium);
            if (amount.signum() < 0 || amount.scale() > 2) throw new NumberFormatException();
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException("La prime de base doit être un montant positif valide.");
        }
        Set<Long> coverageIds = parseIds(req.getParameterValues("coverageIds"));

        String id = req.getParameter("id");
        Long typeId = (id == null || id.isBlank()) ? null : Long.valueOf(id);
        if (insuranceTypes.nameExists(name.trim(), typeId)) {
            throw new IllegalArgumentException("Un type d'assurance portant ce nom existe déjà.");
        }

        if (typeId == null) {
            insuranceTypes.createWithCoverages(name.trim(), description.trim(), amount, coverageIds);
            req.getSession().setAttribute("adminMessage", "Type d'assurance créé.");
        } else {
            insuranceTypes.updateWithCoverages(typeId, name.trim(), description.trim(), amount, coverageIds);
            req.getSession().setAttribute("adminMessage", "Type d'assurance mis à jour.");
        }
        InsuranceTypeCatalog.refresh(getServletContext());
    }

    /** Garanties triées par nom, pour un affichage stable. */
    private static List<Coverage> sortedCoverages(Collection<Coverage> list) {
        return list.stream()
            .sorted(Comparator.comparing(Coverage::getName, String.CASE_INSENSITIVE_ORDER))
            .toList();
    }

    /** Convertit les identifiants reçus d'un formulaire (cases à cocher) en ensemble de Long. */
    private static Set<Long> parseIds(String[] values) {
        Set<Long> ids = new LinkedHashSet<>();
        if (values == null) return ids;
        for (String value : values) {
            try {
                ids.add(Long.valueOf(value));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Identifiant de garantie invalide.");
            }
        }
        return ids;
    }
}
