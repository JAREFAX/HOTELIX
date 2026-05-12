package exception;

/**
 * Exception levée lorsqu'une chambre ne peut pas être réservée
 * (déjà occupée sur la période demandée ou marquée indisponible).
 */
public class ChambreIndisponibleException extends Exception {

    public ChambreIndisponibleException(String message) {
        super(message);
    }
}
