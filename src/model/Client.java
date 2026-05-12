package model;

/**
 * Client de l'hôtel : hérite de {@link Personne} (héritage / polymorphisme).
 */
public class Client extends Personne {

    private int idClient;

    public Client(int idClient, String nom, String prenom, String telephone, String email) {
        super(nom, prenom, telephone, email);
        this.idClient = idClient;
    }

    public int getIdClient() {
        return idClient;
    }

    public void setIdClient(int idClient) {
        this.idClient = idClient;
    }

    @Override
    public String getRole() {
        return "Client";
    }

    @Override
    public int getIdentifiantMetier() {
        return idClient;
    }
}
