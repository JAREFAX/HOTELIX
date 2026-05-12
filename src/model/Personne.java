package model;

/**
 * Représente une personne liée à l'hôtel (client ou employé).
 * Classe abstraite : factorise les attributs communs et impose un comportement polymorphe.
 */
public abstract class Personne {

    private String nom;
    private String prenom;
    private String telephone;
    private String email;

    public Personne(String nom, String prenom, String telephone, String email) {
        this.nom = nom;
        this.prenom = prenom;
        this.telephone = telephone;
        this.email = email;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Libellé du rôle pour affichage (polymorphisme : chaque sous-classe précise son rôle).
     */
    public abstract String getRole();

    /**
     * Identifiant métier affichable (polymorphisme).
     */
    public abstract int getIdentifiantMetier();

    @Override
    public String toString() {
        return prenom + " " + nom + " (" + getRole() + ")";
    }
}
