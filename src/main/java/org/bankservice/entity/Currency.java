package org.bankservice.entity;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "currency",
uniqueConstraints = {
        @UniqueConstraint(columnNames = {"from_currency, to_currency"})
})
public class Currency {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "from_currency")
    private CurrencyType fromCurrency;

    @Enumerated(EnumType.STRING)
    @Column(name = "to_currency")
    private CurrencyType toCurrency;

    @Column(nullable = false)
    private Double rate;

    public Currency() {}

    public Currency(CurrencyType fromCurrency, CurrencyType toCurrency, Double rate) {
        this.fromCurrency = fromCurrency;
        this.toCurrency = toCurrency;
        this.rate = rate;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public CurrencyType getFromCurrency() {
        return fromCurrency;
    }

    public void setFromCurrency(CurrencyType fromCurrency) {
        this.fromCurrency = fromCurrency;
    }

    public CurrencyType getToCurrency() {
        return toCurrency;
    }

    public void setToCurrency(CurrencyType toCurrency) {
        this.toCurrency = toCurrency;
    }

    public Double getRate() {
        return rate;
    }

    public void setRate(Double rate) {
        this.rate = rate;
    }

    @Override
    public String toString() {
        return "Currency{" +
                "id=" + id +
                ", fromCurrency=" + fromCurrency +
                ", toCurrency=" + toCurrency +
                ", rate=" + rate +
                '}';
    }
}
