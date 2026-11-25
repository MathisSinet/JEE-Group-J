package fr.cytech.jeegroupj.servlet.client;

import fr.cytech.jeegroupj.dto.ClaimDTO;
import fr.cytech.jeegroupj.dto.ContractSummary;
import fr.cytech.jeegroupj.model.ClaimType;
import fr.cytech.jeegroupj.model.enums.ContractStatus;
import fr.cytech.jeegroupj.service.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@WebServlet(name = "clientClaimFormServlet", urlPatterns = "/client/claim-form")
@MultipartConfig
public class ClientClaimFormServlet extends HttpServlet {
    private static final String JSP = "/WEB-INF/views/client/claim-form.jsp";

    private void setRequestAttributes(HttpServletRequest req, long userId) {
        List<ContractSummary> activeContracts = new ContractService().getContractsByClientId(userId, ContractStatus.ACTIVE);
        List<ClaimType> claimTypes = ClaimTypeService.all();
        List<ClaimDTO> claimHistory = ClaimService.getByUserId(userId);

        req.setAttribute("activeContracts", activeContracts);
        req.setAttribute("claimTypes", claimTypes);
        req.setAttribute("claimHistory", claimHistory);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long userId = SessionService.getUserId(req);
        assert userId != null;
        setRequestAttributes(req, userId);
        req.getRequestDispatcher(JSP).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long userId = SessionService.getUserId(req);
        assert userId != null;
        Map<String, String> params = FormService.convertParameterMap(req.getParameterMap());

        try {
            ClaimService.createClaim(params, userId);
        }
        catch (FormException e) {
            req.setAttribute("form", params);
            req.setAttribute("errors", e.getErrorMap());
            setRequestAttributes(req, userId);
            req.getRequestDispatcher(JSP).forward(req, resp);
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/client/sinistres");
    }
}
