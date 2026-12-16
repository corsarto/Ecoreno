package com.ecoreno.model.renovationrequest;

import java.math.BigDecimal;

public enum RenovationType {
    ISOLATION("Isolation", new BigDecimal("5000.00")),
    CHAUFFAGE("Chauffage", new BigDecimal("1000.00")),
    VENTILATION("Ventilation", new BigDecimal("550.00")),
    MENUISERIES("Menuiseries", new BigDecimal("800.00")),
    AUTRE("Autre", new BigDecimal("250.00"));

    private final String label;
    private final BigDecimal baseAmount;

    RenovationType(String label, BigDecimal baseAmount) {
        this.label = label;
        this.baseAmount = baseAmount;
    }

    public String getLabel() {
        return label;
    }

    public BigDecimal getBaseAmount() {
        return baseAmount;
    }
}
