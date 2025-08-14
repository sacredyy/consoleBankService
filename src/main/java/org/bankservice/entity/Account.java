package org.bankservice.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "account", uniqueConstraints = {@UniqueConstraint(columnNames = {"user_id", "currency"})})
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "account_number")
    private String accountNumber;

    @Column(nullable = false)
    private BigDecimal balance;

    @Enumerated(EnumType.STRING)
    @Column(name = "currency", nullable = false)
    private CurrencyType currencyType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public Account(BigDecimal amount, CurrencyType currencyType) {
        this.accountNumber = generateNumber(currencyType);
        this.balance = balance;
        this.currencyType = currencyType;
    }
    public Account () {};

    private String generateNumber(CurrencyType c) {
        String number = UUID.randomUUID().toString();
        String start = "";
        switch (c) {
            case EUR:
                start = "EUR";
                break;
            case USD:
                start = "USD";
                break;
            case UAH:
                start = "UAH";
                break;
        }
        return start + number;
    }

    @PrePersist
    private void prePersist() {
        if (this.balance == null) {
            this.balance = BigDecimal.ZERO;
        }
        if (this.accountNumber == null && this.currencyType != null) {
            this.accountNumber = generateNumber(this.currencyType);
        }
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public CurrencyType getCurrency() {
        return currencyType;
    }

    public void setCurrency(CurrencyType currencyType) {
        this.currencyType = currencyType;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "Account{" +
                "id=" + id +
                ", accountNumber='" + accountNumber + '\'' +
                ", balance=" + balance +
                ", currency=" + currencyType +
                ", user=" + user +
                ", createdAt=" + createdAt +
                '}';
    }
}
