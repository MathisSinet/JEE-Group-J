
package fr.cytech.jeegroupj.servlet.client;

import fr.cytech.jeegroupj.dto.ContractSummary;
import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.model.enums.UserType;
import fr.cytech.jeegroupj.service.ContractService;
import fr.cytech.jeegroupj.service.SessionService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import fr.cytech.jeegroupj.model.Contract;

import java.io.IOException;

@WebServlet("/client/contrats/detail")
public class ContractDetailServlet extends HttpServlet {
    private static final String JSP = "/WEB-INF/views/client/contrat-detail.jsp";

    private final ContractService contractService =
        new ContractService();

    @Override
    protected void doGet(
        HttpServletRequest request,
        HttpServletResponse response)
        throws ServletException, IOException {

        // Get the current user.
        User user = SessionService.getUser(request);
        assert user != null;

        // Read the contract ID from the URL.
        long contractId;

        try {
            contractId = Long.parseLong(
                request.getParameter("id"));

            if (contractId <= 0) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

        } catch (NumberFormatException exception) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        // Find the contract belonging to the current user.
        Contract contract = contractService.getContractDetail(
            contractId, user.getId());

        if (contract == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // Send the contract information to the JSP.
        request.setAttribute(
            "contract",
            ContractSummary.fromContract(contract)
        );

        // Send related data to the JSP.
        request.setAttribute("coverages", contract.getCoverages());
        request.setAttribute("payments", contract.getPayments());
        request.setAttribute("claims", contract.getClaims());

        // Display the JSP.
        request.getRequestDispatcher(JSP).forward(request, response);
    }
}
