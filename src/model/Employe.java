package model;

/**
 * Employé de l'hôtel : autre spécialisation de {@link Personne} (héritage / polymorphisme).
 */
public class Employe extends Personne {

    private int idEmploye;
    private String poste;

    public Employe(int idEmploye, String nom, String prenom, String telephone, String email, String poste) {
        super(nom, prenom, telephone, email);
        this.idEmploye = idEmploye;
        this.poste = poste;
    }

    public int getIdEmploye() {
        return idEmploye;
    }

    public void setIdEmploye(int idEmploye) {
        this.idEmploye = idEmploye;
    }

    public String getPoste() {
        return poste;
    }

    public void setPoste(String poste) {
        this.poste = poste;
    }

    @Override
    public String getRole() {
        return "Employé";
    }

    @Override
    public int getIdentifiantMetier() {
        return idEmploye;
    }

    @Override
    public String toString() {
        return super.toString() + " - " + poste;
    }
}
