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
    private final UserDAO users = new UserDAO();
    private final ContractDAO contracts = new ContractDAO();
    private final ClaimDAO claims = new ClaimDAO();
    private final ClaimTypeDAO claimTypes = new ClaimTypeDAO();
    private final ClaimCommentDAO comments = new ClaimCommentDAO();
    private final PaymentDAO payments = new PaymentDAO();
    private final CoverageDAO coverages = new CoverageDAO();
    private final InsuranceTypeDAO insuranceTypes = new InsuranceTypeDAO();
    private final ContractService contractService = new ContractService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        String path = request.getPathInfo();
        if (path == null || path.equals("/")) path = "/statistiques";
        String view;
        try {
            switch (path) {
                case "/clients" -> {
                    List<User> result = users.findByType(UserType.CLIENT);
                    List<Contract> clientContracts = contracts.findAllWithRelations();
                    String q = request.getParameter("q");
                    if (q != null && !q.isBlank()) {
                        String term = q.toLowerCase();
                        result = result.stream().filter(u -> (u.getFirstname() + " " + u.getLastname() + " " + u.getEmail()).toLowerCase().contains(term)).toList();
                    }
                    request.setAttribute("clients", result.stream().map(u -> java.util.Map.of(
                        "id", u.getId(), "firstname", u.getFirstname(), "lastname", u.getLastname(), "email", u.getEmail(),
                        "activeContracts", clientContracts.stream().filter(c -> c.getUser().getId().equals(u.getId()) && c.getStatus() == ContractStatus.ACTIVE).count()
                    )).toList());
                    view = "clients.jsp";
                }
                case "/contrats", "/contrats/nouveau", "/contrats/modifier" -> {
                    List<Contract> all = contracts.findAllWithRelations();
                    if (path.equals("/contrats")) {
                        String q = request.getParameter("q");
                        String status = request.getParameter("statut");
                        String type = request.getParameter("type");
                        if (q != null && !q.isBlank()) {
                            String term = q.toLowerCase();
                            all = all.stream().filter(c -> (c.getContractNumber() + " " + c.getUser().getFirstname() + " " + c.getUser().getLastname()).toLowerCase().contains(term)).toList();
                        }
                        if (status != null && !status.isBlank()) all = all.stream().filter(c -> c.getStatus().name().equals(status)).toList();
                        if (type != null && !type.isBlank()) all = all.stream().filter(c -> c.getInsuranceType().getId().toString().equals(type)).toList();
                        request.setAttribute("contrats", all);
                        view = "contrats.jsp";
                    } else {
                        request.setAttribute("clients", users.findByType(UserType.CLIENT));
                        request.setAttribute("types", insuranceTypes.findAll());
                        request.setAttribute("garanties", coverages.findAll());
                        request.setAttribute("statuts", ContractStatus.values());
                        if (path.endsWith("modifier")) {
                            Contract contrat = contracts.findByIdWithCoverages(parseId(request.getParameter("id")));
                            if (contrat == null) { response.sendError(404); return; }
                            request.setAttribute("contrat", contrat);
                        }
                        view = "contrat-form.jsp";
                    }
                }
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
                        if (status != null && !status.isBlank()) all = all.stream().filter(c -> c.getStatus().name().equals(status)).toList();
                        if (type != null && !type.isBlank()) all = all.stream().filter(c -> c.getClaimType().getId().toString().equals(type)).toList();
                        request.setAttribute("sinistres", all);
                        request.setAttribute("typesSinistre", claimTypes.findAll());
                        request.setAttribute("statutsSinistre", ClaimStatus.values());
                        view = "sinistres.jsp";
                    } else {
                        Claim claim = claims.findAllWithRelations().stream().filter(c -> c.getId().equals(parseId(request.getParameter("id")))).findFirst().orElse(null);
                        if (claim == null) { response.sendError(404); return; }
                        request.setAttribute("sinistre", claim);
                        request.setAttribute("statutsSinistre", ClaimStatus.values());
                        request.setAttribute("commentaires", comments.findByClaimId(claim.getId()));
                        view = "sinistre-traitement.jsp";
                    }
                }
                case "/garanties" -> {
                    request.setAttribute("garanties", coverages.findAll());
                    request.setAttribute("contrats", contracts.findAllWithRelations());
                    request.setAttribute("statutsContrat", ContractStatus.values());
                    request.setAttribute("types", insuranceTypes.findAll());
                    view = "garanties.jsp";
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
                case "/statistiques" -> {
                    setStatistics(request);
                    view = "statistiques.jsp";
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
                case "/contrats/nouveau" -> saveContract(request, false);
                case "/contrats/modifier" -> saveContract(request, true);
                case "/sinistres/traitement" -> updateClaim(request);
                case "/paiements" -> createPayment(request);
                case "/garanties" -> createCoverage(request);
                case "/garanties/associer" -> associateCoverage(request);
                case "/sinistres/commentaire" -> createComment(request);
                default -> { response.sendError(404); return; }
            }
        } catch (RuntimeException e) {
            request.setAttribute("erreur", "Les données saisies sont invalides ou l'opération a échoué.");
            if ("/sinistres/commentaire".equals(path)) {
                response.sendRedirect(request.getContextPath() + "/agent/sinistres/traitement?id=" + request.getParameter("id"));
                return;
            }
            if ("/garanties/associer".equals(path)) {
                response.sendRedirect(request.getContextPath() + "/agent/garanties");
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

    private void saveContract(HttpServletRequest req, boolean edit) {
        Contract contract = edit ? contracts.findByIdWithCoverages(parseId(req.getParameter("id"))) : null;
        User client = users.findById(parseId(req.getParameter("clientId")));
        InsuranceType type = insuranceTypes.findById(parseId(req.getParameter("typeId")));
        if (client == null || client.getUserType() != UserType.CLIENT || type == null) throw new IllegalArgumentException();
        if (!edit) {
            contractService.createContract(contracts.nextContractNumber(), client.getId(), type.getId(),
                LocalDate.parse(req.getParameter("startDate")), LocalDate.parse(req.getParameter("endDate")),
                new BigDecimal(req.getParameter("premium")), req.getParameterValues("garantieIds"));
            return;
        }
        else {
            contract.setUser(client); contract.setInsuranceType(type);
            contract.setStartDate(LocalDate.parse(req.getParameter("startDate")));
            contract.setEndDate(LocalDate.parse(req.getParameter("endDate")));
            contract.setPremium(new BigDecimal(req.getParameter("premium")));
            String status = req.getParameter("status");
            if (status != null) contract.setStatus(ContractStatus.valueOf(status));
        }
        Set<Coverage> selected = req.getParameterValues("garantieIds") == null ? Set.of()
            : java.util.Arrays.stream(req.getParameterValues("garantieIds")).map(this::parseId).map(coverages::findById).filter(java.util.Objects::nonNull).collect(Collectors.toSet());
        contract.getCoverages().clear(); contract.getCoverages().addAll(selected);
        contracts.update(contract);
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

    private void createCoverage(HttpServletRequest req) {
        coverages.save(new Coverage(req.getParameter("nom"), req.getParameter("description") == null ? "" : req.getParameter("description")));
    }

    private void associateCoverage(HttpServletRequest req) {
        contracts.associateCoverage(parseId(req.getParameter("contratId")), parseId(req.getParameter("garantieId")));
    }

    private void setStatistics(HttpServletRequest req) {
        List<User> clients = users.findByType(UserType.CLIENT);
        List<Contract> allContracts = contracts.findAllWithRelations();
        List<Payment> allPayments = payments.findAllWithRelations();
        List<Claim> allClaims = claims.findAllWithRelations();
        YearMonth now = YearMonth.now();
        List<String> labels = new ArrayList<>();
        List<Long> contractCounts = new ArrayList<>();
        List<Double> premiums = new ArrayList<>();
        List<Double> compensations = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth month = now.minusMonths(i);
            labels.add(month.toString());
            contractCounts.add(allContracts.stream().filter(c -> YearMonth.from(c.getStartDate()).equals(month)).count());
            premiums.add(allPayments.stream().filter(p -> p.getStatus() == PaymentStatus.DONE && p.getDate() != null && YearMonth.from(p.getDate()).equals(month)).map(Payment::getAmount).mapToDouble(BigDecimal::doubleValue).sum() / 1000d);
            compensations.add(allClaims.stream().filter(c -> c.getStatus() == ClaimStatus.COMPENSATED && YearMonth.from(c.getDate()).equals(month)).map(Claim::getEstimatedDeductible).mapToDouble(BigDecimal::doubleValue).sum() / 1000d);
        }
        req.setAttribute("nbClients", clients.size());
        req.setAttribute("nbNouveauxClients", 0);
        req.setAttribute("nbContratsActifs", allContracts.stream().filter(c -> c.getStatus() == ContractStatus.ACTIVE).count());
        req.setAttribute("nbContratsExpires", allContracts.stream().filter(c -> c.getStatus() == ContractStatus.EXPIRED).count());
        req.setAttribute("nbContratsResilies", allContracts.stream().filter(c -> c.getStatus() == ContractStatus.TERMINATED).count());
        req.setAttribute("primesMois", premiums.get(premiums.size() - 1));
        req.setAttribute("indemnisationsMois", compensations.get(compensations.size() - 1));
        req.setAttribute("mois", labels); req.setAttribute("serieContrats", contractCounts);
        req.setAttribute("seriePrimes", premiums); req.setAttribute("serieIndemnisations", compensations);
    }

    private Long parseId(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException();
        return Long.valueOf(value);
    }
}
