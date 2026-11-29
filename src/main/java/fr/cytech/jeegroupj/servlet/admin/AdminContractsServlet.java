package fr.cytech.jeegroupj.servlet.admin;

import fr.cytech.jeegroupj.dao.ContractDAO;
import fr.cytech.jeegroupj.model.Contract;
import fr.cytech.jeegroupj.model.Coverage;
import fr.cytech.jeegroupj.service.ContractService;
import fr.cytech.jeegroupj.service.CoverageService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@WebServlet(name = "adminContractsServlet", urlPatterns = "/admin/contrats")
public class AdminContractsServlet extends HttpServlet {
    private final ContractDAO contracts = new ContractDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("adminMessage", req.getSession().getAttribute("adminMessage"));
        req.getSession().removeAttribute("adminMessage");

        ContractService contractService = new ContractService();

        List<Contract> all = contractService.allContractsWithCoverages();
        Map<Long, List<Coverage>> coveragesByContract = new HashMap<>();
        for (Contract c : all) coveragesByContract.put(c.getId(), CoverageService.toSorted(c.getCoverages()));
        req.setAttribute("contrats", all);
        req.setAttribute("garantiesParContrat", coveragesByContract);

        String id = req.getParameter("edit");
        if (id != null && !id.isBlank()) {
            try {
                Contract contract = contractService.getByIdWithCoverages(Long.valueOf(id));
                if (contract == null) {
                    req.setAttribute("erreur", "Contrat introuvable.");
                } else {
                    Set<Long> checked = new HashSet<>();
                    contract.getCoverages().forEach(g -> checked.add(g.getId()));
                    req.setAttribute("contratModifie", contract);
                    req.setAttribute("garantiesDisponibles", CoverageService.toSorted(contract.getInsuranceType().getAvailableCoverages()));
                    req.setAttribute("garantiesCochees", checked);
                }
            } catch (NumberFormatException ignored) {
                req.setAttribute("erreur", "Identifiant de contrat invalide.");
            }
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/contrats.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String destination = "/admin/contrats";
        try {
            updateContractCoverages(req);
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("adminMessage", e.getMessage());
            // Erreur sur l'association des garanties : on revient sur le contrat édité
            String contractId = req.getParameter("contractId");
            if (contractId != null && contractId.matches("\\d+")) {
                destination = "/admin/contrats?edit=" + contractId;
            }
        }
        resp.sendRedirect(req.getContextPath() + destination);
    }

    private void updateContractCoverages(HttpServletRequest req) {
        long id = Long.parseLong(req.getParameter("contractId"));
        contracts.updateCoverages(id, parseIds(req.getParameterValues("coverageIds")));
        req.getSession().setAttribute("adminMessage", "Garanties du contrat mises à jour.");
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
