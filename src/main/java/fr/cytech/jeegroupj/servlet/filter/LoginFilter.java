package fr.cytech.jeegroupj.servlet.filter;

import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.service.SessionService;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebFilter(urlPatterns = {
    "/logout",
    "/client/*",
    "/agent/*",
    "/admin/*"
})
public class LoginFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        User user = SessionService.getUser(req);
        if (user == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        req.getSession().setAttribute("utilisateur", user);
        chain.doFilter(request, response);
    }
}
