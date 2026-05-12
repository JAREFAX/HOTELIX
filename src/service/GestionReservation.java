package service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import exception.ChambreIndisponibleException;
import exception.ChampVideException;
import model.Chambre;
import model.Client;
import model.Paiement;
import model.Reservation;
import model.Reservation.Statut;

/**
 * Gestion des réservations, des paiements en mémoire et génération de facture simple.
 */
public class GestionReservation implements GestionCRUD<Reservation> {

    private final ArrayList<Reservation> reservations = new ArrayList<>();
    private final ArrayList<Paiement> paiements = new ArrayList<>();

    private final GestionClient gestionClient;
    private final GestionChambre gestionChambre;

    private int prochainIdReservation = 1;
    private int prochainIdPaiement = 1;

    public GestionReservation(GestionClient gestionClient, GestionChambre gestionChambre) {
        this.gestionClient = gestionClient;
        this.gestionChambre = gestionChambre;
    }

    private static void verifierNonVide(String valeur, String nomChamp) throws ChampVideException {
        if (valeur == null || valeur.trim().isEmpty()) {
            throw new ChampVideException("Le champ \"" + nomChamp + "\" est obligatoire.");
        }
    }

    /**
     * Chambre libre si aucune réservation {@link Statut#CONFIRMEE} ne chevauche la période.
     *
     * @param exclureIdReservation id à ignorer (modification), ou valeur négative si aucune exclusion
     */
    public boolean chambreLibre(int numeroChambre, LocalDate debut, LocalDate fin, int exclureIdReservation) {
        return reservations.stream()
                .filter(r -> r.getStatut() == Statut.CONFIRMEE)
                .filter(r -> r.getNumeroChambre() == numeroChambre)
                .filter(r -> exclureIdReservation < 0 || r.getIdReservation() != exclureIdReservation)
                .noneMatch(r -> r.chevauche(debut, fin));
    }

    /**
     * Disponibilité complète : chambre existante, pas en maintenance, et libre sur les dates.
     */
    public boolean verifierDisponibilite(int numeroChambre, LocalDate debut, LocalDate fin) {
        Chambre ch = gestionChambre.trouverParNumero(numeroChambre);
        if (ch == null || ch.isEnMaintenance()) {
            return false;
        }
        if (debut == null || fin == null || fin.isBefore(debut)) {
            return false;
        }
        return chambreLibre(numeroChambre, debut, fin, -1);
    }

    /**
     * Crée une réservation confirmée après contrôles métier.
     */
    public void reserver(int idClient, int numeroChambre, LocalDate debut, LocalDate fin)
            throws ChampVideException, ChambreIndisponibleException {
        if (debut == null || fin == null) {
            throw new ChampVideException("Les dates de début et de fin sont obligatoires.");
        }
        if (fin.isBefore(debut)) {
            throw new ChampVideException("La date de fin doit être après ou égale à la date de début.");
        }
        Client client = gestionClient.trouverParId(idClient);
        if (client == null) {
            throw new ChampVideException("Client introuvable.");
        }
        Chambre chambre = gestionChambre.trouverParNumero(numeroChambre);
        if (chambre == null) {
            throw new ChampVideException("Chambre introuvable.");
        }
        if (chambre.isEnMaintenance()) {
            throw new ChambreIndisponibleException("La chambre est en maintenance et ne peut pas être réservée.");
        }
        if (!chambreLibre(numeroChambre, debut, fin, -1)) {
            throw new ChambreIndisponibleException("La chambre n'est pas disponible sur cette période.");
        }
        Reservation r = new Reservation(prochainIdReservation++, idClient, numeroChambre, debut, fin,
                Statut.CONFIRMEE);
        reservations.add(r);
    }

    public void annulerReservation(int idReservation) throws ChampVideException {
        Reservation r = trouverReservationParId(idReservation);
        if (r == null) {
            throw new ChampVideException("Réservation introuvable.");
        }
        r.setStatut(Statut.ANNULEE);
    }

    public Reservation trouverReservationParId(int id) {
        return reservations.stream().filter(r -> r.getIdReservation() == id).findFirst().orElse(null);
    }

    /**
     * Ajoute un paiement lié à une réservation existante.
     */
    public void ajouterPaiement(int idReservation, BigDecimal montant, LocalDate datePaiement, String modePaiement)
            throws ChampVideException {
        verifierNonVide(modePaiement, "Mode de paiement");
        if (montant == null || montant.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ChampVideException("Le montant doit être strictement positif.");
        }
        Reservation r = trouverReservationParId(idReservation);
        if (r == null) {
            throw new ChampVideException("Réservation introuvable pour ce paiement.");
        }
        Paiement p = new Paiement(prochainIdPaiement++, idReservation, montant, datePaiement, modePaiement.trim());
        paiements.add(p);
    }

    public List<Paiement> listerPaiements() {
        return new ArrayList<>(paiements);
    }

    public List<Paiement> listerPaiementsPourReservation(int idReservation) {
        return paiements.stream()
                .filter(p -> p.getIdReservation() == idReservation)
                .collect(Collectors.toCollection(ArrayList::new));
    }

