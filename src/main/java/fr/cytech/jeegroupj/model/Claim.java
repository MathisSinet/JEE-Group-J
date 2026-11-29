package fr.cytech.jeegroupj.model;

import fr.cytech.jeegroupj.model.enums.ClaimStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "claim")
public class Claim {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private String description;

    @Column(
        nullable = false,
        precision = 12,
        scale = 2
    )
    private BigDecimal estimatedDeductible;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ClaimStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contract_id", nullable = false)
    private Contract contract;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "claim_type_id", nullable = false)
    private ClaimType claimType;

    protected Claim() {

    }

    public Claim(
        LocalDate date,
        String description,
        BigDecimal estimatedDeductible,
        ClaimStatus status,
        Contract contract,
        ClaimType claimType
    ) {
        this.date = date;
        this.description = description;
        this.estimatedDeductible = estimatedDeductible;
        this.status = status;
        this.contract = contract;
        this.claimType = claimType;
    }

    public Long getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getEstimatedDeductible() {
        return estimatedDeductible;
    }

    public ClaimStatus getStatus() {
        return status;
    }

    public void setStatus(ClaimStatus status) { this.status = status; }

    public Contract getContract() {
        return contract;
    }

    public ClaimType getClaimType() {
        return claimType;
    }
}
