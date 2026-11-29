package fr.cytech.jeegroupj.model;

import fr.cytech.jeegroupj.model.enums.ContractStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "contract")
public class Contract {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long contractNumber;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(
        nullable = false,
        precision = 12,
        scale = 2
    )
    private BigDecimal premium;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContractStatus status;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "insurancetype_id", nullable = false)
    private InsuranceType insuranceType;

    @ManyToMany
    @JoinTable(
        name = "contract_coverage",
        joinColumns = @JoinColumn(name = "contract_id"),
        inverseJoinColumns = @JoinColumn(name = "coverage_id")
    )
    private Set<Coverage> coverages = new HashSet<>();

    @OneToMany(mappedBy = "contract")
    private List<Claim> claims = new ArrayList<>();

    @OneToMany(mappedBy = "contract")
    private List<Payment> payments = new ArrayList<>();

    protected Contract() {

    }

    public Contract(
        Long contractNumber,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal premium,
        ContractStatus status,
        User user,
        InsuranceType insuranceType
    ) {
        this.contractNumber = contractNumber;
        this.startDate = startDate;
        this.endDate = endDate;
        this.premium = premium;
        this.status = status;
        this.user = user;
        this.insuranceType = insuranceType;
    }

    public Contract(
        Long contractNumber,
        LocalDate startDate,
        LocalDate endDate,
        Double premium,
        ContractStatus status,
        User user,
        InsuranceType insuranceType
    ) {
        this(
            contractNumber,
            startDate,
            endDate,
            BigDecimal.valueOf(premium).setScale(2, RoundingMode.HALF_EVEN),
            status,
            user,
            insuranceType
        );
    }

    public Long getId() {
        return id;
    }

    public Long getContractNumber() {
        return contractNumber;
    }

    public Long getNumber() { return contractNumber; }
    public User getClient() { return user; }
    public InsuranceType getType() { return insuranceType; }
    public Set<Long> getCoverageIds() {
        return coverages.stream().map(Coverage::getId).collect(java.util.stream.Collectors.toSet());
    }

    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public void setPremium(BigDecimal premium) { this.premium = premium; }
    public void setStatus(ContractStatus status) { this.status = status; }
    public void setUser(User user) { this.user = user; }
    public void setInsuranceType(InsuranceType insuranceType) { this.insuranceType = insuranceType; }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public BigDecimal getPremium() {
        return premium;
    }

    public ContractStatus getStatus() {
        return status;
    }

    public User getUser() {
        return user;
    }

    public InsuranceType getInsuranceType() { return insuranceType; }

    public Set<Coverage> getCoverages() { return coverages; }

    public List<Claim> getClaims() { return claims; }

    public List<Payment> getPayments() { return payments; }


    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public void setEndDate(LocalDate endDate) { this.endDate = endDate;  }

    public void setPremium(BigDecimal premium) { this.premium = premium; }

    public void setUser(User user) { this.user = user; }

    public void setInsuranceType(InsuranceType insuranceType) { this.insuranceType = insuranceType; }

    public void setStatus(ContractStatus status) {  this.status = status;  }

}
