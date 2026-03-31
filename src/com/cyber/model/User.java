package com.cyber.model;

import com.cyber.model.enums.Role;

import java.math.BigDecimal;

public class User {
    private long id;
    private String fullName;
    private String phone;
    private String username;
    private String passwordHash;
    private BigDecimal balance;
    private Role role;

    public User() {
    }

    public User(long id, String fullName, String phone, String username, String passwordHash, BigDecimal balance, Role role) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.username = username;
        this.passwordHash = passwordHash;
        this.balance = balance;
        this.role = role;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
