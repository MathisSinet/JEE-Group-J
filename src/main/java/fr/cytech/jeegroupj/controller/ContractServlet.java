package fr.cytech.jeegroupj.controller;

import fr.cytech.jeegroupj.dto.ContractSummary;
import fr.cytech.jeegroupj.service.ContractService;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/dev/contracts")
public class ContractServlet extends HttpServlet {

    private final ContractService contractService =new ContractService();

    @Override
    protected void doGet(
        HttpServletRequest request,
        HttpServletResponse response
    ) throws IOException {

        // Identifiant fictif pour tester
        Long clientId = 1L;

        // Récupérer les contrats depuis le service
        List<ContractSummary> contracts =
            contractService.getContractsByClientId(clientId);

        response.setContentType("text/plain;charset=UTF-8");

        // Afficher les contrats dans le navigateur
        for (ContractSummary contract : contracts) {
            response.getWriter().println(
                contract.number() + " - " +
                    contract.insuranceType() + " - " +
                    contract.status()
            );
        }
    }
}