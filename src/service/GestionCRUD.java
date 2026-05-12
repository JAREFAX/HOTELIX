package service;

import java.util.List;

import exception.ChampVideException;

/**
 * Interface générique CRUD + recherche (généricité et contrat commun des services métier).
 *
 * @param <T> type d'entité géré
 */
public interface GestionCRUD<T> {

    void ajouter(T element) throws ChampVideException;

    void modifier(T element) throws ChampVideException;

    void supprimer(T element);

    List<T> lister();

    List<T> rechercher(String critere);
}
