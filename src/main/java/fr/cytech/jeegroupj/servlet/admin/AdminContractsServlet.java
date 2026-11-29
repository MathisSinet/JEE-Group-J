package fr.cytech.jeegroupj.servlet.admin;

import fr.cytech.jeegroupj.dao.ContractDAO;
import fr.cytech.jeegroupj.model.Contract;
import fr.cytech.jeegroupj.model.Coverage;
import fr.cytech.jeegroupj.service.ContractService;
import fr.cytech.jeegroupj.service.CoverageService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@WebServlet(name = "adminContractsServlet", urlPatterns = "/admin/contrats")
public class AdminContractsServlet extends HttpServlet {
    private final ContractDAO contracts = new ContractDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.sendRedirect(req.getContextPath() + "/agent/contrats");
    }
}
