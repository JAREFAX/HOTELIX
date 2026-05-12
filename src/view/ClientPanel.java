package view;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import exception.ChampVideException;
import model.Client;
import service.GestionClient;

/**
 * Panneau de gestion des clients : CRUD, affichage {@link JTable}, recherche.
 */
public class ClientPanel extends JPanel {

    private final GestionClient gestionClient;

    private final DefaultTableModel tableModel;
    private final JTable table;

    private final JTextField champId = new JTextField(6);
    private final JTextField champNom = new JTextField(12);
    private final JTextField champPrenom = new JTextField(12);
    private final JTextField champTelephone = new JTextField(12);
    private final JTextField champEmail = new JTextField(18);
    private final JTextField champRecherche = new JTextField(16);

    public ClientPanel(GestionClient gestionClient) {
        this.gestionClient = gestionClient;

        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        champId.setEditable(false);

        String[] cols = { "Id", "Nom", "Prénom", "Téléphone", "Email" };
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
                remplirDepuisSelection();
            }
        });

        add(construireFormulaire(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(construireBarreBoutons(), BorderLayout.SOUTH);

        rafraichirTableau();
    }

    private JPanel construireFormulaire() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(BorderFactory.createTitledBorder("Formulaire client"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.gridx = 0;
        gbc.gridy = 0;
        p.add(new JLabel("Id :"), gbc);
        gbc.gridx = 1;
        p.add(champId, gbc);
        gbc.gridx = 0;
        gbc.gridy = 1;
        p.add(new JLabel("Nom :"), gbc);
        gbc.gridx = 1;
        p.add(champNom, gbc);
        gbc.gridx = 0;
        gbc.gridy = 2;
        p.add(new JLabel("Prénom :"), gbc);
        gbc.gridx = 1;
        p.add(champPrenom, gbc);
        gbc.gridx = 0;
        gbc.gridy = 3;
        p.add(new JLabel("Téléphone :"), gbc);
        gbc.gridx = 1;
        p.add(champTelephone, gbc);
        gbc.gridx = 0;
        gbc.gridy = 4;
        p.add(new JLabel("Email :"), gbc);
        gbc.gridx = 1;
        p.add(champEmail, gbc);
        return p;
    }

    private JPanel construireBarreBoutons() {
        JPanel barre = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton ajouter = new JButton("Ajouter");
        ajouter.addActionListener(e -> actionAjouter());
        JButton modifier = new JButton("Modifier");
        modifier.addActionListener(e -> actionModifier());
        JButton supprimer = new JButton("Supprimer");
        supprimer.addActionListener(e -> actionSupprimer());
        JButton tout = new JButton("Afficher tous");
        tout.addActionListener(e -> {
            champRecherche.setText("");
            rafraichirTableau();
        });
        JButton rechercher = new JButton("Rechercher");
        rechercher.addActionListener(e -> rafraichirAvecCritere());

        barre.add(ajouter);
        barre.add(modifier);
        barre.add(supprimer);
        barre.add(tout);
        barre.add(new JLabel("Recherche :"));
        barre.add(champRecherche);
        barre.add(rechercher);
        return barre;
    }

    private void remplirDepuisSelection() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }
        champId.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        champNom.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        champPrenom.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        champTelephone.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        champEmail.setText(String.valueOf(tableModel.getValueAt(row, 4)));
    }

    private void viderSaufId() {
        champId.setText("");
        champNom.setText("");
        champPrenom.setText("");
        champTelephone.setText("");
        champEmail.setText("");
    }

    private void rafraichirTableau() {
        tableModel.setRowCount(0);
        for (Client c : gestionClient.lister()) {
            tableModel.addRow(new Object[] {
                    c.getIdClient(), c.getNom(), c.getPrenom(), c.getTelephone(), c.getEmail()
            });
        }
    }

    private void rafraichirAvecCritere() {
        tableModel.setRowCount(0);
        for (Client c : gestionClient.rechercher(champRecherche.getText())) {
            tableModel.addRow(new Object[] {
                    c.getIdClient(), c.getNom(), c.getPrenom(), c.getTelephone(), c.getEmail()
            });
        }
    }

    private void actionAjouter() {
        try {
            Client c = new Client(0, champNom.getText(), champPrenom.getText(), champTelephone.getText(),
                    champEmail.getText());
            gestionClient.ajouter(c);
            rafraichirTableau();
            viderSaufId();
            JOptionPane.showMessageDialog(this, "Client ajouté.", "Succès", JOptionPane.INFORMATION_MESSAGE);
        } catch (ChampVideException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actionModifier() {
        try {
            int id = Integer.parseInt(champId.getText().trim());
            Client c = new Client(id, champNom.getText(), champPrenom.getText(), champTelephone.getText(),
                    champEmail.getText());
            gestionClient.modifier(c);
            rafraichirTableau();
            JOptionPane.showMessageDialog(this, "Client modifié.", "Succès", JOptionPane.INFORMATION_MESSAGE);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un client dans le tableau ou renseignez un Id valide.",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        } catch (ChampVideException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actionSupprimer() {
        try {
            int id = Integer.parseInt(champId.getText().trim());
            int rep = JOptionPane.showConfirmDialog(this, "Supprimer ce client ?", "Confirmation",
                    JOptionPane.YES_NO_OPTION);
            if (rep != JOptionPane.YES_OPTION) {
                return;
            }
            gestionClient.supprimer(new Client(id, "", "", "", ""));
            rafraichirTableau();
            viderSaufId();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Sélectionnez un client à supprimer.", "Erreur",
                    JOptionPane.ERROR_MESSAGE);
        }
    }
}
