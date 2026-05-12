package exception;

/**
 * Exception levée lorsqu'un champ obligatoire est vide ou ne contient que des espaces.
 */
public class ChampVideException extends Exception {

    public ChampVideException(String message) {
        super(message);
    }
}