    /**
     * Facture texte simple (pédagogique) : client, séjour, tarif, paiements enregistrés.
     */
    public String genererFactureSimple(int idReservation) throws ChampVideException {
        Reservation r = trouverReservationParId(idReservation);
        if (r == null) {
            throw new ChampVideException("Réservation introuvable pour la facture.");
        }
        Client client = gestionClient.trouverParId(r.getIdClient());
        Chambre ch = gestionChambre.trouverParNumero(r.getNumeroChambre());
        if (client == null || ch == null) {
            throw new ChampVideException("Données incomplètes pour générer la facture.");
        }
        long nuits = Math.max(1, ChronoUnit.DAYS.between(r.getDateDebut(), r.getDateFin()) + 1);
        BigDecimal totalSejour = ch.getPrixJournalier().multiply(BigDecimal.valueOf(nuits));

        StringBuilder sb = new StringBuilder();
        sb.append("========== FACTURE SIMPLE ==========\n");
        sb.append("Réservation n° ").append(r.getIdReservation()).append("\n");
        sb.append("Date d'émission : ")
                .append(LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE)).append("\n\n");
        sb.append("Client : ").append(client.getPrenom()).append(" ").append(client.getNom()).append("\n");
        sb.append("Email : ").append(client.getEmail()).append("\n\n");
        sb.append("Chambre n° ").append(ch.getNumero()).append(" — Type : ").append(ch.getType()).append("\n");
        sb.append("Séjour du ").append(r.getDateDebut()).append(" au ").append(r.getDateFin()).append("\n");
        sb.append("Nuitées (modèle inclusif) : ").append(nuits).append("\n");
        sb.append("Prix journalier : ").append(ch.getPrixJournalier()).append(" €\n");
        sb.append("Total séjour estimé : ").append(totalSejour).append(" €\n\n");
        sb.append("--- Paiements enregistrés ---\n");
        BigDecimal totalPaye = BigDecimal.ZERO;
        for (Paiement p : listerPaiementsPourReservation(idReservation)) {
            sb.append("- ").append(p.getDatePaiement()).append(" : ")
                    .append(p.getMontant()).append(" € (").append(p.getModePaiement()).append(")\n");
            totalPaye = totalPaye.add(p.getMontant());
        }
        sb.append("Total payé : ").append(totalPaye).append(" €\n");
        sb.append("====================================\n");
        return sb.toString();
    }

    /** Filtrage complémentaire : statut et/ou numéro de chambre. */
    public List<Reservation> filtrer(Statut statutFiltre, Integer numeroChambreFiltre, String texteLibre) {
        return reservations.stream()
                .filter(r -> statutFiltre == null || r.getStatut() == statutFiltre)
                .filter(r -> numeroChambreFiltre == null || r.getNumeroChambre() == numeroChambreFiltre)
                .filter(r -> {
                    if (texteLibre == null || texteLibre.trim().isEmpty()) {
                        return true;
                    }
                    String t = texteLibre.trim().toLowerCase(Locale.ROOT);
                    return String.valueOf(r.getIdReservation()).contains(t)
                            || String.valueOf(r.getIdClient()).contains(t)
                            || String.valueOf(r.getNumeroChambre()).contains(t)
                            || r.getStatut().name().toLowerCase(Locale.ROOT).contains(t);
                })
                .collect(Collectors.toCollection(ArrayList::new));
    }

    @Override
    public void ajouter(Reservation element) throws ChampVideException {
        try {
            reserver(element.getIdClient(), element.getNumeroChambre(), element.getDateDebut(),
                    element.getDateFin());
        } catch (ChambreIndisponibleException e) {
            /* L'interface {@link GestionCRUD} ne déclare que {@link ChampVideException} : conversion contrôlée. */
            throw new ChampVideException(e.getMessage());
        }
    }

    @Override
    public void modifier(Reservation element) throws ChampVideException {
        Reservation existante = trouverReservationParId(element.getIdReservation());
        if (existante == null) {
            throw new ChampVideException("Réservation introuvable.");
        }
        if (element.getDateDebut() == null || element.getDateFin() == null) {
            throw new ChampVideException("Les dates sont obligatoires.");
        }
        if (element.getDateFin().isBefore(element.getDateDebut())) {
            throw new ChampVideException("La date de fin doit être après la date de début.");
        }
        Chambre ch = gestionChambre.trouverParNumero(element.getNumeroChambre());
        if (ch == null) {
            throw new ChampVideException("Chambre introuvable.");
        }
        if (ch.isEnMaintenance()) {
            throw new ChampVideException("La chambre est en maintenance.");
        }
        if (!chambreLibre(element.getNumeroChambre(), element.getDateDebut(), element.getDateFin(),
                element.getIdReservation())) {
            throw new ChampVideException("La chambre n'est pas libre sur cette période.");
        }
        existante.setIdClient(element.getIdClient());
        existante.setNumeroChambre(element.getNumeroChambre());
        existante.setDateDebut(element.getDateDebut());
        existante.setDateFin(element.getDateFin());
        existante.setStatut(element.getStatut());
    }

    @Override
    public void supprimer(Reservation element) {
        reservations.removeIf(r -> r.getIdReservation() == element.getIdReservation());
        paiements.removeIf(p -> p.getIdReservation() == element.getIdReservation());
    }

    @Override
    public List<Reservation> lister() {
        return new ArrayList<>(reservations);
    }

    @Override
    public List<Reservation> rechercher(String critere) {
        if (critere == null || critere.trim().isEmpty()) {
            return lister();
        }
        String c = critere.trim().toLowerCase(Locale.ROOT);
        return reservations.stream()
                .filter(r -> String.valueOf(r.getIdReservation()).contains(c)
                        || String.valueOf(r.getIdClient()).contains(c)
                        || String.valueOf(r.getNumeroChambre()).contains(c)
                        || r.getStatut().name().toLowerCase(Locale.ROOT).contains(c)
                        || r.getDateDebut().toString().contains(c)
                        || r.getDateFin().toString().contains(c))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public GestionClient getGestionClient() {
        return gestionClient;
    }

    public GestionChambre getGestionChambre() {
        return gestionChambre;
    }
}
