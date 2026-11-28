package fr.cytech.jeegroupj.servlet.agent;

import fr.cytech.jeegroupj.dao.UserDAO;
import fr.cytech.jeegroupj.dao.InsuranceTypeDAO;
import fr.cytech.jeegroupj.dao.CoverageDAO;
import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.model.enums.UserType;
import fr.cytech.jeegroupj.service.SessionService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import fr.cytech.jeegroupj.service.ContractService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import java.io.IOException;

@WebServlet("/agent/contrats/nouveau")
public class AgentContractCreateServlet extends HttpServlet {

    private final UserDAO userDAO = new UserDAO();
    private final InsuranceTypeDAO insuranceTypeDAO =
        new InsuranceTypeDAO();
    private final CoverageDAO coverageDAO = new CoverageDAO();
    private final ContractService contractService =
        new ContractService();

    @Override
    protected void doGet(
        HttpServletRequest request,
        HttpServletResponse response)
        throws ServletException, IOException {

        // Check the current user.
        User user = SessionService.getUser(request);

        if (user == null) {
            response.sendRedirect(
                request.getContextPath() + "/login");
            return;
        }

        if (user.getUserType() != UserType.AGENT) {
            response.sendError(403);
            return;
        }

        // Retrieve the data required by the form.
        request.setAttribute(
            "clients",
            userDAO.findByType(UserType.CLIENT));

        request.setAttribute(
            "types",
            insuranceTypeDAO.findAll());

        request.setAttribute(
            "coverages",
            coverageDAO.findAll());

        // Display the form.
        request.getRequestDispatcher(
            "/WEB-INF/views/agent/contrat-form.jsp"
        ).forward(request, response);
    }


    @Override
    protected void doPost(
        HttpServletRequest request,
        HttpServletResponse response)
        throws ServletException, IOException {

        // Check authentication and permissions.
        User user = SessionService.getUser(request);

        if (user == null) {
            response.sendRedirect(
                request.getContextPath() + "/login");
            return;
        }

        if (user.getUserType() != UserType.AGENT) {
            response.sendError(403);
            return;
        }

        try {
            // Read form parameters.
            String number = request.getParameter("contractNumber");
            String client = request.getParameter("clientId");
            String type = request.getParameter("typeId");
            String start = request.getParameter("startDate");
            String end = request.getParameter("endDate");
            String amount = request.getParameter("premium");

            if (number == null || number.isBlank()
                || client == null || client.isBlank()
                || type == null || type.isBlank()
                || start == null || start.isBlank()
                || end == null || end.isBlank()
                || amount == null || amount.isBlank()) {
                throw new IllegalArgumentException(
                    "All required fields must be filled");
            }

            // Convert form values.
            Long contractNumber = Long.parseLong(number);
            Long clientId = Long.parseLong(client);
            Long typeId = Long.parseLong(type);

            LocalDate startDate = LocalDate.parse(start);
            LocalDate endDate = LocalDate.parse(end);

            BigDecimal premium =
                new BigDecimal(amount.replace(',', '.'));

            String[] coverageIds =
                request.getParameterValues("coverageIds");
            // Save the new contract.
            contractService.createContract(
                contractNumber,
                clientId,
                typeId,
                startDate,
                endDate,
                premium,
                coverageIds
            );
            // Return to the contract list.
            response.sendRedirect(
                request.getContextPath() + "/agent/contrats");
        } catch (IllegalArgumentException
                 | DateTimeParseException exception) {
            request.setAttribute(
                "erreur",
                "Impossible de créer le contrat : "
                    + exception.getMessage());

            // Display the form again with the error.
            doGet(request, response);
        }
    }


}

