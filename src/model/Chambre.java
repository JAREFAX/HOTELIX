package model;

import java.math.BigDecimal;

/**
 * Chambre d'hôtel : numéro, type, tarif et indicateur de disponibilité administrative.
 * La disponibilité calendaire est gérée par les réservations dans le service.
 */
public class Chambre {

    private int numero;
    private String type;
    private BigDecimal prixJournalier;
    /** Si true, la chambre est hors service (maintenance) et non réservable. */
    private boolean enMaintenance;

    public Chambre(int numero, String type, BigDecimal prixJournalier, boolean enMaintenance) {
        this.numero = numero;
        this.type = type;
        this.prixJournalier = prixJournalier;
        this.enMaintenance = enMaintenance;
    }

    public int getNumero() {
        return numero;
    }

    public void setNumero(int numero) {
        this.numero = numero;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public BigDecimal getPrixJournalier() {
        return prixJournalier;
    }

    public void setPrixJournalier(BigDecimal prixJournalier) {
        this.prixJournalier = prixJournalier;
    }

    public boolean isEnMaintenance() {
        return enMaintenance;
    }

    public void setEnMaintenance(boolean enMaintenance) {
        this.enMaintenance = enMaintenance;
    }

    @Override
    public String toString() {
        return "Chambre " + numero + " (" + type + ")";
    }
}
