package com.bugbounty.app.model;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String username;
    private String password; // In a real app, this should be hashed. keeping as is or hashed depends on vuln
                             // demo.
    private String email;
    private String role;
    private String sensitiveData; // For Sensitive Info Disclosure
    private Double balance = 1000.00; // For Input Validation / Business Logic Flaw

    public UserEntity() {
    }

    public UserEntity(String username, String password, String email, String role, String sensitiveData) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.role = role;
        this.sensitiveData = sensitiveData;
        this.balance = 1000.00; // Default balance
    }

    public UserEntity(String username, String password, String email, String role, String sensitiveData,
            Double balance) {
        this.username = username;
        this.password = password;
        this.email = email;
        this.role = role;
        this.sensitiveData = sensitiveData;
        this.balance = balance;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getSensitiveData() {
        return sensitiveData;
    }

    public void setSensitiveData(String sensitiveData) {
        this.sensitiveData = sensitiveData;
    }

    public Double getBalance() {
        return balance;
    }

    public void setBalance(Double balance) {
        this.balance = balance;
    }
}
