package fr.cytech.jeegroupj.servlet.admin;

import fr.cytech.jeegroupj.dao.ContractDAO;
import fr.cytech.jeegroupj.dao.CoverageDAO;
import fr.cytech.jeegroupj.dao.InsuranceTypeDAO;
import fr.cytech.jeegroupj.model.Coverage;
import fr.cytech.jeegroupj.model.InsuranceType;
import fr.cytech.jeegroupj.service.CoverageService;
import fr.cytech.jeegroupj.service.FormException;
import fr.cytech.jeegroupj.service.InsuranceTypeCatalog;
import fr.cytech.jeegroupj.service.InsuranceTypeService;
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
    private final ContractDAO contracts = new ContractDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("adminMessage", req.getSession().getAttribute("adminMessage"));
        req.getSession().removeAttribute("adminMessage");

        List<InsuranceType> types = InsuranceTypeService.allWithCoverages();
        Map<Long, List<Coverage>> coveragesByType = new HashMap<>();
        for (InsuranceType t : types) coveragesByType.put(t.getId(), sortedCoverages(t.getAvailableCoverages()));
        req.setAttribute("typesAssurance", types);
        req.setAttribute("garantiesParType", coveragesByType);
        req.setAttribute("garanties", sortedCoverages(CoverageService.all()));

        Set<Long> checked = new HashSet<>();
        String id = req.getParameter("edit");
        if (id != null && !id.isBlank()) {
            try {
                InsuranceType type = InsuranceTypeService.getByIdWithCoverages(Long.valueOf(id));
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
            if ("delete".equals(req.getParameter("action"))) InsuranceTypeService.deleteInsuranceType(req);
            else InsuranceTypeService.saveInsuranceType(req);
        } catch (FormException | IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("adminMessage", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + destination);
    }

    /** Garanties triées par nom, pour un affichage stable. */
    private static List<Coverage> sortedCoverages(Collection<Coverage> list) {
        return list.stream()
            .sorted(Comparator.comparing(Coverage::getName, String.CASE_INSENSITIVE_ORDER))
            .toList();
    }
}
