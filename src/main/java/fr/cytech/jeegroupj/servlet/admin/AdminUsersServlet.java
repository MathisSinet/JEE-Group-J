package fr.cytech.jeegroupj.servlet.admin;

import fr.cytech.jeegroupj.dao.ContractDAO;
import fr.cytech.jeegroupj.dao.UserDAO;
import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.model.enums.UserType;
import jakarta.persistence.PersistenceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "adminUsersServlet", urlPatterns = "/admin/utilisateurs")
public class AdminUsersServlet extends HttpServlet {
    private final UserDAO users = new UserDAO();
    private final ContractDAO contracts = new ContractDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("adminMessage", req.getSession().getAttribute("adminMessage"));
        req.getSession().removeAttribute("adminMessage");

        req.setAttribute("utilisateurs", users.findAll());
        req.setAttribute("roles", UserType.values());
        req.getRequestDispatcher("/WEB-INF/views/admin/utilisateurs.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String destination = "/admin/utilisateurs";
        try {
            if ("delete".equals(req.getParameter("action"))) deleteUser(req);
            else updateRole(req);
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("adminMessage", e.getMessage());
        }
        resp.sendRedirect(req.getContextPath() + destination);
    }

    private void deleteUser(HttpServletRequest req) {
        long id = Long.parseLong(req.getParameter("userId"));
        User user = users.findById(id);
        if (user == null) throw new IllegalArgumentException("Utilisateur introuvable.");

        Object currentId = req.getSession().getAttribute("userId");
        if (currentId instanceof Long loggedInId && loggedInId == id) {
            throw new IllegalStateException("Vous ne pouvez pas supprimer votre propre compte.");
        }

        boolean hasContracts = contracts.findAll().stream()
            .anyMatch(c -> c.getUser() != null && c.getUser().getId().equals(id));
        if (hasContracts) {
            throw new IllegalStateException("Cet utilisateur possède des contrats et ne peut pas être supprimé.");
        }

        try {
            users.delete(user);
        } catch (PersistenceException e) {
            throw new IllegalStateException("Suppression impossible : cet utilisateur est référencé par d'autres données.");
        }
        req.getSession().setAttribute("adminMessage", "Utilisateur supprimé.");
    }

    private void updateRole(HttpServletRequest req) {
        long id = Long.parseLong(req.getParameter("userId"));
        UserType type = UserType.valueOf(req.getParameter("userType"));
        User user = users.findById(id);
        if (user == null) throw new IllegalArgumentException("Utilisateur introuvable.");
        Object currentId = req.getSession().getAttribute("userId");
        if (currentId instanceof Long loggedInId && loggedInId == id && type != UserType.ADMIN) {
            throw new IllegalStateException("Vous ne pouvez pas retirer votre propre rôle administrateur.");
        }
        user.setUserType(type);
        users.update(user);
        req.getSession().setAttribute("adminMessage", "Rôle mis à jour.");
    }
}
