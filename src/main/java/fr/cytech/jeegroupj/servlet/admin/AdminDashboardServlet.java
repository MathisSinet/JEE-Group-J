package fr.cytech.jeegroupj.servlet.admin;

import fr.cytech.jeegroupj.dao.ContractDAO;
import fr.cytech.jeegroupj.dao.InsuranceTypeDAO;
import fr.cytech.jeegroupj.dao.PaymentDAO;
import fr.cytech.jeegroupj.dao.UserDAO;
import fr.cytech.jeegroupj.model.InsuranceType;
import fr.cytech.jeegroupj.model.User;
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

@WebServlet(name = "adminDashboardServlet", urlPatterns = "/admin/dashboard")
public class AdminDashboardServlet extends HttpServlet {
    private final UserDAO users = new UserDAO();
    private final InsuranceTypeDAO insuranceTypes = new InsuranceTypeDAO();
    private final ContractDAO contracts = new ContractDAO();
    private final PaymentDAO payments = new PaymentDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("adminMessage", req.getSession().getAttribute("adminMessage"));
        req.getSession().removeAttribute("adminMessage");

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
}
