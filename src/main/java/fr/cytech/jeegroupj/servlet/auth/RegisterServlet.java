package fr.cytech.jeegroupj.servlet.auth;

import java.io.IOException;
import java.util.Map;

import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.service.FormException;
import fr.cytech.jeegroupj.service.FormService;
import fr.cytech.jeegroupj.service.SessionService;
import fr.cytech.jeegroupj.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Displays the registration JSP for route testing; account creation is not implemented. */
@WebServlet(name = "registerServlet", urlPatterns = "/register")
public class RegisterServlet extends HttpServlet {
    private static final String JSP = "/WEB-INF/views/auth/register.jsp";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        if (SessionService.exists(request)) {
            response.sendRedirect("/client/dashboard");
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
            user = UserService.registerUser(params);
        }
        catch (FormException e) {
            req.setAttribute("form", params);
            req.setAttribute("erreurs", e.getErrorMap());
            req.getRequestDispatcher(JSP).forward(req, resp);
            return;
        }

        SessionService.create(req, user.getId());
        resp.sendRedirect(req.getContextPath() + "/client/dashboard");
    }
}

