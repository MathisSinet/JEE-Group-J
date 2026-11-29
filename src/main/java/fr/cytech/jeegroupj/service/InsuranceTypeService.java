package fr.cytech.jeegroupj.service;

import fr.cytech.jeegroupj.dao.InsuranceTypeDAO;
import fr.cytech.jeegroupj.model.InsuranceType;
import jakarta.servlet.http.HttpServletRequest;

import java.math.BigDecimal;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class InsuranceTypeService {
    public static List<InsuranceType> all() {
        return new InsuranceTypeDAO().findAll();
    }

    public static List<InsuranceType> allWithCoverages() {
        return new InsuranceTypeDAO().findAllWithCoverages();
    }

    public static InsuranceType getByIdWithCoverages(Long id) {
        return new InsuranceTypeDAO().findByIdWithCoverages(id);
    }

    public static void deleteInsuranceType(HttpServletRequest req)
        throws FormException {
        InsuranceTypeDAO dao = new InsuranceTypeDAO();
        Map<String, String> params = FormService.convertParameterMap(req.getParameterMap());

        long id = FormService.parseInteger(params, "id");
        InsuranceType type = dao.findById(id);
        if (type == null)
            throw new FormException("Type d'assurance introuvable.");
        if (new ContractService().countByInsuranceType(id) > 0) {
            throw new FormException("Ce type est utilisé par un contrat et ne peut pas être supprimé.");
        }
        dao.delete(type);
        InsuranceTypeCatalog.refresh(req.getServletContext());
        req.getSession().setAttribute("adminMessage", "Type d'assurance supprimé.");
    }

    public static void saveInsuranceType(HttpServletRequest req)
        throws FormException {
        InsuranceTypeDAO dao = new InsuranceTypeDAO();

        Map<String, String> params = FormService.convertParameterMap(req.getParameterMap());
        String name;
        String description;
        BigDecimal premium;

        try {
            name = FormService.parseParam(params, "name", 50);
        }
        catch (FormException e) {
            throw new FormException("Nom invalide : " + e.getMessage());
        }
        try {
            description = FormService.parseParam(params, "description", 255);
        }
        catch (FormException e) {
            throw new FormException("Description invalide : " + e.getMessage());
        }
        try {
            premium = FormService.parseBigDecimal(params, "basePremium", BigDecimal.ZERO, BigDecimal.valueOf(1e9));
        }
        catch (FormException e) {
            throw new FormException("Prime de base invalide : " + e.getMessage());
        }

        Set<Long> coverageIds = FormService.parseIntegers(req.getParameterValues("coverageIds"));

        String id = req.getParameter("id");
        Long typeId = (id == null || id.isBlank()) ? null : Long.valueOf(id);
        if (dao.nameExists(name.trim(), typeId)) {
            throw new FormException("Un type d'assurance portant ce nom existe déjà.");
        }

        if (typeId == null) {
            dao.createWithCoverages(name.trim(), description.trim(), premium, coverageIds);
            req.getSession().setAttribute("adminMessage", "Type d'assurance créé.");
        } else {
            dao.updateWithCoverages(typeId, name.trim(), description.trim(), premium, coverageIds);
            req.getSession().setAttribute("adminMessage", "Type d'assurance mis à jour.");
        }
        InsuranceTypeCatalog.refresh(req.getServletContext());
    }
}
