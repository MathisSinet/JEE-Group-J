package fr.cytech.jeegroupj.service;

import fr.cytech.jeegroupj.dao.ClaimDAO;
import fr.cytech.jeegroupj.dao.ClaimTypeDAO;
import fr.cytech.jeegroupj.dao.ContractDAO;
import fr.cytech.jeegroupj.dto.ClaimDTO;
import fr.cytech.jeegroupj.model.Claim;
import fr.cytech.jeegroupj.model.ClaimType;
import fr.cytech.jeegroupj.model.Contract;
import fr.cytech.jeegroupj.model.enums.ClaimStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class ClaimService {
    public static List<ClaimDTO> getByUserId(Long userId) {
        if (userId == null)
            return Collections.emptyList();

        return new ClaimDAO().getFromUserId(userId)
            .stream()
            .map(ClaimDTO::fromClaim)
            .toList();
    }

    public static List<ClaimDTO> getByUserIdWithContracts(Long userId) {
        if (userId == null)
            return Collections.emptyList();

        return new ClaimDAO().getFromUserIdWithContracts(userId)
            .stream()
            .map(claim -> ClaimDTO.fromClaim(claim, claim.getContract()))
            .toList();
    }

    public static List<ClaimDTO> getOpenClaimsForClient(Long userId) {
        if (userId == null)
            return Collections.emptyList();

        return new ClaimDAO().getFromUserIdWithContracts(userId)
            .stream()
            .filter(claim -> claim.getStatus() != ClaimStatus.REFUSED
                && claim.getStatus() != ClaimStatus.COMPENSATED)
            .map(claim -> ClaimDTO.fromClaim(claim, claim.getContract()))
            .toList();
    }

    public static Claim createClaim(Map<String, String> params, Long userId)
        throws FormException {

        long contractId = FormService.parseInteger(params, "contractId", 0);
        long claimTypeId = FormService.parseInteger(params, "claimType", 0);
        LocalDate date = FormService.parseDate(params, "date",
            LocalDate.now().minusYears(2),
            LocalDate.now()
        );
        BigDecimal estimatedDeductible = FormService.parseBigDecimal(params, "estimatedDeductible",
            BigDecimal.ZERO,
            BigDecimal.valueOf(9.99e9)
        );
        String description = FormService.parseParam(params, "description", 255);

        Contract contract = new ContractDAO().findByIdAndUserId(contractId, userId);
        if (contract == null) {
            throw new FormException("contractId", "Contrat invalide");
        }

        ClaimType claimType = new ClaimTypeDAO().findById(claimTypeId);
        if (claimType == null) {
            throw new FormException("claimType", "Valeur invalide");
        }

        Claim claim = new Claim(
            date,
            description,
            estimatedDeductible,
            ClaimStatus.DECLARED,
            contract,
            claimType
        );

        return new ClaimDAO().save(claim);
    }

    public static Claim getClaimDetail(Long claimId, Long userId) {
        if (claimId == null || userId == null) {
            return null;
        }
        return new ClaimDAO().findByIdAndUserIdWithDetails(claimId, userId);
    }

    public static List<Claim> allClaims() {
        return new ClaimDAO().findAll();
    }

    public static List<Claim> allWithRelations() {
        return new ClaimDAO().findAllWithRelations();
    }

    public static Claim getById(Long id) {
        return new ClaimDAO().findById(id);
    }

    public static Claim update(Claim claim) {
        return new ClaimDAO().update(claim);
    }
}
