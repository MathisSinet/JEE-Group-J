
package fr.cytech.jeegroupj.controller;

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

import java.io.IOException;
import java.util.Collections;

@WebServlet("/client/contrats/detail")
public class ContractDetailServlet extends HttpServlet {

    private final ContractService contractService =
        new ContractService();

    @Override
    protected void doGet(
        HttpServletRequest request,
        HttpServletResponse response)
        throws ServletException, IOException {

        // Get the current user.
        User user = SessionService.getUser(request);

        // Check authentication.
        if (user == null) {
            response.sendRedirect(
                request.getContextPath() + "/login");
            return;
        }

        // Only clients can access this page.
        if (user.getUserType() != UserType.CLIENT) {
            response.sendError(403);
            return;
        }

        // Read the contract ID from the URL.
        Long contractId;

        try {
            contractId = Long.parseLong(
                request.getParameter("id"));

            if (contractId <= 0) {
                response.sendError(400);
                return;
            }

        } catch (NumberFormatException exception) {
            response.sendError(400);
            return;
        }

        // Find the contract belonging to this user.
        ContractSummary contract =
            contractService.getContractDetail(
                contractId, user.getId());

        if (contract == null) {
            response.sendError(404);
            return;
        }

        // Send data to the JSP.
        request.setAttribute("contract", contract);

        System.out.println(contract.getPayment().size());
        // Related data will be implemented later.
        request.setAttribute(
            "payments", contract.getPayment());
        request.setAttribute(
            "claims", contract.getClaims());

        // Display the JSP.
        request.getRequestDispatcher(
            "/WEB-INF/views/client/contrat-detail.jsp"
        ).forward(request, response);
    }
}
