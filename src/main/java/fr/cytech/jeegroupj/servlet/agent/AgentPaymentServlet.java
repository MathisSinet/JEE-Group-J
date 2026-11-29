package fr.cytech.jeegroupj.servlet.agent;

import fr.cytech.jeegroupj.model.Payment;
import fr.cytech.jeegroupj.model.enums.PaymentMethod;
import fr.cytech.jeegroupj.service.PaymentService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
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

        var session = req.getSession(false);
        if (session != null && session.getAttribute("message") != null) {
            req.setAttribute("message", session.getAttribute("message"));
            session.removeAttribute("message");
        }

        req.setAttribute("paiements", allPayments);
        req.setAttribute("modesPaiement", PaymentMethod.values());
        req.setAttribute("today", LocalDate.now().toString());

        req.getRequestDispatcher(JSP).forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String paymentIdParam = req.getParameter("paymentId");
        String modeParam = req.getParameter("mode");
        String dateParam = req.getParameter("datePaiement");

        if (paymentIdParam == null || paymentIdParam.isBlank()
                || modeParam == null || modeParam.isBlank()
                || dateParam == null || dateParam.isBlank()) {
            req.setAttribute("erreur", "Tous les champs sont obligatoires pour enregistrer un paiement.");
            doGet(req, resp);
            return;
        }

        Long paymentId;
        try {
            paymentId = Long.parseLong(paymentIdParam);
        } catch (NumberFormatException e) {
            req.setAttribute("erreur", "Identifiant de paiement invalide.");
            doGet(req, resp);
            return;
        }

        PaymentMethod method;
        try {
            method = PaymentMethod.valueOf(modeParam);
        } catch (IllegalArgumentException e) {
            req.setAttribute("erreur", "Méthode de paiement invalide.");
            doGet(req, resp);
            return;
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateParam);
        } catch (DateTimeParseException e) {
            req.setAttribute("erreur", "Format de date invalide.");
            doGet(req, resp);
            return;
        }

        if (date.isAfter(LocalDate.now())) {
            req.setAttribute("erreur", "La date de paiement ne peut pas être dans le futur.");
            doGet(req, resp);
            return;
        }

        try {
            PaymentService.recordPayment(paymentId, date, method);
            var session = req.getSession();
            session.setAttribute("message", "Le paiement a été enregistré avec succès.");
            resp.sendRedirect(req.getContextPath() + "/agent/paiements");
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.setAttribute("erreur", e.getMessage() != null ? e.getMessage() : "Impossible d'enregistrer le paiement.");
            doGet(req, resp);
        } catch (Exception e) {
            req.setAttribute("erreur", "Une erreur est survenue lors de l'enregistrement du paiement.");
            doGet(req, resp);
        }
    }
}

