package fr.cytech.jeegroupj.model;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "insurance_type")
public class InsuranceType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(nullable = false)
    private String description;

    @Column(
        nullable = false,
        precision = 12,
        scale = 2
    )
    private BigDecimal basePremium;

    @ManyToMany
    @JoinTable(
        name = "insurancetype_coverage",
        joinColumns = @JoinColumn(name = "insurancetype_id"),
        inverseJoinColumns = @JoinColumn(name = "available_coverage_id")
    )
    private Set<Coverage> availableCoverages = new HashSet<>();

    protected InsuranceType() {

    }

    public InsuranceType(
        String name,
        String description,
        BigDecimal basePremium
    ) {
        this.name = name;
        this.description = description;
        this.basePremium = basePremium;
    }

    public InsuranceType(
        String name,
        String description,
        Double basePremium
    ) {
        this(
            name,
            description,
            BigDecimal.valueOf(basePremium).setScale(2, RoundingMode.HALF_EVEN)
        );
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) { this.name = name; }

    public String getDescription() {
        return description;
    }

    public Set<Coverage> getAvailableCoverages() { return availableCoverages; }

    public void setDescription(String description) { this.description = description; }

    public BigDecimal getBasePremium() {
        return basePremium;
    }

    public void setBasePremium(BigDecimal basePremium) { this.basePremium = basePremium; }

    public Set<Coverage> getAvailableCoverages() { return availableCoverages; }
}
