package fr.cytech.jeegroupj.servlet.agent;

import fr.cytech.jeegroupj.model.Payment;
import fr.cytech.jeegroupj.model.enums.PaymentMethod;
import fr.cytech.jeegroupj.service.ContractService;
import fr.cytech.jeegroupj.service.PaymentService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "agentPaymentServlet", urlPatterns = "/agent/paiements")
public class AgentPaymentServlet extends HttpServlet {
    private static final String JSP = "/WEB-INF/views/agent/paiements.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<Payment> allPayments = PaymentService.allPaymentsWithRelations();
        String q = req.getParameter("q");
        String status = req.getParameter("statut");
        if (q != null && !q.isBlank()) {
            String term = q.toLowerCase();
            allPayments = allPayments
                .stream()
                .filter(p -> (
                    p.getContract().getContractNumber() + " " +
                        p.getContract().getUser().getFirstname() + " " +
                        p.getContract().getUser().getLastname()
                    ).toLowerCase().contains(term)
                )
                .toList();
        }
        if (status != null && !status.isBlank())
            allPayments = allPayments.stream()
                .filter(p -> p.getStatus().name().equals(status))
                .toList();
        req.setAttribute("paiements", allPayments);
        req.setAttribute("contrats", new ContractService().allWithRelations());
        req.setAttribute("modesPaiement", PaymentMethod.values());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // TODO
    }
}
