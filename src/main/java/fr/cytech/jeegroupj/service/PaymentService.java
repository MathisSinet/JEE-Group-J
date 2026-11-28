package fr.cytech.jeegroupj.service;

import fr.cytech.jeegroupj.dao.PaymentDAO;
import fr.cytech.jeegroupj.dto.PaymentDTO;
import java.util.Collections;
import java.util.List;

public class PaymentService {
    public static List<PaymentDTO> getByUserId(Long userId) {
        if (userId == null)
            return Collections.emptyList();

        return new PaymentDAO().getFromUserId(userId)
            .stream()
            .map(PaymentDTO::fromPayment)
            .toList();
    }

    public static List<PaymentDTO> getByUserIdWithContracts(Long userId) {
        if (userId == null)
            return Collections.emptyList();

        return new PaymentDAO().getFromUserIdWithContracts(userId)
            .stream()
            .map(claim -> PaymentDTO.fromPayment(claim, claim.getContract()))
            .toList();
    }

    public static void getByUserIdAndSplit(Long userId, List<PaymentDTO> prevPayments, List<PaymentDTO> nextPayments) {
        prevPayments.clear();
        nextPayments.clear();
        if (userId == null) return;

        for (PaymentDTO p: getByUserIdWithContracts(userId)) {
            if (p.getDate() == null) {
                nextPayments.add(p);
            }
            else {
                prevPayments.add(p);
            }
        }
    }
}
