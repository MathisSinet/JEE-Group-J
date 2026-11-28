package fr.cytech.jeegroupj.servlet.admin;

import fr.cytech.jeegroupj.dao.CoverageDAO;
import fr.cytech.jeegroupj.model.Coverage;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;

@WebServlet(name = "adminCoveragesServlet", urlPatterns = "/admin/garanties")
public class AdminCoveragesServlet extends HttpServlet {
    private final CoverageDAO coverages = new CoverageDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("adminMessage", req.getSession().getAttribute("adminMessage"));
        req.getSession().removeAttribute("adminMessage");

        req.setAttribute("garanties", sortedCoverages(coverages.findAll()));
        req.setAttribute("compteurs", coverages.countContractsByCoverage());
        String id = req.getParameter("edit");
        if (id != null && !id.isBlank()) {
            try {
                Coverage coverage = coverages.findById(Long.valueOf(id));
                if (coverage == null) req.setAttribute("erreur", "Garantie introuvable.");
                else req.setAttribute("garantieModifiee", coverage);
            } catch (NumberFormatException ignored) {
                req.setAttribute("erreur", "Identifiant de garantie invalide.");
            }
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/garanties.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String destination = "/admin/garanties";
        try {
            if ("delete".equals(req.getParameter("action"))) deleteCoverage(req);
            else saveCoverage(req);
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("adminMessage", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + destination);
    }

    private void saveCoverage(HttpServletRequest req) {
        String name = req.getParameter("name");
        String description = req.getParameter("description");
        if (name == null || name.isBlank() || name.length() > 50 || description == null || description.isBlank() || description.length() > 255) {
            throw new IllegalArgumentException("Nom (50 caractères maximum) et description (255 caractères maximum) sont obligatoires.");
        }
        String id = req.getParameter("id");
        Long coverageId = (id == null || id.isBlank()) ? null : Long.valueOf(id);
        if (coverages.nameExists(name.trim(), coverageId)) {
            throw new IllegalArgumentException("Une garantie portant ce nom existe déjà.");
        }

        if (coverageId == null) {
            coverages.save(new Coverage(name.trim(), description.trim()));
            req.getSession().setAttribute("adminMessage", "Garantie créée.");
        } else {
            Coverage coverage = coverages.findById(coverageId);
            if (coverage == null) throw new IllegalArgumentException("Garantie introuvable.");
            coverage.setName(name.trim());
            coverage.setDescription(description.trim());
            coverages.update(coverage);
            req.getSession().setAttribute("adminMessage", "Garantie mise à jour.");
        }
    }

    private void deleteCoverage(HttpServletRequest req) {
        coverages.deleteAndDetach(Long.parseLong(req.getParameter("id")));
        req.getSession().setAttribute("adminMessage", "Garantie supprimée.");
    }

    /** Garanties triées par nom, pour un affichage stable. */
    private static List<Coverage> sortedCoverages(Collection<Coverage> list) {
        return list.stream()
            .sorted(Comparator.comparing(Coverage::getName, String.CASE_INSENSITIVE_ORDER))
            .toList();
    }
}
