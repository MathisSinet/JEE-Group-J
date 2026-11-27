package fr.cytech.jeegroupj;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Demo-only controller that renders the client views with in-memory sample data. */
@WebServlet(urlPatterns = {
        "/client/garanties",
        "/client/paiements",
})
public class ClientTestServlet extends HttpServlet {
    private static final String VIEWS = "/WEB-INF/views/client/";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");
        request.setAttribute("ctx", request.getContextPath());
        request.getSession().setAttribute("utilisateur", Map.of("prenom", "Camille", "nom", "Martin"));

        String path = request.getServletPath();
        String view = switch (path) {
            case "/client/garanties" -> {
                request.setAttribute("contrats", List.of(contract()));
                yield "garanties.jsp";
            }
            case "/client/paiements" -> {
                request.setAttribute("echeances", List.of(payment()));
                request.setAttribute("paiements", List.of(payment()));
                request.setAttribute("pageCourante", 1);
                request.setAttribute("nbPages", 1);
                request.setAttribute("totalPaiements", 1);
                yield "paiements.jsp";
            }
            default -> throw new IllegalStateException("Route de démonstration inconnue : " + path);
        };

        request.getRequestDispatcher(VIEWS + view).forward(request, response);
    }

    private static Map<String, Object> contract() {
        Map<String, Object> insurance = Map.of("nom", "Habitation");
        List<Map<String, Object>> guarantees = List.of(
                Map.of("nom", "Dégâts des eaux", "description", "Prise en charge des dommages liés aux fuites."),
                Map.of("nom", "Responsabilité civile", "description", "Protection pour les dommages causés à un tiers."));
        return Map.of("id", 42L, "numero", "HAB-2026-0042", "typeAssurance", insurance,
                "dateDebut", daysAgo(30), "dateFin", daysAgo(-335), "prime", new BigDecimal("28.90"),
                "statut", "ACTIF", "garanties", guarantees);
    }

    private static Map<String, Object> payment() {
        return Map.of("date", daysAgo(-14), "montant", new BigDecimal("28.90"), "modePaiement", "Prélèvement",
                "statut", "EN_ATTENTE", "contrat", Map.of("numero", "HAB-2026-0042",
                        "typeAssurance", Map.of("nom", "Habitation")));
    }

    private static Date daysAgo(int days) {
        return new Date(System.currentTimeMillis() - days * 24L * 60 * 60 * 1000);
    }
}
