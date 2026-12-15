package it.unicam.hackhub.exception;

/**
 * La risorsa richiesta (utente, team, hackathon, ...) non esiste.
 */
public class RisorsaNonTrovataException extends HackHubException {

    public RisorsaNonTrovataException(String messaggio) {
        super(messaggio);
    }
}
