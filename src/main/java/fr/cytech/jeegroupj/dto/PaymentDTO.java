package fr.cytech.jeegroupj.dto;

import fr.cytech.jeegroupj.model.Claim;
import fr.cytech.jeegroupj.model.Contract;
import fr.cytech.jeegroupj.model.Payment;
import fr.cytech.jeegroupj.model.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PaymentDTO(
    Long id,
    BigDecimal amount,
    LocalDate date,
    LocalDate dueDate,
    String method,
    String status,
    ContractSummary contract
) {
    public static PaymentDTO fromPayment(Payment payment, ContractSummary contract) {
        return new PaymentDTO(
            payment.getId(),
            payment.getAmount(),
            payment.getDate(),
            payment.getDueDate(),
            payment.getMethod() == null ? "" : payment.getMethod().toString(),
            payment.getStatus().toString(),
            contract
        );
    }

    public static PaymentDTO fromPayment(Payment payment, Contract contract) {
        return fromPayment(payment, ContractSummary.fromContract(contract));
    }

    public static PaymentDTO fromPayment(Payment payment) {
        return fromPayment(payment, (ContractSummary) null);
    }

    public Long getId() {
        return id;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDate() {
        return date;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public String getMethod() {
        return method;
    }

    public String getStatus() {
        return status;
    }

    public ContractSummary getContract() {
        return contract;
    }
}
