package fr.cytech.jeegroupj.servlet.agent;

import fr.cytech.jeegroupj.model.Claim;
import fr.cytech.jeegroupj.model.enums.ClaimStatus;
import fr.cytech.jeegroupj.service.*;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "agentClaimServlet", urlPatterns = {
    "/agent/sinistres",
    "/agent/sinistres/*"
})
public class AgentClaimServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
        throws ServletException, IOException {
        String path = request.getPathInfo();
        if (path == null) path = "/";
        String view;

        List<Claim> allClaims = ClaimService.allWithRelations();
        if (path.equals("/")) {
            String q = request.getParameter("q");
            String status = request.getParameter("statut");
            String type = request.getParameter("type");
            if (q != null && !q.isBlank()) {
                String term = q.toLowerCase();
                allClaims = allClaims
                    .stream()
                    .filter(c -> (
                        c.getId() + " "
                            + c.getContract().getContractNumber() + " "
                            + c.getContract().getUser().getFirstname() + " "
                            + c.getContract().getUser().getLastname()
                    ).toLowerCase().contains(term))
                    .toList();
            }
            if (status != null && !status.isBlank())
                allClaims = allClaims.stream().filter(c -> c.getStatus().name().equals(status)).toList();
            if (type != null && !type.isBlank())
                allClaims = allClaims.stream().filter(c -> c.getClaimType().getId().toString().equals(type)).toList();
            request.setAttribute("sinistres", allClaims);
            request.setAttribute("typesSinistre", ClaimTypeService.all());
            request.setAttribute("statutsSinistre", ClaimStatus.values());
            view = "sinistres.jsp";
        } else {
            long id;
            try {
                id = FormService.parseInteger(FormService.convertParameterMap(request.getParameterMap()), "id");
            }
            catch (FormException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Claim claim = ClaimService.allWithRelations()
                .stream()
                .filter(c -> c.getId() == id)
                .findFirst()
                .orElse(null);
            if (claim == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            request.setAttribute("sinistre", claim);
            request.setAttribute("statutsSinistre", ClaimStatus.values());
            request.setAttribute("commentaires", ClaimCommentService.getByClaimId(claim.getId()));
            view = "sinistre-traitement.jsp";
        }

        request.getRequestDispatcher("/WEB-INF/views/agent/" + view).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
        throws IOException, ServletException {
        String path = request.getPathInfo();
        long id;
        try {
            id = FormService.parseInteger(FormService.convertParameterMap(request.getParameterMap()), "id");
        }
        catch (FormException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }
        try {
            switch (path == null ? "" : path) {
                case "/traitement" -> updateClaim(request, id);
                case "/commentaire" -> createComment(request, id);
                default -> { response.sendError(404); return; }
            }
        } catch (Exception e) {
            request.setAttribute("erreur", "Les données saisies sont invalides ou l'opération a échoué.");
            if ("/commentaire".equals(path)) {
                response.sendRedirect(request.getContextPath() + "/agent/sinistres/traitement?id=" + request.getParameter("id"));
                return;
            }
            doGet(request, response);
            return;
        }
        String destination = "/sinistres/traitement?id=" + request.getParameter("id");
        response.sendRedirect(request.getContextPath() + "/agent" + destination);
    }

    private void updateClaim(HttpServletRequest req, long id) {
        Claim claim = ClaimService.getById(id);
        if (claim == null) throw new IllegalArgumentException();
        claim.setStatus(ClaimStatus.valueOf(req.getParameter("statut")));
        ClaimService.update(claim);
    }

    private void createComment(HttpServletRequest req, long id) {
        Claim claim = ClaimService.getById(id);
        Long authorId = SessionService.getUserId(req);
        String content = req.getParameter("commentaire");
        if (claim == null || authorId == null || content == null || content.isBlank()) throw new IllegalArgumentException();
        ClaimCommentService.create(content, claim.getId(), authorId);
    }
}