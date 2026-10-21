package fr.cytech.jeegroupj.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;

/**
 * Test class for SQL
 */
@Entity
@Table(name = "test_model")
public class TestModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(
            nullable = false,
            check = @CheckConstraint(name = "age_min_zero", constraint = "age >= 0")
    )
    @Min(0)
    private int age;

    protected TestModel() {}

    public TestModel(String name, int age) {
        this.name = name;
        this.age = age;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public void setName(String name) {
        this.name = name;
    }

    public void setAge(int age) {
        if (age >= 0) {
            this.age = age;
        }
    }
}
