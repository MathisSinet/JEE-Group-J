
package fr.cytech.jeegroupj.servlet.client;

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

@WebServlet("/client/contrats")
public class ContractServlet extends HttpServlet {
    private static final String JSP = "/WEB-INF/views/client/contrats.jsp";

    private final ContractService contractService =
        new ContractService();

    @Override
    protected void doGet(
        HttpServletRequest request,
        HttpServletResponse response
    )
        throws ServletException, IOException {

        User user = SessionService.getUser(request);
        assert user != null;

        try {
            request.setAttribute(
                "contracts",
                contractService.getContractsByClientId(
                    user.getId(),
                    request.getParameter("status"))
            );

        } catch (IllegalArgumentException e) {
            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Filtre de statut invalide");
            return;
        }

        request.getRequestDispatcher(JSP).forward(request, response);
    }
}
