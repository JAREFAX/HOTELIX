package view;

import java.awt.BorderLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingConstants;
import javax.swing.UIManager;

import service.GestionChambre;
import service.GestionClient;
import service.GestionReservation;

/**
 * Fenêtre principale : navigation par onglets (interface structurée et lisible).
 */
public class MainFrame extends JFrame {

    public MainFrame(GestionClient gestionClient, GestionChambre gestionChambre,
            GestionReservation gestionReservation) {
        super("Gestion d'un hôtel");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1024, 680);
        setLocationRelativeTo(null);

        JPanel entete = new JPanel(new BorderLayout());
        JLabel titre = new JLabel("Application de gestion hôtelière", SwingConstants.CENTER);
        titre.setFont(titre.getFont().deriveFont(Font.BOLD, 18f));
        entete.add(titre, BorderLayout.CENTER);
        entete.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JTabbedPane onglets = new JTabbedPane();
        onglets.addTab("Clients", new ClientPanel(gestionClient));
        onglets.addTab("Chambres", new ChambrePanel(gestionChambre, gestionReservation));
        onglets.addTab("Réservations & paiements", new ReservationPanel(gestionReservation));

        setLayout(new BorderLayout());
        add(entete, BorderLayout.NORTH);
        add(onglets, BorderLayout.CENTER);
    }

    /** Applique un look & feel moderne si disponible. */
    public static void appliquerLookModerne() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    return;
                }
            }
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
                /* dernier recours : L&F par défaut */
            }
        }
    }
}
