package fr.cytech.jeegroupj.servlet.client;

import fr.cytech.jeegroupj.dto.PaymentDTO;
import fr.cytech.jeegroupj.service.Pagination;
import fr.cytech.jeegroupj.service.PaymentService;
import fr.cytech.jeegroupj.service.SessionService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "clientPaymentsServlet", urlPatterns = "/client/payments")
public class ClientPaymentsServlet extends HttpServlet {
    private static final String JSP = "/WEB-INF/views/client/payments.jsp";
    private static final int MAX_ITEMS_PER_PAGE = 10;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long userId = SessionService.getUserId(req);
        assert userId != null;

        List<PaymentDTO> prevPayments = new ArrayList<>();
        List<PaymentDTO> nextPayments = new ArrayList<>();

        PaymentService.getByUserIdAndSplit(userId, prevPayments, nextPayments);

        Pagination<PaymentDTO> pagination = new Pagination<>(prevPayments, MAX_ITEMS_PER_PAGE);
        int page = pagination.parsePage(req.getParameter("page"));

        req.setAttribute("nextPayments", nextPayments);
        req.setAttribute("prevPayments", pagination.paginate(page));
        req.setAttribute("currentPage", page);
        req.setAttribute("nbPages", pagination.getMaxPage());
        req.setAttribute("total", prevPayments.size());

        System.out.println(pagination.getMaxPage());

        req.getRequestDispatcher(JSP).forward(req, resp);
    }
}
