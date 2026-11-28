
package fr.cytech.jeegroupj.servlet.agent;

import fr.cytech.jeegroupj.model.Contract;
import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.model.enums.ContractStatus;
import fr.cytech.jeegroupj.model.enums.UserType;
import fr.cytech.jeegroupj.service.ContractService;
import fr.cytech.jeegroupj.service.SessionService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

@WebServlet("/agent/contrats/renouveler")
public class AgentContractRenewServlet extends HttpServlet {

    private final ContractService contractService =
        new ContractService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
        throws ServletException, IOException {

        User user = SessionService.getUser(request);

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (user.getUserType() != UserType.AGENT) {
            response.sendError(403);
            return;
        }

        try {
            Long contractId =
                Long.parseLong(request.getParameter("id"));

            if (contractId <= 0) {
                response.sendError(400);
                return;
            }

            Contract contract =
                contractService.getContractForEdit(contractId);

            if (contract == null) {
                response.sendError(404);
                return;
            }

            if (contract.getStatus() != ContractStatus.EXPIRED) {
                response.sendError(409);
                return;
            }

            request.setAttribute("contrat", contract);

            LocalDate minimumDate = contract.getEndDate().isAfter(LocalDate.now())
                ? contract.getEndDate().plusDays(1)
                : LocalDate.now().plusDays(1);

            request.setAttribute("minimumDate", minimumDate);

            request.getRequestDispatcher(
                "/WEB-INF/views/agent/contrat-renouvellement.jsp"
            ).forward(request, response);

        } catch (NumberFormatException exception) {
            response.sendError(400);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
        throws ServletException, IOException {

        User user = SessionService.getUser(request);

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        if (user.getUserType() != UserType.AGENT) {
            response.sendError(403);
            return;
        }

        try {
            Long contractId =
                Long.parseLong(request.getParameter("id"));

            String date = request.getParameter("newEndDate");

            if (date == null || date.isBlank()) {
                response.sendError(400);
                return;
            }

            LocalDate newEndDate = LocalDate.parse(date);

            boolean renewed = contractService.renewContract(
                contractId, newEndDate);

            if (!renewed) {
                response.sendError(404);
                return;
            }

            response.sendRedirect(
                request.getContextPath() + "/agent/contrats");

        } catch (IllegalArgumentException exception) {
            response.sendError(400);

        } catch (DateTimeParseException exception) {
            response.sendError(400);

        } catch (IllegalStateException exception) {
            response.sendError(409);
        }
    }
}
