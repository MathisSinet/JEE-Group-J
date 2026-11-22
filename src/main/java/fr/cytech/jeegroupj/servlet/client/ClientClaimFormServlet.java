package fr.cytech.jeegroupj.servlet.client;

import fr.cytech.jeegroupj.dto.ContractSummary;
import fr.cytech.jeegroupj.model.ClaimType;
import fr.cytech.jeegroupj.model.enums.ContractStatus;
import fr.cytech.jeegroupj.service.ClaimTypeService;
import fr.cytech.jeegroupj.service.ContractService;
import fr.cytech.jeegroupj.service.SessionService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "clientClaimFormServlet", urlPatterns = "/client/claim-form")
public class ClientClaimFormServlet extends HttpServlet {
    private static final String JSP = "/WEB-INF/views/client/claim-form.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long userId = SessionService.getUserId(req);
        assert userId != null;

        List<ContractSummary> activeContracts = new ContractService().getContractsByClientId(userId, ContractStatus.ACTIVE);
        List<ClaimType> claimTypes = ClaimTypeService.all();

        req.setAttribute("activeContracts", activeContracts);
        req.setAttribute("claimTypes", claimTypes);

        req.getRequestDispatcher(JSP).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        super.doPost(req, resp);
    }
}
