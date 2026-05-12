package service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import exception.ChampVideException;
import model.Chambre;

/**
 * Service de gestion des chambres.
 */
public class GestionChambre implements GestionCRUD<Chambre> {

    private final ArrayList<Chambre> chambres = new ArrayList<>();

    private static void verifierNonVide(String valeur, String nomChamp) throws ChampVideException {
        if (valeur == null || valeur.trim().isEmpty()) {
            throw new ChampVideException("Le champ \"" + nomChamp + "\" est obligatoire.");
        }
    }

    @Override
    public void ajouter(Chambre chambre) throws ChampVideException {
        verifierNonVide(chambre.getType(), "Type");
        if (chambre.getPrixJournalier() == null || chambre.getPrixJournalier().compareTo(BigDecimal.ZERO) < 0) {
            throw new ChampVideException("Le prix journalier doit être renseigné et positif.");
        }
        if (chambres.stream().anyMatch(c -> c.getNumero() == chambre.getNumero())) {
            throw new ChampVideException("Une chambre avec ce numéro existe déjà.");
        }
        chambres.add(chambre);
    }

    @Override
    public void modifier(Chambre chambre) throws ChampVideException {
        verifierNonVide(chambre.getType(), "Type");
        if (chambre.getPrixJournalier() == null || chambre.getPrixJournalier().compareTo(BigDecimal.ZERO) < 0) {
            throw new ChampVideException("Le prix journalier doit être renseigné et positif.");
        }
        for (int i = 0; i < chambres.size(); i++) {
            if (chambres.get(i).getNumero() == chambre.getNumero()) {
                chambres.set(i, chambre);
                return;
            }
        }
        throw new ChampVideException("Aucune chambre avec ce numéro à modifier.");
    }

    @Override
    public void supprimer(Chambre chambre) {
        chambres.removeIf(c -> c.getNumero() == chambre.getNumero());
    }

    @Override
    public List<Chambre> lister() {
        return new ArrayList<>(chambres);
    }

    @Override
    public List<Chambre> rechercher(String critere) {
        if (critere == null || critere.trim().isEmpty()) {
            return lister();
        }
        String c = critere.trim().toLowerCase(Locale.ROOT);
        return chambres.stream()
                .filter(ch -> String.valueOf(ch.getNumero()).contains(c)
                        || ch.getType().toLowerCase(Locale.ROOT).contains(c))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public Chambre trouverParNumero(int numero) {
        return chambres.stream().filter(ch -> ch.getNumero() == numero).findFirst().orElse(null);
    }
}
