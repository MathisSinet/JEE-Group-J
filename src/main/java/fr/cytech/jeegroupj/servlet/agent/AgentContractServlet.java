package fr.cytech.jeegroupj.servlet.agent;

import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.model.enums.UserType;
import fr.cytech.jeegroupj.service.ContractService;
import fr.cytech.jeegroupj.service.SessionService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "agentContractServlet", urlPatterns = "/agent/contrats")
public class AgentContractServlet extends HttpServlet {

    private final ContractService contractService =
        new ContractService();

    @Override
    protected void doGet(
        HttpServletRequest request,
        HttpServletResponse response)
        throws ServletException, IOException {

// Read filters from the request.
        String query = request.getParameter("q");
        String status = request.getParameter("status");
        String insuranceType = request.getParameter("insuranceType");

// Search matching contracts.
        try {
            request.setAttribute(
                "contracts",
                contractService.searchContracts(
                    query, status, insuranceType)
            );
        } catch (IllegalArgumentException exception) {
            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Invalid contract status");
            return;
        }

// Display the JSP.
        request.getRequestDispatcher(
            "/WEB-INF/views/agent/contrats.jsp"
        ).forward(request, response);

    }
}