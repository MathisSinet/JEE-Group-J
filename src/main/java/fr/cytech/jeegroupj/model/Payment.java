package fr.cytech.jeegroupj.model;

import fr.cytech.jeegroupj.model.enums.PaymentMethod;
import fr.cytech.jeegroupj.model.enums.PaymentStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

@Entity
@Table(name = "payment")
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(
        nullable = false,
        precision = 12,
        scale = 2
    )
    private BigDecimal amount;

    @Column(nullable = true)
    private LocalDate date;

    @Column
    private LocalDate dueDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = true)
    private PaymentMethod method;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id", nullable = false)
    private Contract contract;

    protected Payment() {

    }

    public Payment(
        BigDecimal amount,
        LocalDate date,
        LocalDate dueDate,
        PaymentMethod method,
        PaymentStatus status,
        Contract contract
    ) {
        this.amount = amount;
        this.date = date;
        this.dueDate = dueDate;
        this.method = method;
        this.status = status;
        this.contract = contract;
    }

    public Payment(
        Double amount,
        LocalDate date,
        LocalDate dueDate,
        PaymentMethod method,
        PaymentStatus status,
        Contract contract
    ) {
        this(
            BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_EVEN),
            date,
            dueDate,
            method,
            status,
            contract
        );
    }

    public Payment(
        BigDecimal amount,
        LocalDate date,
        LocalDate dueDate,
        PaymentStatus status,
        Contract contract
    ) {
        this(amount, date, dueDate, null, status, contract);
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

    public PaymentMethod getMethod() {
        return method;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public Contract getContract() {
        return contract;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public void setMethod(PaymentMethod method) {
        this.method = method;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }
}

