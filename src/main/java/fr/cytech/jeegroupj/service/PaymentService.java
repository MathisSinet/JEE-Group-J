package fr.cytech.jeegroupj.service;

import fr.cytech.jeegroupj.dao.PaymentDAO;
import fr.cytech.jeegroupj.dto.PaymentDTO;
import fr.cytech.jeegroupj.model.Payment;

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
            .map(payment -> PaymentDTO.fromPayment(payment, payment.getContract()))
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

    public static PaymentDTO getNextPaymentForClient(Long userId) {
        if (userId == null) return null;
        Payment payment = new PaymentDAO().getNextPaymentForUser(userId);
        if (payment == null) return null;
        return PaymentDTO.fromPayment(payment, payment.getContract());
    }

    public static List<Payment> allPayments() {
        return new PaymentDAO().findAll();
    }

    public static List<Payment> allPaymentsWithRelations() {
        return new PaymentDAO().findAllWithRelations();
    }

    public static int updateLatePayments() {
        return new PaymentDAO().updateLatePayments();
    }

    public static void recordPayment(Long paymentId, java.time.LocalDate date, fr.cytech.jeegroupj.model.enums.PaymentMethod method) {
        new PaymentDAO().recordPayment(paymentId, date, method);
    }
}

