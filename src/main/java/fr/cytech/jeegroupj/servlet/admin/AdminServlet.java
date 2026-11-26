package fr.cytech.jeegroupj.servlet.admin;

import fr.cytech.jeegroupj.dao.ClaimDAO;
import fr.cytech.jeegroupj.dao.ContractDAO;
import fr.cytech.jeegroupj.dao.InsuranceTypeDAO;
import fr.cytech.jeegroupj.dao.PaymentDAO;
import fr.cytech.jeegroupj.dao.UserDAO;
import fr.cytech.jeegroupj.model.InsuranceType;
import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.model.enums.ClaimStatus;
import fr.cytech.jeegroupj.model.enums.ContractStatus;
import fr.cytech.jeegroupj.model.enums.PaymentStatus;
import fr.cytech.jeegroupj.model.enums.UserType;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

@WebServlet(name = "adminServlet", urlPatterns = "/admin/*")
public class AdminServlet extends HttpServlet {
    private final UserDAO users = new UserDAO();
    private final InsuranceTypeDAO insuranceTypes = new InsuranceTypeDAO();
    private final ContractDAO contracts = new ContractDAO();
    private final ClaimDAO claims = new ClaimDAO();
    private final PaymentDAO payments = new PaymentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = adminPath(req);
        req.setAttribute("adminMessage", req.getSession().getAttribute("adminMessage"));
        req.getSession().removeAttribute("adminMessage");

