package com.codewithraman.atmproject.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "accounts", indexes = {
        @Index(name = "uk_account_number", columnList = "account_number", unique = true)  // Note the underscore here
})
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "account_number", nullable = false, unique = true, length = 20)
    private String accountNumber;

    @Column(nullable = false)
    private Integer pin; // NOTE: for a real app hash this!

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance = BigDecimal.valueOf(0);

    @Column(length = 20)
    private String phone;

    @Column(length = 120)
    private String email;

    // getters & setters
    public Long getId() { return id; }

    public String getAccountNumber() { return accountNumber; }

    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public Integer getPin() { return pin; }

    public void setPin(Integer pin) { this.pin = pin; }

    public BigDecimal getBalance() { return balance; }

    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public String getPhone() { return phone; }

    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }

    public void setEmail(String email) { this.email = email; }
}