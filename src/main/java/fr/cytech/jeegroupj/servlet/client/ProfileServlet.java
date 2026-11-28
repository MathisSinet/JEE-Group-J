package fr.cytech.jeegroupj.servlet.client;

import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.service.FormException;
import fr.cytech.jeegroupj.service.FormService;
import fr.cytech.jeegroupj.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Map;

@WebServlet(name = "profileServlet", urlPatterns = {
    "/client/profile",
    "/client/profile/passwordEdit"
})
public class ProfileServlet extends HttpServlet {
    private static final String JSP = "/WEB-INF/views/client/profile.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        User user = UserService.getCurrentUser(req);
        req.getSession().setAttribute("utilisateur", user);
        req.setAttribute("client", user);
        req.getRequestDispatcher(JSP).forward(req, resp);
    }

    private void doProfileUpdate(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {
        User user = UserService.getCurrentUser(req);
        assert user != null;
        Map<String, String> params = FormService.convertParameterMap(req.getParameterMap());

        try {
            user = UserService.updateUserInfo(user, params);
            req.setAttribute("message", "Profil mis à jour avec succès");
        }
        catch (FormException e) {
            req.setAttribute("form", params);
            req.setAttribute("errors", e.getErrorMap());
        }

        req.getSession().setAttribute("utilisateur", user);
        req.setAttribute("client", user);
        req.getRequestDispatcher(JSP).forward(req, resp);
    }

    private void doPasswordUpdate(HttpServletRequest req, HttpServletResponse resp)
        throws ServletException, IOException {
        User user = UserService.getCurrentUser(req);
        assert user != null;
        Map<String, String> params = FormService.convertParameterMap(req.getParameterMap());

        try {
            user = UserService.updateUserPassword(user, params);
            req.setAttribute("message", "Mot de passe mis à jour avec succès");
        }
        catch (FormException e) {
            req.setAttribute("errorsPassword", e.getErrorMap());
        }

        req.getSession().setAttribute("utilisateur", user);
        req.setAttribute("client", user);
        req.getRequestDispatcher(JSP).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if (path.endsWith("passwordEdit")) {
            doPasswordUpdate(req, resp);
        }
        else {
            doProfileUpdate(req, resp);
        }
    }
}
