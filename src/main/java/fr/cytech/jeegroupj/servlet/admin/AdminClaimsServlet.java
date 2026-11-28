package fr.cytech.jeegroupj.servlet.admin;

import fr.cytech.jeegroupj.dao.ClaimDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "adminClaimsServlet", urlPatterns = "/admin/sinistres")
public class AdminClaimsServlet extends HttpServlet {
    private final ClaimDAO claims = new ClaimDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("adminMessage", req.getSession().getAttribute("adminMessage"));
        req.getSession().removeAttribute("adminMessage");

        req.setAttribute("sinistres", claims.findAllWithRelations());
        req.getRequestDispatcher("/WEB-INF/views/admin/sinistres.jsp").forward(req, resp);
    }
}
