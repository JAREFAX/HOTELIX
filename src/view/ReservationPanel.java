package view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import exception.ChambreIndisponibleException;
import exception.ChampVideException;
import model.Reservation;
import model.Reservation.Statut;
import service.GestionReservation;

/**
 * Panneau réservations + paiements + facture, avec filtrage et {@link JTable}.
 */
public class ReservationPanel extends JPanel {

    private final GestionReservation gestionReservation;

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField champIdRes = new JTextField(6);
    private final JTextField champIdClient = new JTextField(6);
    private final JTextField champNumCh = new JTextField(6);
    private final JTextField champDebut = new JTextField(10);
    private final JTextField champFin = new JTextField(10);

    private final JComboBox<String> comboStatutForm = new JComboBox<>(new String[] { "CONFIRMEE", "ANNULEE" });

    private final JTextField champCritere = new JTextField(12);
    private final JComboBox<String> comboFiltreStatut = new JComboBox<>(new String[] { "TOUS", "CONFIRMEE", "ANNULEE" });
    private final JTextField champFiltreNumCh = new JTextField(6);

    private final JTextField champPayResId = new JTextField(6);
    private final JTextField champPayMontant = new JTextField(8);
    private final JTextField champPayDate = new JTextField(10);
    private final JComboBox<String> comboPayMode = new JComboBox<>(new String[] { "ESPECES", "CARTE", "VIREMENT" });

