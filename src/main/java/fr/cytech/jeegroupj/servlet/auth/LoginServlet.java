package fr.cytech.jeegroupj.servlet.auth;

import java.io.IOException;
import java.util.Map;

import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.model.enums.UserType;
import fr.cytech.jeegroupj.service.FormException;
import fr.cytech.jeegroupj.service.FormService;
import fr.cytech.jeegroupj.service.SessionService;
import fr.cytech.jeegroupj.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Displays the login JSP for route testing; authentication is not implemented. */
@WebServlet(name = "loginServlet", urlPatterns = "/login")
public class LoginServlet extends HttpServlet {
    private static final String JSP = "/WEB-INF/views/auth/login.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        if (SessionService.exists(request)) {
            User currentUser = UserService.getCurrentUser(request);
            if (currentUser != null && currentUser.getUserType() == UserType.AGENT) {
                response.sendRedirect(request.getContextPath() + "/agent/statistiques");
                return;
            }
            String destination = currentUser != null && currentUser.getUserType() == UserType.ADMIN
                ? "/admin/dashboard" : "/client/dashboard";
            response.sendRedirect(request.getContextPath() + destination);
            return;
        }
        request.getRequestDispatcher(JSP).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {
        Map<String, String> params = FormService.convertParameterMap(req.getParameterMap());

        User user;

        try {
            user = UserService.authenticateUser(params);
        }
        catch (FormException e) {
            req.setAttribute("email", params.getOrDefault("email", ""));
            req.setAttribute("error", e.getAttributeName() == null
                ? e.getMessage()
                : "Veuillez remplir les deux champs.");
            req.getRequestDispatcher(JSP).forward(req, resp);
            return;
        }

        SessionService.create(req, user);
        if (user.getUserType() == UserType.AGENT) {
            resp.sendRedirect(req.getContextPath() + "/agent/statistiques");
            return;
        }
        String destination = user.getUserType() == UserType.ADMIN
            ? "/admin/dashboard" : "/client/dashboard";
        resp.sendRedirect(req.getContextPath() + destination);
    }
}
