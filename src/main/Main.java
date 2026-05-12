package main;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import javax.swing.SwingUtilities;

import model.Client;
import model.Employe;
import model.Personne;
import model.Chambre;
import service.GestionChambre;
import service.GestionClient;
import service.GestionReservation;
import view.MainFrame;

/**
 * Point d'entrée : assemble les services, démontre le polymorphisme sur {@link Personne}, lance l'IHM.
 */
public class Main {

    /**
     * Affiche des fiches synthétiques en utilisant le polymorphisme ({@link Personne}).
     */
    private static void afficherPolymorphismeDemo() {
        List<Personne> personnes = new ArrayList<>();
        personnes.add(new Client(1, "Benali", "Sara", "0612345678", "sara.b@mail.com"));
        personnes.add(new Employe(1, "Kadi", "Youssef", "0698765432", "y.kadi@hotel.com", "Réceptionniste"));
        for (Personne p : personnes) {
            System.out.println("[Démo polymorphisme] " + p + " | rôle=" + p.getRole() + " | id métier="
                    + p.getIdentifiantMetier());
        }
    }

    private static void chargerDonneesExemple(GestionClient clients, GestionChambre chambres) {
        try {
            clients.ajouter(new Client(0, "Benali", "Sara", "0612345678", "sara.b@mail.com"));
            clients.ajouter(new Client(0, "Martin", "Luc", "0622223333", "luc.m@mail.com"));
            chambres.ajouter(new Chambre(101, "Simple", new BigDecimal("70.00"), false));
            chambres.ajouter(new Chambre(102, "Double", new BigDecimal("95.00"), false));
            chambres.ajouter(new Chambre(201, "Suite", new BigDecimal("160.00"), false));
        } catch (Exception e) {
            System.err.println("Données exemple non chargées : " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        afficherPolymorphismeDemo();

        GestionClient gestionClient = new GestionClient();
        GestionChambre gestionChambre = new GestionChambre();
        GestionReservation gestionReservation = new GestionReservation(gestionClient, gestionChambre);

        chargerDonneesExemple(gestionClient, gestionChambre);

        SwingUtilities.invokeLater(() -> {
            MainFrame.appliquerLookModerne();
            MainFrame fenetre = new MainFrame(gestionClient, gestionChambre, gestionReservation);
            fenetre.setVisible(true);
        });
    }
}
