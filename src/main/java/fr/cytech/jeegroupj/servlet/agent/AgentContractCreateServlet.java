package fr.cytech.jeegroupj.servlet.agent;

import fr.cytech.jeegroupj.dao.UserDAO;
import fr.cytech.jeegroupj.dao.InsuranceTypeDAO;
import fr.cytech.jeegroupj.dao.CoverageDAO;
import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.model.enums.UserType;
import fr.cytech.jeegroupj.service.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import java.io.IOException;

@WebServlet("/agent/contrats/nouveau")
public class AgentContractCreateServlet extends HttpServlet {
    private static final String JSP = "/WEB-INF/views/agent/contrat-form.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {

        // Retrieve the data required by the form.
        request.setAttribute("clients", UserService.allOfRole(UserType.CLIENT));
        request.setAttribute("types", InsuranceTypeService.all());
        request.setAttribute( "coverages", CoverageService.all());
        // Display the form.
        request.getRequestDispatcher(JSP).forward(request, response);
    }


    @Override
    protected void doPost(
        HttpServletRequest request,
        HttpServletResponse response)
        throws ServletException, IOException {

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
            new ContractService().createContract(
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
        } catch (Exception e) {
            request.setAttribute(
                "erreur",
                "Impossible de créer le contrat : "
                    + e.getMessage());

            // Display the form again with the error.
            doGet(request, response);
        }
    }
}

