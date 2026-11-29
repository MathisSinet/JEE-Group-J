package fr.cytech.jeegroupj.servlet.admin;

import fr.cytech.jeegroupj.model.enums.UserType;
import fr.cytech.jeegroupj.service.FormException;
import fr.cytech.jeegroupj.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "adminUsersServlet", urlPatterns = "/admin/utilisateurs")
public class AdminUsersServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("adminMessage", req.getSession().getAttribute("adminMessage"));
        req.getSession().removeAttribute("adminMessage");

        req.setAttribute("utilisateurs", UserService.allUsers());
        req.setAttribute("roles", UserType.values());
        req.getRequestDispatcher("/WEB-INF/views/admin/utilisateurs.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String destination = "/admin/utilisateurs";
        try {
            if ("delete".equals(req.getParameter("action"))) UserService.deleteUser(req);
            else UserService.updateUserRole(req);
        } catch (FormException e) {
            req.getSession().setAttribute("adminMessage", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + destination);
    }
}
