package fr.cytech.jeegroupj.servlet.agent;

import fr.cytech.jeegroupj.model.enums.ContractStatus;
import fr.cytech.jeegroupj.service.ContractService;
import fr.cytech.jeegroupj.service.CoverageService;
import fr.cytech.jeegroupj.service.InsuranceTypeService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "agentCoveragesServlet", urlPatterns = "/agent/garanties")
public class AgentCoveragesServlet extends HttpServlet {
    private static final String JSP = "/WEB-INF/views/agent/garanties.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("garanties", CoverageService.all());
        req.setAttribute("contrats", new ContractService().allWithRelations());
        req.setAttribute("statutsContrat", ContractStatus.values());
        req.setAttribute("types", InsuranceTypeService.all());
        req.getRequestDispatcher(JSP).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.getWriter().println("Route POST dépréciée");
    }
}
