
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

@WebServlet("/agent/contrats/resilier")
public class AgentContractTerminateServlet extends HttpServlet {

    private final ContractService contractService =
        new ContractService();

    @Override
    protected void doPost(
        HttpServletRequest request,
        HttpServletResponse response)
        throws ServletException, IOException {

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
            Long contractId = Long.parseLong(
                request.getParameter("id"));

            boolean terminated =
                contractService.terminateContract(contractId);

            if (!terminated) {
                response.sendError(404);
                return;
            }

            response.sendRedirect(
                request.getContextPath() + "/agent/contrats");

        } catch (IllegalArgumentException exception) {
            response.sendError(400);

        } catch (IllegalStateException exception) {
            response.sendError(409);
        }
    }
}
