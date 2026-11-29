package fr.cytech.jeegroupj.servlet.filter;

import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.model.enums.UserType;
import fr.cytech.jeegroupj.service.SessionService;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebFilter(urlPatterns = "/agent/*")
public class AgentAccessFilter implements Filter {
    @Override
    public void doFilter(jakarta.servlet.ServletRequest request, jakarta.servlet.ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) request;
        HttpServletResponse resp = (HttpServletResponse) response;
        User user = SessionService.getUser(req);
        if (user == null || (user.getUserType() != UserType.AGENT && user.getUserType() != UserType.ADMIN)) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        req.getSession().setAttribute("utilisateur", user);
        chain.doFilter(request, response);
    }
}
