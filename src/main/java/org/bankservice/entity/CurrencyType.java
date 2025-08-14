package org.bankservice.entity;

public enum CurrencyType {
    UAH("Гривна", "₴"),
    USD("Доллар США", "$"),
    EUR("Евро", "€");

    private final String displayName;
    private final String symbol;

    CurrencyType(String displayName, String symbol) {
        this.displayName = displayName;
        this.symbol = symbol;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getSymbol() {
        return symbol;
    }
}