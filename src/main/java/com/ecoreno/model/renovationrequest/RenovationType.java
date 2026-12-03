package com.ecoreno.model.renovationrequest;

public enum RenovationType {
    ISOLATION("Isolation"),
    CHAUFFAGE("Chauffage"),
    VENTILATION("Ventilation"),
    MENUISERIES("Menuiseries"),
    AUTRE("Autre");

    private final String label;

    RenovationType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
