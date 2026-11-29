package fr.cytech.jeegroupj.servlet.admin;

import fr.cytech.jeegroupj.dao.CoverageDAO;
import fr.cytech.jeegroupj.model.Coverage;
import fr.cytech.jeegroupj.service.CoverageService;
import fr.cytech.jeegroupj.service.FormException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "adminCoveragesServlet", urlPatterns = "/admin/garanties")
public class AdminCoveragesServlet extends HttpServlet {
    private final CoverageDAO coverages = new CoverageDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("adminMessage", req.getSession().getAttribute("adminMessage"));
        req.getSession().removeAttribute("adminMessage");

        req.setAttribute("garanties", CoverageService.toSorted(CoverageService.all()));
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
            if ("delete".equals(req.getParameter("action"))) CoverageService.deleteCoverage(req);
            else CoverageService.saveCoverage(req);
        } catch (FormException e) {
            req.getSession().setAttribute("adminMessage", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + destination);
    }
}
