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

@WebServlet("/agent/contrats/suspendre")
public class AgentContractSuspendServlet extends HttpServlet {

    private final ContractService contractService =
        new ContractService();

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

        try {
            // Read the contract identifier.
            Long contractId = Long.parseLong(
                request.getParameter("id"));

            // Suspend the contract.
            boolean suspended =
                contractService.suspendContract(contractId);

            if (!suspended) {
                response.sendError(404);
                return;
            }

            // Return to the contract list.
            response.sendRedirect(
                request.getContextPath() + "/agent/contrats");

        } catch (NumberFormatException exception) {

            response.sendError(400);

        } catch (IllegalArgumentException exception) {

            response.sendError(400);

        } catch (IllegalStateException exception) {

            response.sendError(
                409, "Contract cannot be suspended");
        }
    }
}

