package com.groww.loan_application.user.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private BigDecimal monthlyIncome;

    @Column(nullable = false)
    private Integer creditScore;

    public User() {}

    public User(String name, String email, BigDecimal monthlyIncome, Integer creditScore) {
        this.name = name;
        this.email = email;
        this.monthlyIncome = monthlyIncome;
        this.creditScore = creditScore;
    }


    // all getters
    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public BigDecimal getMonthlyIncome() {
        return monthlyIncome;
    }

    public Integer getCreditScore() {
        return creditScore;
    }

    //all setters


    public void setName(String name) {
        this.name = name;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setMonthlyIncome(BigDecimal monthlyIncome) {
        this.monthlyIncome = monthlyIncome;
    }

    public void setCreditScore(Integer creditScore) {
        this.creditScore = creditScore;
    }
}