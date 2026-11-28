package fr.cytech.jeegroupj.servlet.admin;

import fr.cytech.jeegroupj.dao.ClaimDAO;
import fr.cytech.jeegroupj.dao.ContractDAO;
import fr.cytech.jeegroupj.dao.CoverageDAO;
import fr.cytech.jeegroupj.dao.InsuranceTypeDAO;
import fr.cytech.jeegroupj.dao.PaymentDAO;
import fr.cytech.jeegroupj.dao.UserDAO;
import fr.cytech.jeegroupj.model.Contract;
import fr.cytech.jeegroupj.model.Coverage;
import fr.cytech.jeegroupj.model.InsuranceType;
import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.model.enums.ContractStatus;
import fr.cytech.jeegroupj.model.enums.PaymentStatus;
import fr.cytech.jeegroupj.model.enums.UserType;
import fr.cytech.jeegroupj.service.InsuranceTypeCatalog;
import jakarta.persistence.PersistenceException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

@WebServlet(name = "adminServlet", urlPatterns = "/admin/*")
public class AdminServlet extends HttpServlet {
    private final UserDAO users = new UserDAO();
    private final InsuranceTypeDAO insuranceTypes = new InsuranceTypeDAO();
    private final CoverageDAO coverages = new CoverageDAO();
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
            case "/admin/garanties" -> showCoverages(req, resp);
            case "/admin/contrats" -> showContracts(req, resp);
            case "/admin/sinistres" -> {
                req.setAttribute("sinistres", claims.findAllWithRelations());
                req.getRequestDispatcher("/WEB-INF/views/admin/sinistres.jsp").forward(req, resp);
            }
            default -> resp.sendRedirect(req.getContextPath() + "/admin/dashboard");
        }
    }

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

    // ===================== Types d'assurance =====================

    private void showInsuranceTypes(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<InsuranceType> types = insuranceTypes.findAllWithCoverages();
        Map<Long, List<Coverage>> coveragesByType = new HashMap<>();
        for (InsuranceType t : types) coveragesByType.put(t.getId(), sortedCoverages(t.getAvailableCoverages()));
        req.setAttribute("typesAssurance", types);
        req.setAttribute("garantiesParType", coveragesByType);
        req.setAttribute("garanties", sortedCoverages(coverages.findAll()));

        Set<Long> checked = new HashSet<>();
        String id = req.getParameter("edit");
        if (id != null && !id.isBlank()) {
            try {
                InsuranceType type = insuranceTypes.findByIdWithCoverages(Long.valueOf(id));
                if (type == null) {
                    req.setAttribute("erreur", "Type d'assurance introuvable.");
                } else {
                    req.setAttribute("typeModifie", type);
                    type.getAvailableCoverages().forEach(g -> checked.add(g.getId()));
                }
            } catch (NumberFormatException ignored) {
                req.setAttribute("erreur", "Identifiant de type invalide.");
            }
        }
        req.setAttribute("garantiesCochees", checked);
        req.getRequestDispatcher("/WEB-INF/views/admin/types-assurance.jsp").forward(req, resp);
    }

    private void deleteInsuranceType(HttpServletRequest req) {
        long id = Long.parseLong(req.getParameter("id"));
        InsuranceType type = insuranceTypes.findById(id);
        if (type == null) throw new IllegalArgumentException("Type d'assurance introuvable.");
        if (!contracts.findByInsuranceType(id).isEmpty()) {
            throw new IllegalStateException("Ce type est utilisé par un contrat et ne peut pas être supprimé.");
        }
        insuranceTypes.delete(type);
        InsuranceTypeCatalog.refresh(getServletContext());
        req.getSession().setAttribute("adminMessage", "Type d'assurance supprimé.");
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
        Set<Long> coverageIds = parseIds(req.getParameterValues("coverageIds"));

        String id = req.getParameter("id");
        Long typeId = (id == null || id.isBlank()) ? null : Long.valueOf(id);
        if (insuranceTypes.nameExists(name.trim(), typeId)) {
            throw new IllegalArgumentException("Un type d'assurance portant ce nom existe déjà.");
        }

        if (typeId == null) {
            insuranceTypes.createWithCoverages(name.trim(), description.trim(), amount, coverageIds);
            req.getSession().setAttribute("adminMessage", "Type d'assurance créé.");
        } else {
            insuranceTypes.updateWithCoverages(typeId, name.trim(), description.trim(), amount, coverageIds);
            req.getSession().setAttribute("adminMessage", "Type d'assurance mis à jour.");
        }
        InsuranceTypeCatalog.refresh(getServletContext());
    }

    // ===================== Garanties =====================

    private void showCoverages(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("garanties", sortedCoverages(coverages.findAll()));
        req.setAttribute("compteurs", coverages.countContractsByCoverage());
        String id = req.getParameter("edit");
        if (id != null && !id.isBlank()) {
            try {
                Coverage coverage = coverages.findById(Long.valueOf(id));
                if (coverage == null) req.setAttribute("erreur", "Garantie introuvable.");
                else req.setAttribute("garantieModifiee", coverage);
            } catch (NumberFormatException ignored) {
                req.setAttribute("erreur", "Identifiant de garantie invalide.");
            }
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/garanties.jsp").forward(req, resp);
    }

    private void saveCoverage(HttpServletRequest req) {
        String name = req.getParameter("name");
        String description = req.getParameter("description");
        if (name == null || name.isBlank() || name.length() > 50 || description == null || description.isBlank() || description.length() > 255) {
            throw new IllegalArgumentException("Nom (50 caractères maximum) et description (255 caractères maximum) sont obligatoires.");
        }
        String id = req.getParameter("id");
        Long coverageId = (id == null || id.isBlank()) ? null : Long.valueOf(id);
        if (coverages.nameExists(name.trim(), coverageId)) {
            throw new IllegalArgumentException("Une garantie portant ce nom existe déjà.");
        }

        if (coverageId == null) {
            coverages.save(new Coverage(name.trim(), description.trim()));
            req.getSession().setAttribute("adminMessage", "Garantie créée.");
        } else {
            Coverage coverage = coverages.findById(coverageId);
            if (coverage == null) throw new IllegalArgumentException("Garantie introuvable.");
            coverage.setName(name.trim());
            coverage.setDescription(description.trim());
            coverages.update(coverage);
            req.getSession().setAttribute("adminMessage", "Garantie mise à jour.");
        }
    }

    private void deleteCoverage(HttpServletRequest req) {
        coverages.deleteAndDetach(Long.parseLong(req.getParameter("id")));
        req.getSession().setAttribute("adminMessage", "Garantie supprimée.");
    }

    // ===================== Contrats =====================

    private void showContracts(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<Contract> all = contracts.findAllWithCoverages();
        Map<Long, List<Coverage>> coveragesByContract = new HashMap<>();
        for (Contract c : all) coveragesByContract.put(c.getId(), sortedCoverages(c.getCoverages()));
        req.setAttribute("contrats", all);
        req.setAttribute("garantiesParContrat", coveragesByContract);

        String id = req.getParameter("edit");
        if (id != null && !id.isBlank()) {
            try {
                Contract contract = contracts.findByIdWithAvailableCoverages(Long.valueOf(id));
                if (contract == null) {
                    req.setAttribute("erreur", "Contrat introuvable.");
                } else {
                    Set<Long> checked = new HashSet<>();
                    contract.getCoverages().forEach(g -> checked.add(g.getId()));
                    req.setAttribute("contratModifie", contract);
                    req.setAttribute("garantiesDisponibles", sortedCoverages(contract.getInsuranceType().getAvailableCoverages()));
                    req.setAttribute("garantiesCochees", checked);
                }
            } catch (NumberFormatException ignored) {
                req.setAttribute("erreur", "Identifiant de contrat invalide.");
            }
        }
        req.getRequestDispatcher("/WEB-INF/views/admin/contrats.jsp").forward(req, resp);
    }

    private void updateContractCoverages(HttpServletRequest req) {
        long id = Long.parseLong(req.getParameter("contractId"));
        contracts.updateCoverages(id, parseIds(req.getParameterValues("coverageIds")));
        req.getSession().setAttribute("adminMessage", "Garanties du contrat mises à jour.");
    }

    // ===================== Utilisateurs =====================

    private void deleteUser(HttpServletRequest req) {
        long id = Long.parseLong(req.getParameter("userId"));
        User user = users.findById(id);
        if (user == null) throw new IllegalArgumentException("Utilisateur introuvable.");

        Object currentId = req.getSession().getAttribute("userId");
        if (currentId instanceof Long loggedInId && loggedInId == id) {
            throw new IllegalStateException("Vous ne pouvez pas supprimer votre propre compte.");
        }

        boolean hasContracts = contracts.findAll().stream()
            .anyMatch(c -> c.getUser() != null && c.getUser().getId().equals(id));
        if (hasContracts) {
            throw new IllegalStateException("Cet utilisateur possède des contrats et ne peut pas être supprimé.");
        }

        try {
            users.delete(user);
        } catch (PersistenceException e) {
            throw new IllegalStateException("Suppression impossible : cet utilisateur est référencé par d'autres données.");
        }
        req.getSession().setAttribute("adminMessage", "Utilisateur supprimé.");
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

    // ===================== POST =====================

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        String path = adminPath(req);
        boolean delete = "delete".equals(req.getParameter("action"));
        String destination = path;
        try {
            switch (path) {
                case "/admin/utilisateurs" -> { if (delete) deleteUser(req); else updateRole(req); }
                case "/admin/types-assurance" -> { if (delete) deleteInsuranceType(req); else saveInsuranceType(req); }
                case "/admin/garanties" -> { if (delete) deleteCoverage(req); else saveCoverage(req); }
                case "/admin/contrats" -> updateContractCoverages(req);
                default -> {
                    destination = "/admin/dashboard";
                    throw new IllegalArgumentException("Action inconnue.");
                }
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            req.getSession().setAttribute("adminMessage", e.getMessage());
            // En cas d'erreur sur l'association des garanties, on revient sur le contrat édité
            String contractId = req.getParameter("contractId");
            if ("/admin/contrats".equals(path) && contractId != null && contractId.matches("\\d+")) {
                destination = path + "?edit=" + contractId;
            }
        }
        resp.sendRedirect(req.getContextPath() + destination);
    }

    // ===================== Utilitaires =====================

    private String adminPath(HttpServletRequest req) {
        return req.getServletPath() + (req.getPathInfo() == null ? "" : req.getPathInfo());
    }

    /** Garanties triées par nom, pour un affichage stable. */
    private static List<Coverage> sortedCoverages(Collection<Coverage> list) {
        return list.stream()
            .sorted(Comparator.comparing(Coverage::getName, String.CASE_INSENSITIVE_ORDER))
            .toList();
    }

    /** Convertit les identifiants reçus d'un formulaire (cases à cocher) en ensemble de Long. */
    private static Set<Long> parseIds(String[] values) {
        Set<Long> ids = new LinkedHashSet<>();
        if (values == null) return ids;
        for (String value : values) {
            try {
                ids.add(Long.valueOf(value));
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Identifiant de garantie invalide.");
            }
        }
        return ids;
    }
}
