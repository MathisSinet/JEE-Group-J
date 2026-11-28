package fr.cytech.jeegroupj.servlet.agent;

import fr.cytech.jeegroupj.dao.CoverageDAO;
import fr.cytech.jeegroupj.dao.InsuranceTypeDAO;
import fr.cytech.jeegroupj.dao.UserDAO;
import fr.cytech.jeegroupj.model.Contract;
import fr.cytech.jeegroupj.model.Coverage;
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
import java.util.Set;
import java.util.stream.Collectors;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;import fr.cytech.jeegroupj.model.enums.ContractStatus;

@WebServlet("/agent/contrats/modifier")
public class AgentContractEditServlet extends HttpServlet {

    private final ContractService contractService =
        new ContractService();

    private final UserDAO userDAO = new UserDAO();
    private final InsuranceTypeDAO insuranceTypeDAO =
        new InsuranceTypeDAO();
    private final CoverageDAO coverageDAO = new CoverageDAO();

    @Override
    protected void doGet(
        HttpServletRequest request,
        HttpServletResponse response)
        throws ServletException, IOException {

        // Check authentication.
        User user = SessionService.getUser(request);

        if (user == null) {
            response.sendRedirect(
                request.getContextPath() + "/login");
            return;
        }

        // Check agent role.
        if (user.getUserType() != UserType.AGENT) {
            response.sendError(403);
            return;
        }

        // Read contract ID.
        Long contractId;

        try {
            contractId = Long.parseLong(
                request.getParameter("id"));
        } catch (NumberFormatException exception) {
            response.sendError(400);
            return;
        }

        // Retrieve the contract.
        Contract contract =
            contractService.getContractForEdit(contractId);

        if (contract == null) {
            response.sendError(404);
            return;
        }

        if (contract.getStatus() == ContractStatus.TERMINATED) {
            response.sendError(
                409, "Terminated contracts cannot be modified");
            return;
        }

        // Retrieve the selected coverage IDs.
        Set<Long> selectedCoverageIds =
            contract.getCoverages()
                .stream()
                .map(Coverage::getId)
                .collect(Collectors.toSet());

        // Send data to the JSP.
        request.setAttribute("contrat", contract);

        request.setAttribute(
            "clients",
            userDAO.findByType(UserType.CLIENT));

        request.setAttribute(
            "types",
            insuranceTypeDAO.findAll());

        request.setAttribute(
            "coverages",
            coverageDAO.findAll());

        request.setAttribute(
            "selectedCoverageIds",
            selectedCoverageIds);

        // Display the edit form.
        request.getRequestDispatcher(
            "/WEB-INF/views/agent/contrat-form.jsp"
        ).forward(request, response);
    }


    @Override
    protected void doPost(
        HttpServletRequest request,
        HttpServletResponse response)
        throws ServletException, IOException {

        // Check authentication.
        User user = SessionService.getUser(request);

        if (user == null) {
            response.sendRedirect(
                request.getContextPath() + "/login");
            return;
        }

        // Check agent role.
        if (user.getUserType() != UserType.AGENT) {
            response.sendError(403);
            return;
        }

        // Read the contract identifier.
        Long contractId;

        try {
            contractId = Long.parseLong(
                request.getParameter("id"));
        } catch (NumberFormatException exception) {
            response.sendError(400);
            return;
        }

        if (contractId <= 0) {
            response.sendError(400);
            return;
        }

        try {
            // Read form parameters.
            String client = request.getParameter("clientId");
            String type = request.getParameter("typeId");
            String start = request.getParameter("startDate");
            String end = request.getParameter("endDate");
            String amount = request.getParameter("premium");

            if (client == null || client.isBlank()
                || type == null || type.isBlank()
                || start == null || start.isBlank()
                || end == null || end.isBlank()
                || amount == null || amount.isBlank()) {
                throw new IllegalArgumentException(
                    "All required fields must be filled");
            }

            // Convert values.
            Long clientId = Long.parseLong(client);
            Long typeId = Long.parseLong(type);

            LocalDate startDate = LocalDate.parse(start);
            LocalDate endDate = LocalDate.parse(end);

            BigDecimal premium =
                new BigDecimal(amount.replace(',', '.'));

            String[] coverageIds =
                request.getParameterValues("coverageIds");

            // Update the existing contract.
            boolean updated = contractService.updateContract(
                contractId,
                clientId,
                typeId,
                startDate,
                endDate,
                premium,
                coverageIds
            );

            if (!updated) {
                response.sendError(404);
                return;
            }

            // Return to the contract list.
            response.sendRedirect(
                request.getContextPath() + "/agent/contrats");

        } catch (IllegalArgumentException | DateTimeParseException exception) {

            request.setAttribute(
                "erreur",
                "Impossible de modifier le contrat : "
                    + exception.getMessage());

            // Display the edit form again.
            doGet(request, response);
        }
        catch (IllegalStateException exception) {
            response.sendError(409, "Terminated contracts cannot be modified");
        }
    }

}

