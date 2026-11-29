package fr.cytech.jeegroupj.servlet.agent;

import fr.cytech.jeegroupj.model.Contract;
import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.model.enums.ContractStatus;
import fr.cytech.jeegroupj.model.enums.UserType;
import fr.cytech.jeegroupj.service.ContractService;
import fr.cytech.jeegroupj.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "agentClientConsultationServlet", urlPatterns = "/agent/clients")
public class AgentClientConsultationServlet extends HttpServlet {
    private static final String JSP = "/WEB-INF/views/agent/clients.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<User> result = UserService.allOfRole(UserType.CLIENT);
        List<Contract> clientContracts = new ContractService().allWithRelations();
        String q = req.getParameter("q");
        if (q != null && !q.isBlank()) {
            String term = q.toLowerCase();
            result = result.stream().filter(u -> (u.getFirstname() + " " + u.getLastname() + " " + u.getEmail()).toLowerCase().contains(term)).toList();
        }
        req.setAttribute("clients", result.stream().map(u -> java.util.Map.of(
            "id", u.getId(), "firstname", u.getFirstname(), "lastname", u.getLastname(), "email", u.getEmail(),
            "activeContracts", clientContracts.stream().filter(c -> c.getUser().getId().equals(u.getId()) && c.getStatus() == ContractStatus.ACTIVE).count()
        )).toList());
        req.getRequestDispatcher(JSP).forward(req, resp);
    }
}
