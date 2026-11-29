package fr.cytech.jeegroupj.service;

import fr.cytech.jeegroupj.dao.CoverageDAO;
import fr.cytech.jeegroupj.model.Coverage;
import jakarta.servlet.http.HttpServletRequest;

import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class CoverageService {
    public static List<Coverage> all() {
        return new CoverageDAO().findAll();
    }

    public static Map<Long, Long> countContractsByCoverage() {
        return new CoverageDAO().countContractsByCoverage();
    }

    public static List<Coverage> toSorted(Collection<Coverage> coverages) {
        return coverages.stream()
            .sorted(Comparator.comparing(Coverage::getName, String.CASE_INSENSITIVE_ORDER))
            .toList();
    }

    public static void saveCoverage(HttpServletRequest req)
        throws FormException {
        CoverageDAO dao = new CoverageDAO();
        Map<String, String> params = FormService.convertParameterMap(req.getParameterMap());

        String name;
        try {
            name = FormService.parseParam(params, "name", 50);
        }
        catch (FormException e) {
            throw new FormException("Nom invalide : " + e.getMessage());
        }

        String description;
        try {
            description = FormService.parseParam(params, "description", 255);
        }
        catch (FormException e) {
            throw new FormException("Description invalide : " + e.getMessage());
        }

        String id = req.getParameter("id");
        Long coverageId = (id == null || id.isBlank()) ? null : Long.valueOf(id);
        if (dao.nameExists(name, coverageId)) {
            throw new FormException("Une garantie portant ce nom existe déjà.");
        }

        if (coverageId == null) {
            dao.save(new Coverage(name, description));
            req.getSession().setAttribute("adminMessage", "Garantie créée.");
        } else {
            Coverage coverage = dao.findById(coverageId);
            if (coverage == null) throw new FormException("Garantie introuvable.");
            coverage.setName(name);
            coverage.setDescription(description);
            dao.update(coverage);
            req.getSession().setAttribute("adminMessage", "Garantie mise à jour.");
        }
    }

    public static void deleteCoverage(HttpServletRequest req)
        throws FormException {
        ContractService contractService = new ContractService();
        CoverageDAO dao = new CoverageDAO();

        long coverageId = FormService.parseInteger(FormService.convertParameterMap(req.getParameterMap()), "id");
        Coverage coverage = dao.findById(coverageId);
        if (coverage == null) throw new FormException("Garantie introuvable.");

        long contractCount = contractService.countByCoverage(coverageId);
        if (contractCount > 0) {
            throw new FormException("Cette garantie est utilisée par " + contractCount
                + " contrat(s) et ne peut pas être supprimée.");
        }

        dao.deleteAndDetach(coverageId);

        req.getSession().setAttribute("adminMessage", "Garantie supprimée.");
    }
}
