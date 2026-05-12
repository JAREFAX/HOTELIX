package model;

import java.time.LocalDate;

/**
 * Réservation : relie un client et une chambre sur une période.
 */
public class Reservation {

    public enum Statut {
        CONFIRMEE,
        ANNULEE
    }

    private int idReservation;
    private int idClient;
    private int numeroChambre;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private Statut statut;

    public Reservation(int idReservation, int idClient, int numeroChambre,
            LocalDate dateDebut, LocalDate dateFin, Statut statut) {
        this.idReservation = idReservation;
        this.idClient = idClient;
        this.numeroChambre = numeroChambre;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.statut = statut;
    }

    public int getIdReservation() {
        return idReservation;
    }

    public void setIdReservation(int idReservation) {
        this.idReservation = idReservation;
    }

    public int getIdClient() {
        return idClient;
    }

    public void setIdClient(int idClient) {
        this.idClient = idClient;
    }

    public int getNumeroChambre() {
        return numeroChambre;
    }

    public void setNumeroChambre(int numeroChambre) {
        this.numeroChambre = numeroChambre;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public Statut getStatut() {
        return statut;
    }

    public void setStatut(Statut statut) {
        this.statut = statut;
    }

    /**
     * Chevauchement simple [debut, fin] inclusif des nuitées (modèle pédagogique).
     */
    public boolean chevauche(LocalDate debut, LocalDate fin) {
        return !dateFin.isBefore(debut) && !dateDebut.isAfter(fin);
    }

    @Override
    public String toString() {
        return "Réservation #" + idReservation + " ch." + numeroChambre + " du " + dateDebut + " au " + dateFin;
    }
}
