package fr.cytech.jeegroupj.servlet.client;

import fr.cytech.jeegroupj.dto.ClaimDTO;
import fr.cytech.jeegroupj.service.ClaimService;
import fr.cytech.jeegroupj.service.ContractService;
import fr.cytech.jeegroupj.service.PaymentService;
import fr.cytech.jeegroupj.service.SessionService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "dashboardServlet", urlPatterns = "/client/dashboard")
public class DashboardServlet extends HttpServlet {
    private static final String JSP = "/WEB-INF/views/client/dashboard.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long userId = SessionService.getUserId(req);
        assert userId != null;

        ContractService contractService = new ContractService();

        List<ClaimDTO> openClaims = ClaimService.getOpenClaimsForClient(userId);
        int nbClaims = openClaims.size();

        req.setAttribute("nbContracts", contractService.countContractsFromClient(userId));
        req.setAttribute("nbActiveContracts", contractService.countActiveContractsFromClient(userId));
        req.setAttribute("nextPayment", PaymentService.getNextPaymentForClient(userId));
        req.setAttribute("nbClaims", nbClaims);
        req.setAttribute("claim", nbClaims >= 1 ? openClaims.getFirst() : null);
        req.setAttribute("contracts", contractService.getNActiveContractsByClientId(userId, 5));

        req.getRequestDispatcher(JSP).forward(req, resp);
    }
}
