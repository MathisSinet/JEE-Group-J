package fr.cytech.jeegroupj.model;

import fr.cytech.jeegroupj.model.enums.UserType;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "user")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 50)
    private String firstname;

    @Column(nullable = false, length = 50)
    private String lastname;

    @Column(nullable = false)
    private String email;

    @Column(length = 50)
    private String phone;

    @Column
    private String address;

    @Column(nullable = false)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserType userType;

    @OneToMany(mappedBy = "user")
    private List<Contract> contracts = new ArrayList<>();

    protected User() {

    }

    public User(
        String firstname,
        String lastname,
        String email,
        String phone,
        String address,
        String password,
        UserType userType
    ) {
        this.firstname = firstname;
        this.lastname = lastname;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.password = password;
        this.userType = userType;
    }

    public Long getId() {
        return id;
    }

    public String getFirstname() {
        return firstname;
    }

    public String getLastname() {
        return lastname;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getAddress() {
        return address;
    }

    public String getPasswordHash() {
        return password;
    }

    public UserType getUserType() {
        return userType;
    }

    public List<Contract> getContracts() { return contracts; }
}
