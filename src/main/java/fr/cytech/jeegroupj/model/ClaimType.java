package fr.cytech.jeegroupj.model;

import jakarta.persistence.*;

@Entity
@Table(name = "claim_type")
public class ClaimType {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String name;

    protected ClaimType() {

    }

    public ClaimType(String name) {
        this.name = name;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }
}
