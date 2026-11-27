package fr.cytech.jeegroupj.servlet.client;

import fr.cytech.jeegroupj.dto.ClaimDTO;
import fr.cytech.jeegroupj.service.ClaimService;
import fr.cytech.jeegroupj.service.SessionService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "clientClaimServlet", urlPatterns = "/client/claims")
public class ClientClaimServlet extends HttpServlet {
    private static final String JSP = "/WEB-INF/views/client/claims.jsp";

    private void setRequestAttributes(HttpServletRequest req, long userId) {
        List<ClaimDTO> claims = ClaimService.getByUserIdWithContracts(userId);
        System.out.println(claims.size());
        req.setAttribute("claims", claims);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long userId = SessionService.getUserId(req);
        assert userId != null;
        setRequestAttributes(req, userId);
        req.getRequestDispatcher(JSP).forward(req, resp);
    }
}
