package fr.cytech.jeegroupj.servlet.agent;

import fr.cytech.jeegroupj.model.Claim;
import fr.cytech.jeegroupj.model.Contract;
import fr.cytech.jeegroupj.model.Payment;
import fr.cytech.jeegroupj.model.User;
import fr.cytech.jeegroupj.model.enums.ClaimStatus;
import fr.cytech.jeegroupj.model.enums.ContractStatus;
import fr.cytech.jeegroupj.model.enums.PaymentStatus;
import fr.cytech.jeegroupj.model.enums.UserType;
import fr.cytech.jeegroupj.service.ClaimService;
import fr.cytech.jeegroupj.service.ContractService;
import fr.cytech.jeegroupj.service.PaymentService;
import fr.cytech.jeegroupj.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "agentDashboardServlet", urlPatterns = {
    "/agent/",
    "/agent/statistiques"
})
public class AgentDashboardServlet extends HttpServlet {
    private static final String JSP = "/WEB-INF/views/agent/statistiques.jsp";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<User> clients = UserService.allOfRole(UserType.CLIENT);
        List<Contract> allContracts = new ContractService().allWithRelations();
        List<Payment> allPayments = PaymentService.allPayments();
        List<Claim> allClaims = ClaimService.allClaims();

        YearMonth now = YearMonth.now();
        List<String> labels = new ArrayList<>();
        List<Long> contractCounts = new ArrayList<>();
        List<Double> premiums = new ArrayList<>();
        List<Double> compensations = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth month = now.minusMonths(i);
            labels.add(month.toString());
            contractCounts.add(
                allContracts.stream()
                    .filter(c -> YearMonth.from(c.getStartDate()).equals(month)).count());
            premiums.add(
                allPayments
                    .stream()
                    .filter(p -> p.getStatus() == PaymentStatus.DONE
                        && p.getDate() != null
                        && YearMonth.from(p.getDate()).equals(month))
                    .map(Payment::getAmount).mapToDouble(BigDecimal::doubleValue).sum() / 1000d
            );
            compensations.add(
                allClaims
                    .stream()
                    .filter(c -> c.getStatus() == ClaimStatus.COMPENSATED
                        && YearMonth.from(c.getDate()).equals(month))
                    .map(Claim::getEstimatedDeductible).mapToDouble(BigDecimal::doubleValue).sum() / 1000d
            );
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

        req.getRequestDispatcher(JSP).forward(req, resp);
    }
}