        switch (path) {
            case "/admin/dashboard" -> showDashboard(req, resp);
            case "/admin/utilisateurs" -> {
                req.setAttribute("utilisateurs", users.findAll());
                req.setAttribute("roles", UserType.values());
                req.getRequestDispatcher("/WEB-INF/views/admin/utilisateurs.jsp").forward(req, resp);
            }
            case "/admin/types-assurance" -> showInsuranceTypes(req, resp);
            case "/admin/contrats" -> {
                req.setAttribute("contrats", contracts.findAll());
                req.getRequestDispatcher("/WEB-INF/views/admin/contrats.jsp").forward(req, resp);
            }
            case "/admin/sinistres" -> {
                req.setAttribute("sinistres", claims.findAllWithRelations());
                req.getRequestDispatcher("/WEB-INF/views/admin/sinistres.jsp").forward(req, resp);
            }
            default -> resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
        }
    }

    /*private void showDashboard(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<User> allUsers = users.findAll();
        var allContracts = contracts.findAll();
        var allClaims = claims.findAllWithRelations();
        var allPayments = payments.findAll();
        long openClaims = allClaims.stream().filter(c -> c.getStatus() == ClaimStatus.DECLARED || c.getStatus() == ClaimStatus.ANALYZED).count();
        long activeContracts = allContracts.stream().filter(c -> c.getStatus() == ContractStatus.ACTIVE).count();
        BigDecimal revenue = allPayments.stream()
                .filter(p -> p.getAmount() != null && p.getStatus() == PaymentStatus.DONE)
                .map(p -> p.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        long latePayments = allPayments.stream().filter(p -> p.getStatus() == PaymentStatus.LATE).count();
        BigDecimal claimRate = allContracts.isEmpty() ? BigDecimal.ZERO
                : BigDecimal.valueOf(allClaims.size()).multiply(BigDecimal.valueOf(100))
                    .divide(BigDecimal.valueOf(allContracts.size()), 1, java.math.RoundingMode.HALF_UP);
        req.setAttribute("nbUtilisateurs", allUsers.size());
        req.setAttribute("nbClients", allUsers.stream().filter(u -> u.getUserType() == UserType.CLIENT).count());
        req.setAttribute("nbAgents", allUsers.stream().filter(u -> u.getUserType() == UserType.AGENT).count());
        req.setAttribute("nbContrats", allContracts.size());
        req.setAttribute("nbContratsActifs", activeContracts);
        req.setAttribute("nbSinistres", allClaims.size());
        req.setAttribute("nbSinistresEnCours", openClaims);
        req.setAttribute("nbTypesAssurance", insuranceTypes.findAll().size());
        req.setAttribute("montantPaiements", revenue);
        req.setAttribute("paiementsEnRetard", latePayments);
        req.setAttribute("tauxSinistres", claimRate);
        req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, resp);
    }*/

    private void showDashboard(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<User> allUsers = users.findAll();
        var allContracts = contracts.findAll();
        var allPayments = payments.findAll();

        long nbClients = allUsers.stream().filter(u -> u.getUserType() == UserType.CLIENT).count();

        //Nouveau client dont le premier contrat a commencé dans les 30 derniers jours
        LocalDate since = LocalDate.now().minusDays(30);
        Map<Long, LocalDate> firstContractByUser = new HashMap<>();
        for (var c : allContracts) {
            if (c.getUser() == null || c.getStartDate() == null) continue;
            firstContractByUser.merge(c.getUser().getId(), c.getStartDate(), (a, b) -> a.isBefore(b) ? a : b);
        }
        long nbNouveauxClients = firstContractByUser.values().stream().filter(d -> !d.isBefore(since)).count();

        // Clients distincts par type d'assurance
        Map<String, Long> clientsParType = new LinkedHashMap<>();
        for (InsuranceType type : insuranceTypes.findAll()) {
            long n = allContracts.stream()
                .filter(c -> c.getInsuranceType() != null && c.getUser() != null
                    && type.getId().equals(c.getInsuranceType().getId()))
                .map(c -> c.getUser().getId())
                .distinct()
                .count();
            clientsParType.put(type.getName(), n);
        }
        long maxClientsParType = clientsParType.values().stream().mapToLong(Long::longValue).max().orElse(0L);

        req.setAttribute("nbClients", nbClients);
        req.setAttribute("nbNouveauxClients", nbNouveauxClients);
        req.setAttribute("clientsParType", clientsParType);
        req.setAttribute("maxClientsParType", maxClientsParType);

        //Statistiques contrats
        req.setAttribute("nbContratsActifs", allContracts.stream().filter(c -> c.getStatus() == ContractStatus.ACTIVE).count());
        req.setAttribute("nbContratsExpires", allContracts.stream().filter(c -> c.getStatus() == ContractStatus.EXPIRED).count());
        req.setAttribute("nbContratsResilies", allContracts.stream().filter(c -> c.getStatus() == ContractStatus.TERMINATED).count());

        // Évolution : nouveaux contrats par mois (selon startDate) sur 12 mois
        List<YearMonth> months = lastMonths(12);
        Map<YearMonth, Long> contractsPerMonth = new TreeMap<>();
        Map<YearMonth, BigDecimal> revenuePerMonth = new TreeMap<>();
        for (YearMonth m : months) {
            contractsPerMonth.put(m, 0L);
            revenuePerMonth.put(m, BigDecimal.ZERO);
        }
        for (var c : allContracts) {
            if (c.getStartDate() != null) contractsPerMonth.computeIfPresent(YearMonth.from(c.getStartDate()), (k, v) -> v + 1);
        }

        //Statistiques financières
        var paidPayments = allPayments.stream()
            .filter(p -> p.getAmount() != null && p.getStatus() == PaymentStatus.DONE)
            .toList();

        //somme des paiements réglés
        BigDecimal chiffreAffaires = paidPayments.stream()
            .map(p -> p.getAmount())
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        //somme des primes des contrats actifs
        BigDecimal montantPrimes = allContracts.stream()
            .filter(c -> c.getStatus() == ContractStatus.ACTIVE && c.getPremium() != null)
            .map(c -> c.getPremium())
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        //paiements réglés par mois (selon Payment.date)
        for (var p : paidPayments) {
            if (p.getDate() != null) revenuePerMonth.computeIfPresent(YearMonth.from(p.getDate()), (k, v) -> v.add(p.getAmount()));
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("MMM yy", Locale.FRENCH);
        req.setAttribute("moisLabels", months.stream().map(m -> m.format(fmt)).toList());
        req.setAttribute("evolutionContrats", new ArrayList<>(contractsPerMonth.values()));
        req.setAttribute("evolutionRevenus", new ArrayList<>(revenuePerMonth.values()));
        req.setAttribute("chiffreAffaires", chiffreAffaires);
        req.setAttribute("montantPrimes", montantPrimes);

        req.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(req, resp);
    }

    /** Les n derniers mois, du plus ancien au mois courant inclus. */
    private static List<YearMonth> lastMonths(int n) {
        List<YearMonth> list = new ArrayList<>();
        YearMonth now = YearMonth.now();
        for (int i = n - 1; i >= 0; i--) list.add(now.minusMonths(i));
        return list;
    }





    private void showInsuranceTypes(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("typesAssurance", insuranceTypes.findAll());
        String id = req.getParameter("edit");
        if (id != null && !id.isBlank()) {
            try {
                req.setAttribute("typeModifie", insuranceTypes.findById(Long.valueOf(id)));
            } catch (NumberFormatException ignored) {
                req.setAttribute("erreur", "Identifiant de type invalide.");
            }
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/types-assurance.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String path = adminPath(req);
        try {
            if ("/admin/utilisateurs".equals(path)) updateRole(req);
            else if ("/admin/types-assurance".equals(path) && "delete".equals(req.getParameter("action"))) deleteInsuranceType(req);
            else if ("/admin/types-assurance".equals(path)) saveInsuranceType(req);
            else throw new IllegalArgumentException("Action inconnue.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("adminMessage", e.getMessage());
        }
        String destination = "/admin/" + ("/admin/utilisateurs".equals(path) ? "utilisateurs" : "types-assurance");
        resp.sendRedirect(req.getContextPath() + destination);
    }

    private String adminPath(HttpServletRequest req) {
        return req.getServletPath() + (req.getPathInfo() == null ? "" : req.getPathInfo());
    }

    private void deleteInsuranceType(HttpServletRequest req) {
        long id = Long.parseLong(req.getParameter("id"));
        InsuranceType type = insuranceTypes.findById(id);
        if (type == null) throw new IllegalArgumentException("Type d'assurance introuvable.");
        boolean usedByContract = contracts.findAll().stream().anyMatch(c -> c.getInsuranceType().getId().equals(id));
        if (usedByContract) throw new IllegalStateException("Ce type est utilisé par un contrat et ne peut pas être supprimé.");
        insuranceTypes.delete(type);
        req.getSession().setAttribute("adminMessage", "Type d'assurance supprimé.");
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

    private void saveInsuranceType(HttpServletRequest req) {
        String name = req.getParameter("name");
        String description = req.getParameter("description");
        String premium = req.getParameter("basePremium");
        if (name == null || name.isBlank() || name.length() > 50 || description == null || description.isBlank() || description.length() > 255) {
            throw new IllegalArgumentException("Nom (50 caractères maximum) et description (255 caractères maximum) sont obligatoires.");
        }
        BigDecimal amount;
        try {
            amount = new BigDecimal(premium);
            if (amount.signum() < 0 || amount.scale() > 2) throw new NumberFormatException();
        } catch (NumberFormatException | NullPointerException e) {
            throw new IllegalArgumentException("La prime de base doit être un montant positif valide.");
        }
        String id = req.getParameter("id");
        if (id == null || id.isBlank()) {
            insuranceTypes.save(new InsuranceType(name.trim(), description.trim(), amount));
            req.getSession().setAttribute("adminMessage", "Type d'assurance créé.");
        } else {
            InsuranceType type = insuranceTypes.findById(Long.valueOf(id));
            if (type == null) throw new IllegalArgumentException("Type d'assurance introuvable.");
            type.setName(name.trim());
            type.setDescription(description.trim());
            type.setBasePremium(amount);
            insuranceTypes.update(type);
            req.getSession().setAttribute("adminMessage", "Type d'assurance mis à jour.");
        }
    }
}
