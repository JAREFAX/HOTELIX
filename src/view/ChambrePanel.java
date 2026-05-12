package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import exception.ChampVideException;
import model.Chambre;
import service.GestionChambre;
import service.GestionReservation;

/**
 * Panneau de gestion des chambres : formulaire, {@link JTable}, actions CRUD et vérification de disponibilité.
 */
public class ChambrePanel extends JPanel {

    private final GestionChambre gestionChambre;
    private final GestionReservation gestionReservation;

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField champNumero = new JTextField(8);
    private final JTextField champType = new JTextField(12);
    private final JTextField champPrix = new JTextField(8);
    private final JCheckBox caseMaintenance = new JCheckBox("En maintenance");
    private final JTextField champRecherche = new JTextField(16);

    private final JTextField champDispoNumero = new JTextField(6);
    private final JTextField champDispoDebut = new JTextField(10);
    private final JTextField champDispoFin = new JTextField(10);

    public ChambrePanel(GestionChambre gestionChambre, GestionReservation gestionReservation) {
        this.gestionChambre = gestionChambre;
        this.gestionReservation = gestionReservation;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        String[] cols = { "Numéro", "Type", "Prix / nuit (€)", "Maintenance" };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                remplirFormulaireDepuisSelection();
            }
        });

        add(construireFormulaire(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(construireBarreBoutons(), BorderLayout.SOUTH);

        rafraichirTableau();
    }

    private JPanel construireFormulaire() {
        JPanel panneau = new JPanel(new GridBagLayout());
        panneau.setBorder(BorderFactory.createTitledBorder("Saisie chambre"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0;
        gbc.gridy = 0;
        panneau.add(new JLabel("Numéro :"), gbc);
        gbc.gridx = 1;
        panneau.add(champNumero, gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        panneau.add(new JLabel("Type :"), gbc);
        gbc.gridx = 1;
        panneau.add(champType, gbc);
        gbc.gridx = 0;
        gbc.gridy = 2;
        panneau.add(new JLabel("Prix journalier (€) :"), gbc);
        gbc.gridx = 1;
        panneau.add(champPrix, gbc);
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        panneau.add(caseMaintenance, gbc);

        JPanel dispo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        dispo.setBorder(BorderFactory.createTitledBorder("Vérifier disponibilité (dates AAAA-MM-JJ)"));
        dispo.add(new JLabel("N° ch."));
        dispo.add(champDispoNumero);
        dispo.add(new JLabel("Du"));
        dispo.add(champDispoDebut);
        dispo.add(new JLabel("au"));
        dispo.add(champDispoFin);

        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        panneau.add(dispo, gbc);

        return panneau;
    }

    private JPanel construireBarreBoutons() {
        JPanel barre = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton ajouter = new JButton("Ajouter");
        ajouter.addActionListener(e -> actionAjouter());
        JButton modifier = new JButton("Modifier");
        modifier.addActionListener(e -> actionModifier());
        JButton supprimer = new JButton("Supprimer");
        supprimer.addActionListener(e -> actionSupprimer());
        JButton rafraichir = new JButton("Afficher toutes");
        rafraichir.addActionListener(e -> {
            champRecherche.setText("");
            rafraichirTableau();
        });
        JButton rechercher = new JButton("Rechercher");
        rechercher.addActionListener(e -> rafraichirTableauAvecCritere());
        JButton verifier = new JButton("Vérifier disponibilité");
        verifier.addActionListener(e -> actionVerifierDisponibilite());

        barre.add(ajouter);
        barre.add(modifier);
        barre.add(supprimer);
        barre.add(rafraichir);
        barre.add(new JLabel("Critère :"));
        barre.add(champRecherche);
        barre.add(rechercher);
        barre.add(verifier);
        return barre;
    }

    private void remplirFormulaireDepuisSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        champNumero.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        champType.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        champPrix.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        caseMaintenance.setSelected("Oui".equals(tableModel.getValueAt(row, 3)));
    }

    private void viderFormulaire() {
        champNumero.setText("");
        champType.setText("");
        champPrix.setText("");
        caseMaintenance.setSelected(false);
    }

    private void rafraichirTableau() {
        tableModel.setRowCount(0);
        for (Chambre c : gestionChambre.lister()) {
            tableModel.addRow(new Object[] {
                    c.getNumero(),
                    c.getType(),
                    c.getPrixJournalier().toPlainString(),
                    c.isEnMaintenance() ? "Oui" : "Non"
            });
        }
    }

    private void rafraichirTableauAvecCritere() {
        tableModel.setRowCount(0);
        for (Chambre c : gestionChambre.rechercher(champRecherche.getText())) {
            tableModel.addRow(new Object[] {
                    c.getNumero(),
                    c.getType(),
                    c.getPrixJournalier().toPlainString(),
                    c.isEnMaintenance() ? "Oui" : "Non"
            });
        }
    }

    private int lireEntierPositif(JTextField champ, String libelle) throws ChampVideException {
        try {
            int v = Integer.parseInt(champ.getText().trim());
            if (v <= 0) {
                throw new ChampVideException(libelle + " doit être un entier strictement positif.");
            }
            return v;
        } catch (NumberFormatException ex) {
            throw new ChampVideException(libelle + " invalide.");
        }
    }

    private BigDecimal lirePrix() throws ChampVideException {
        try {
            return new BigDecimal(champPrix.getText().trim().replace(',', '.'));
        } catch (Exception ex) {
            throw new ChampVideException("Prix invalide.");
        }
    }

    private void actionAjouter() {
        try {
            int numero = lireEntierPositif(champNumero, "Le numéro de chambre");
            Chambre ch = new Chambre(numero, champType.getText(), lirePrix(), caseMaintenance.isSelected());
            gestionChambre.ajouter(ch);
            rafraichirTableau();
            viderFormulaire();
            JOptionPane.showMessageDialog(this, "Chambre ajoutée.", "Succès", JOptionPane.INFORMATION_MESSAGE);
        } catch (ChampVideException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur de saisie", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actionModifier() {
        try {
            int numero = lireEntierPositif(champNumero, "Le numéro de chambre");
            Chambre ch = new Chambre(numero, champType.getText(), lirePrix(), caseMaintenance.isSelected());
            gestionChambre.modifier(ch);
            rafraichirTableau();
            JOptionPane.showMessageDialog(this, "Chambre mise à jour.", "Succès", JOptionPane.INFORMATION_MESSAGE);
        } catch (ChampVideException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur de saisie", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actionSupprimer() {
        try {
            int numero = lireEntierPositif(champNumero, "Le numéro de chambre");
            int rep = JOptionPane.showConfirmDialog(this,
                    "Confirmer la suppression de la chambre n° " + numero + " ?",
                    "Confirmation", JOptionPane.YES_NO_OPTION);
            if (rep != JOptionPane.YES_OPTION) {
                return;
            }
            gestionChambre.supprimer(new Chambre(numero, "", BigDecimal.ZERO, false));
            rafraichirTableau();
            viderFormulaire();
        } catch (ChampVideException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur de saisie", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actionVerifierDisponibilite() {
        try {
            int numero = Integer.parseInt(champDispoNumero.getText().trim());
            LocalDate debut = LocalDate.parse(champDispoDebut.getText().trim());
            LocalDate fin = LocalDate.parse(champDispoFin.getText().trim());
            boolean ok = gestionReservation.verifierDisponibilite(numero, debut, fin);
            JOptionPane.showMessageDialog(this,
                    ok ? "La chambre est disponible sur cette période." : "La chambre n'est pas disponible.",
                    "Disponibilité", ok ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(this, "Format de date invalide (AAAA-MM-JJ).", "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