    public ReservationPanel(GestionReservation gestionReservation) {
        this.gestionReservation = gestionReservation;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        champIdRes.setEditable(false);

        String[] cols = { "Id rés.", "Id client", "N° chambre", "Début", "Fin", "Statut" };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setPreferredScrollableViewportSize(new Dimension(700, 220));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                remplirDepuisSelection();
            }
        });

        add(construireHaut(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(construireBas(), BorderLayout.SOUTH);

        rafraichirTableauComplet();
    }

    private JPanel construireHaut() {
        JPanel wrap = new JPanel(new BorderLayout(4, 4));

        JPanel formRes = new JPanel(new GridBagLayout());
        formRes.setBorder(BorderFactory.createTitledBorder("Réservation"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 3, 3, 3);
        gbc.anchor = GridBagConstraints.WEST;
        int y = 0;
        gbc.gridx = 0;
        gbc.gridy = y;
        formRes.add(new JLabel("Id réservation :"), gbc);
        gbc.gridx = 1;
        formRes.add(champIdRes, gbc);
        gbc.gridx = 0;
        gbc.gridy = ++y;
        formRes.add(new JLabel("Id client :"), gbc);
        gbc.gridx = 1;
        formRes.add(champIdClient, gbc);
        gbc.gridx = 0;
        gbc.gridy = ++y;
        formRes.add(new JLabel("N° chambre :"), gbc);
        gbc.gridx = 1;
        formRes.add(champNumCh, gbc);
        gbc.gridx = 0;
        gbc.gridy = ++y;
        formRes.add(new JLabel("Date début (AAAA-MM-JJ) :"), gbc);
        gbc.gridx = 1;
        formRes.add(champDebut, gbc);
        gbc.gridx = 0;
        gbc.gridy = ++y;
        formRes.add(new JLabel("Date fin (AAAA-MM-JJ) :"), gbc);
        gbc.gridx = 1;
        formRes.add(champFin, gbc);
        gbc.gridx = 0;
        gbc.gridy = ++y;
        formRes.add(new JLabel("Statut (modif.) :"), gbc);
        gbc.gridx = 1;
        formRes.add(comboStatutForm, gbc);

        JPanel filtres = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtres.setBorder(BorderFactory.createTitledBorder("Recherche / filtrage"));
        filtres.add(new JLabel("Texte libre :"));
        filtres.add(champCritere);
        filtres.add(new JLabel("Statut :"));
        filtres.add(comboFiltreStatut);
        filtres.add(new JLabel("N° chambre :"));
        filtres.add(champFiltreNumCh);
        JButton btnFiltrer = new JButton("Appliquer filtres");
        btnFiltrer.addActionListener(e -> actionFiltrer());
        filtres.add(btnFiltrer);
        JButton btnTout = new JButton("Tout afficher");
        btnTout.addActionListener(e -> rafraichirTableauComplet());
        filtres.add(btnTout);
        JButton btnRecherche = new JButton("Recherche simple");
        btnRecherche.addActionListener(e -> actionRechercheSimple());
        filtres.add(btnRecherche);

        wrap.add(formRes, BorderLayout.NORTH);
        wrap.add(filtres, BorderLayout.SOUTH);
        return wrap;
    }

    private JPanel construireBas() {
        JPanel barre = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton reserver = new JButton("Réserver");
        reserver.addActionListener(e -> actionReserver());
        JButton modifier = new JButton("Modifier");
        modifier.addActionListener(e -> actionModifier());
        JButton annuler = new JButton("Annuler réservation");
        annuler.addActionListener(e -> actionAnnuler());
        JButton supprimer = new JButton("Supprimer");
        supprimer.addActionListener(e -> actionSupprimer());

        barre.add(reserver);
        barre.add(modifier);
        barre.add(annuler);
        barre.add(supprimer);

        JPanel pay = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pay.setBorder(BorderFactory.createTitledBorder("Paiements & facture"));
        pay.add(new JLabel("Id réservation :"));
        pay.add(champPayResId);
        pay.add(new JLabel("Montant (€) :"));
        pay.add(champPayMontant);
        pay.add(new JLabel("Date :"));
        pay.add(champPayDate);
        pay.add(new JLabel("Mode :"));
        pay.add(comboPayMode);
        JButton addPay = new JButton("Ajouter paiement");
        addPay.addActionListener(e -> actionAjouterPaiement());
        JButton facture = new JButton("Générer facture");
        facture.addActionListener(e -> actionFacture());
        pay.add(addPay);
        pay.add(facture);

        JPanel sud = new JPanel(new BorderLayout());
        sud.add(barre, BorderLayout.NORTH);
        sud.add(pay, BorderLayout.SOUTH);
        return sud;
    }

    private void remplirDepuisSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        champIdRes.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        champIdClient.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        champNumCh.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        champDebut.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        champFin.setText(String.valueOf(tableModel.getValueAt(row, 4)));
        String st = String.valueOf(tableModel.getValueAt(row, 5));
        comboStatutForm.setSelectedItem(st);
        champPayResId.setText(String.valueOf(tableModel.getValueAt(row, 0)));
    }

    private Statut mapComboStatutFiltre() {
        String s = (String) comboFiltreStatut.getSelectedItem();
        if ("TOUS".equals(s)) {
            return null;
        }
        return Statut.valueOf(s);
    }

    private Integer parseIntegerOuNull(String texte) {
        if (texte == null || texte.trim().isEmpty()) {
            return null;
        }
        return Integer.valueOf(texte.trim());
    }

    private void remplirTableau(java.util.List<Reservation> liste) {
        tableModel.setRowCount(0);
        for (Reservation r : liste) {
            tableModel.addRow(new Object[] {
                    r.getIdReservation(),
                    r.getIdClient(),
                    r.getNumeroChambre(),
                    r.getDateDebut().toString(),
                    r.getDateFin().toString(),
                    r.getStatut().name()
            });
        }
    }

    private void rafraichirTableauComplet() {
        remplirTableau(gestionReservation.lister());
    }

    private void actionRechercheSimple() {
        remplirTableau(gestionReservation.rechercher(champCritere.getText()));
    }

    private void actionFiltrer() {
        Statut st = mapComboStatutFiltre();
        Integer num = null;
        try {
            num = parseIntegerOuNull(champFiltreNumCh.getText());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Numéro de chambre filtre invalide.", "Erreur",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        remplirTableau(gestionReservation.filtrer(st, num, champCritere.getText()));
    }

    private void actionReserver() {
        try {
            int idClient = Integer.parseInt(champIdClient.getText().trim());
            int num = Integer.parseInt(champNumCh.getText().trim());
            LocalDate d1 = LocalDate.parse(champDebut.getText().trim());
            LocalDate d2 = LocalDate.parse(champFin.getText().trim());
            gestionReservation.reserver(idClient, num, d1, d2);
            rafraichirTableauComplet();
            JOptionPane.showMessageDialog(this, "Réservation enregistrée.", "Succès",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (ChambreIndisponibleException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Chambre indisponible", JOptionPane.ERROR_MESSAGE);
        } catch (ChampVideException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (DateTimeParseException | NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Vérifiez les formats numériques et dates (AAAA-MM-JJ).", "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actionModifier() {
        try {
            int id = Integer.parseInt(champIdRes.getText().trim());
            int idClient = Integer.parseInt(champIdClient.getText().trim());
            int num = Integer.parseInt(champNumCh.getText().trim());
            LocalDate d1 = LocalDate.parse(champDebut.getText().trim());
            LocalDate d2 = LocalDate.parse(champFin.getText().trim());
            Statut st = Statut.valueOf((String) comboStatutForm.getSelectedItem());
            Reservation r = new Reservation(id, idClient, num, d1, d2, st);
            gestionReservation.modifier(r);
            rafraichirTableauComplet();
            JOptionPane.showMessageDialog(this, "Réservation mise à jour.", "Succès",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (ChampVideException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Saisie invalide ou réservation introuvable.", "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actionAnnuler() {
        try {
            int id = Integer.parseInt(champIdRes.getText().trim());
            int rep = JOptionPane.showConfirmDialog(this, "Annuler cette réservation ?", "Confirmation",
                    JOptionPane.YES_NO_OPTION);
            if (rep != JOptionPane.YES_OPTION) {
                return;
            }
            gestionReservation.annulerReservation(id);
            rafraichirTableauComplet();
        } catch (ChampVideException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Id réservation invalide.", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actionSupprimer() {
        try {
            int id = Integer.parseInt(champIdRes.getText().trim());
            int rep = JOptionPane.showConfirmDialog(this, "Supprimer définitivement cette réservation ?", "Confirmation",
                    JOptionPane.YES_NO_OPTION);
            if (rep != JOptionPane.YES_OPTION) {
                return;
            }
            gestionReservation.supprimer(new Reservation(id, 0, 0, LocalDate.now(), LocalDate.now(), Statut.ANNULEE));
            rafraichirTableauComplet();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Sélectionnez une réservation valide.", "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actionAjouterPaiement() {
        try {
            int idRes = Integer.parseInt(champPayResId.getText().trim());
            BigDecimal montant = new BigDecimal(champPayMontant.getText().trim().replace(',', '.'));
            LocalDate d = LocalDate.parse(champPayDate.getText().trim());
            String mode = (String) comboPayMode.getSelectedItem();
            gestionReservation.ajouterPaiement(idRes, montant, d, mode);
            JOptionPane.showMessageDialog(this, "Paiement enregistré.", "Succès", JOptionPane.INFORMATION_MESSAGE);
        } catch (ChampVideException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Montant, date ou id réservation invalide.", "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actionFacture() {
        try {
            int idRes = Integer.parseInt(champPayResId.getText().trim());
            String texte = gestionReservation.genererFactureSimple(idRes);
            JTextArea zone = new JTextArea(texte, 18, 42);
            zone.setEditable(false);
            JOptionPane.showMessageDialog(this, new JScrollPane(zone), "Facture simple",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (ChampVideException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Id réservation invalide.", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
