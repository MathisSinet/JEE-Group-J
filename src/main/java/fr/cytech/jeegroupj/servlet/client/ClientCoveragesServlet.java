package fr.cytech.jeegroupj.servlet.client;

import fr.cytech.jeegroupj.model.Contract;
import fr.cytech.jeegroupj.model.enums.ContractStatus;
import fr.cytech.jeegroupj.service.ContractService;
import fr.cytech.jeegroupj.service.SessionService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "clientCoveragesServlet", urlPatterns = "/client/coverages")
public class ClientCoveragesServlet extends HttpServlet {
    private static final String JSP = "/WEB-INF/views/client/coverages.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long userId = SessionService.getUserId(req);
        assert userId != null;

        List<Contract> contracts = new ContractService().getContractsByClientIdWithCoverages(userId,
            ContractStatus.ACTIVE);

        req.setAttribute("contracts", contracts);

        req.getRequestDispatcher(JSP).forward(req, resp);
    }
}
