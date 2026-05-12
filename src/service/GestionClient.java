package service;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import exception.ChampVideException;
import model.Client;

/**
 * Service de gestion des clients (stockage en mémoire via {@link ArrayList}).
 */
public class GestionClient implements GestionCRUD<Client> {

    private final ArrayList<Client> clients = new ArrayList<>();
    private int prochainId = 1;

    private static void verifierNonVide(String valeur, String nomChamp) throws ChampVideException {
        if (valeur == null || valeur.trim().isEmpty()) {
            throw new ChampVideException("Le champ \"" + nomChamp + "\" est obligatoire.");
        }
    }

    @Override
    public void ajouter(Client client) throws ChampVideException {
        verifierNonVide(client.getNom(), "Nom");
        verifierNonVide(client.getPrenom(), "Prénom");
        verifierNonVide(client.getTelephone(), "Téléphone");
        verifierNonVide(client.getEmail(), "Email");
        client.setIdClient(prochainId++);
        clients.add(client);
    }

    @Override
    public void modifier(Client client) throws ChampVideException {
        verifierNonVide(client.getNom(), "Nom");
        verifierNonVide(client.getPrenom(), "Prénom");
        verifierNonVide(client.getTelephone(), "Téléphone");
        verifierNonVide(client.getEmail(), "Email");
        for (int i = 0; i < clients.size(); i++) {
            if (clients.get(i).getIdClient() == client.getIdClient()) {
                clients.set(i, client);
                return;
            }
        }
    }

    @Override
    public void supprimer(Client client) {
        clients.removeIf(c -> c.getIdClient() == client.getIdClient());
    }

    @Override
    public List<Client> lister() {
        return new ArrayList<>(clients);
    }

    @Override
    public List<Client> rechercher(String critere) {
        if (critere == null || critere.trim().isEmpty()) {
            return lister();
        }
        String c = critere.trim().toLowerCase(Locale.ROOT);
        return clients.stream()
                .filter(cl -> String.valueOf(cl.getIdClient()).contains(c)
                        || cl.getNom().toLowerCase(Locale.ROOT).contains(c)
                        || cl.getPrenom().toLowerCase(Locale.ROOT).contains(c)
                        || cl.getTelephone().toLowerCase(Locale.ROOT).contains(c)
                        || cl.getEmail().toLowerCase(Locale.ROOT).contains(c))
                .collect(Collectors.toCollection(ArrayList::new));
    }

    public Client trouverParId(int idClient) {
        return clients.stream().filter(c -> c.getIdClient() == idClient).findFirst().orElse(null);
    }
}
