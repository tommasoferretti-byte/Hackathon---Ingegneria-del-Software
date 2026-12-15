package it.unicam.hackhub.exception;

/**
 * L'operazione richiede un utente autenticato, ma la richiesta non ha una sessione valida.
 */
public class NonAutenticatoException extends AccessoNegatoException {

    public NonAutenticatoException(String messaggio) {
        super(messaggio);
    }
}
