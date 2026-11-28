package fr.cytech.jeegroupj.servlet.client;

import fr.cytech.jeegroupj.dto.ClaimDTO;
import fr.cytech.jeegroupj.dto.ContractSummary;
import fr.cytech.jeegroupj.model.Claim;
import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.service.ClaimService;
import fr.cytech.jeegroupj.service.SessionService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "clientClaimDetailServlet", urlPatterns = {"/client/claims/detail", "/client/claim-detail"})
public class ClientClaimDetailServlet extends HttpServlet {
    private static final String JSP = "/WEB-INF/views/client/claim-detail.jsp";

    @Override
    protected void doGet(
        HttpServletRequest request,
        HttpServletResponse response)
        throws ServletException, IOException {

        // Get the current user.
        User user = SessionService.getUser(request);
        assert user != null;

        // Read the claim ID from the URL.
        long claimId;

        try {
            claimId = Long.parseLong(
                request.getParameter("id"));

            if (claimId <= 0) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

        } catch (NumberFormatException exception) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        // Find the claim belonging to the current user.
        Claim claim = ClaimService.getClaimDetail(
            claimId, user.getId());

        if (claim == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // Send the claim information to the JSP.
        request.setAttribute(
            "claim",
            ClaimDTO.fromClaim(claim, claim.getContract())
        );

        // Send contract information and coverages to the JSP.
        request.setAttribute(
            "contract",
            ContractSummary.fromContract(claim.getContract())
        );
        request.setAttribute("coverages", claim.getContract().getCoverages());

        // Display the JSP.
        request.getRequestDispatcher(JSP).forward(request, response);
    }
}
