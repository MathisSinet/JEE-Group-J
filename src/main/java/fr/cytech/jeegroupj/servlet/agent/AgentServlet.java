package fr.cytech.jeegroupj.servlet.agent;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import fr.cytech.jeegroupj.dao.ClaimDAO;
import fr.cytech.jeegroupj.dao.ClaimTypeDAO;
import fr.cytech.jeegroupj.dao.ClaimCommentDAO;
import fr.cytech.jeegroupj.dao.ContractDAO;
import fr.cytech.jeegroupj.dao.CoverageDAO;
import fr.cytech.jeegroupj.dao.InsuranceTypeDAO;
import fr.cytech.jeegroupj.dao.PaymentDAO;
import fr.cytech.jeegroupj.dao.UserDAO;
import fr.cytech.jeegroupj.model.Claim;
import fr.cytech.jeegroupj.model.ClaimType;
import fr.cytech.jeegroupj.model.ClaimComment;
import fr.cytech.jeegroupj.model.Contract;
import fr.cytech.jeegroupj.model.Coverage;
import fr.cytech.jeegroupj.model.InsuranceType;
import fr.cytech.jeegroupj.model.Payment;
import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.model.enums.ClaimStatus;
import fr.cytech.jeegroupj.model.enums.ContractStatus;
import fr.cytech.jeegroupj.model.enums.PaymentMethod;
import fr.cytech.jeegroupj.model.enums.PaymentStatus;
import fr.cytech.jeegroupj.model.enums.UserType;
import fr.cytech.jeegroupj.service.SessionService;
import fr.cytech.jeegroupj.service.ContractService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Database backed routes for the agent area. */
@WebServlet(name = "agentServlet", urlPatterns = "/agent/*")
public class AgentServlet extends HttpServlet {
    private final ContractDAO contracts = new ContractDAO();
    private final ClaimDAO claims = new ClaimDAO();
    private final ClaimTypeDAO claimTypes = new ClaimTypeDAO();
    private final ClaimCommentDAO comments = new ClaimCommentDAO();
    private final PaymentDAO payments = new PaymentDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        String path = request.getPathInfo();
        if (path == null || path.equals("/")) path = "/statistiques";
        String view;
        try {
            switch (path) {
                case "/sinistres", "/sinistres/traitement" -> {
                    List<Claim> all = claims.findAllWithRelations();
                    if (path.equals("/sinistres")) {
                        String q = request.getParameter("q");
                        String status = request.getParameter("statut");
                        String type = request.getParameter("type");
                        if (q != null && !q.isBlank()) {
                            String term = q.toLowerCase();
                            all = all.stream().filter(c -> (c.getId() + " " + c.getContract().getContractNumber() + " " + c.getContract().getUser().getFirstname() + " " + c.getContract().getUser().getLastname()).toLowerCase().contains(term)).toList();
                        }
                        if (status != null && !status.isBlank())
                            all = all.stream().filter(c -> c.getStatus().name().equals(status)).toList();
                        if (type != null && !type.isBlank())
                            all = all.stream().filter(c -> c.getClaimType().getId().toString().equals(type)).toList();
                        request.setAttribute("sinistres", all);
                        request.setAttribute("typesSinistre", claimTypes.findAll());
                        request.setAttribute("statutsSinistre", ClaimStatus.values());
                        view = "sinistres.jsp";
                    } else {
                        Claim claim = claims.findAllWithRelations().stream().filter(c -> c.getId().equals(parseId(request.getParameter("id")))).findFirst().orElse(null);
                        if (claim == null) {
                            response.sendError(404);
                            return;
                        }
                        request.setAttribute("sinistre", claim);
                        request.setAttribute("statutsSinistre", ClaimStatus.values());
                        request.setAttribute("commentaires", comments.findByClaimId(claim.getId()));
                        view = "sinistre-traitement.jsp";
                    }
                }
                case "/paiements" -> {
                    List<Payment> all = payments.findAllWithRelations();
                    String q = request.getParameter("q");
                    String status = request.getParameter("statut");
                    if (q != null && !q.isBlank()) {
                        String term = q.toLowerCase();
                        all = all.stream().filter(p -> (p.getContract().getContractNumber() + " " + p.getContract().getUser().getFirstname() + " " + p.getContract().getUser().getLastname()).toLowerCase().contains(term)).toList();
                    }
                    if (status != null && !status.isBlank()) all = all.stream().filter(p -> p.getStatus().name().equals(status)).toList();
                    request.setAttribute("paiements", all);
                    request.setAttribute("contrats", contracts.findAllWithRelations());
                    request.setAttribute("modesPaiement", PaymentMethod.values());
                    view = "paiements.jsp";
                }
                default -> { response.sendError(HttpServletResponse.SC_NOT_FOUND); return; }
            }
        } catch (RuntimeException e) {
            throw new ServletException("Impossible de charger les données agent depuis la base", e);
        }
        request.getRequestDispatcher("/WEB-INF/views/agent/" + view).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws IOException, ServletException {
        String path = request.getPathInfo();
        try {
            switch (path == null ? "" : path) {
                case "/sinistres/traitement" -> updateClaim(request);
                case "/paiements" -> createPayment(request);
                case "/sinistres/commentaire" -> createComment(request);
                default -> { response.sendError(404); return; }
            }
        } catch (RuntimeException e) {
            request.setAttribute("erreur", "Les données saisies sont invalides ou l'opération a échoué.");
            if ("/sinistres/commentaire".equals(path)) {
                response.sendRedirect(request.getContextPath() + "/agent/sinistres/traitement?id=" + request.getParameter("id"));
                return;
            }
            doGet(request, response);
            return;
        }
        String destination = path.startsWith("/contrats/") ? "/contrats"
            : "/sinistres/traitement".equals(path) || "/sinistres/commentaire".equals(path)
                ? "/sinistres/traitement?id=" + request.getParameter("id")
            : path.startsWith("/sinistres/") ? "/sinistres"
            : path.startsWith("/garanties") ? "/garanties" : "/paiements";
        response.sendRedirect(request.getContextPath() + "/agent" + destination);
    }

    private void updateClaim(HttpServletRequest req) {
        Claim claim = claims.findById(parseId(req.getParameter("id")));
        if (claim == null) throw new IllegalArgumentException();
        claim.setStatus(ClaimStatus.valueOf(req.getParameter("statut")));
        claims.update(claim);
    }

    private void createComment(HttpServletRequest req) {
        Claim claim = claims.findById(parseId(req.getParameter("id")));
        Long authorId = SessionService.getUserId(req);
        String content = req.getParameter("commentaire");
        if (claim == null || authorId == null || content == null || content.isBlank()) throw new IllegalArgumentException();
        comments.create(content.trim(), claim.getId(), authorId);
    }

    private void createPayment(HttpServletRequest req) {
        LocalDate date = LocalDate.parse(req.getParameter("datePaiement"));
        payments.create(new BigDecimal(req.getParameter("montant")), date,
            PaymentMethod.valueOf(req.getParameter("mode")), parseId(req.getParameter("contratId")));
    }

    private Long parseId(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException();
        return Long.valueOf(value);
    }
}
