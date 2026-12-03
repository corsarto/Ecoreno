package com.ecoreno.model.renovationrequest;

public enum Status {
    RECUE("Reçue"),
    EN_QUALIFICATION("En qualification"),
    DEVIS_ENVOYE("Devis envoyé"),
    PLANIFIEE("Planifiée"),
    TERMINEE("Terminée"),
    REFUSEE("Refusée");

    private final String label;

    Status(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
