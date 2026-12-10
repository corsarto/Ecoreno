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

    public boolean validTransitionStatus(Status status) {
        return switch(this) {
            case RECUE -> status == EN_QUALIFICATION;
            case EN_QUALIFICATION -> status == DEVIS_ENVOYE || status == REFUSEE;
            case DEVIS_ENVOYE -> status == PLANIFIEE || status == REFUSEE;
            case PLANIFIEE -> status == TERMINEE;
            case TERMINEE, REFUSEE -> false;
        };
    }
}
