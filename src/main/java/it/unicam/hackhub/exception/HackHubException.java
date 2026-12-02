package it.unicam.hackhub.exception;

/**
 * Errore di dominio: un'operazione non è consentita dalle regole della piattaforma
 * (corrisponde ai flussi alternativi dei casi d'uso).
 */
public class HackHubException extends RuntimeException {

    public HackHubException(String messaggio) {
        super(messaggio);
    }
}
