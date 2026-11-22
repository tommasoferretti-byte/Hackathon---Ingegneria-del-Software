package it.unicam.hackhub.exception;

/**
 * L'utente non ha il ruolo o l'incarico necessario per eseguire l'operazione.
 */
public class AccessoNegatoException extends HackHubException {

    public AccessoNegatoException(String messaggio) {
        super(messaggio);
    }
}
