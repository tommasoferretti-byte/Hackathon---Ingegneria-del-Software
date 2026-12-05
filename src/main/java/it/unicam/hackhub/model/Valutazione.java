package it.unicam.hackhub.model;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.util.Orologio;
import it.unicam.hackhub.util.Validazione;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Giudizio del giudice su una sottomissione, con un punteggio da 0 a 10.
 */
public class Valutazione {

    public static final int PUNTEGGIO_MINIMO = 0;
    public static final int PUNTEGGIO_MASSIMO = 10;

    private final UUID idValutazione;
    private final String giudizio;
    private final int punteggio;
    private final LocalDateTime dataValutazione;
    private final Utente giudice;

    public Valutazione(Utente giudice, String giudizio, int punteggio) {
        Validazione.richiesto(giudizio, "giudizio");
        if (!verificaPunteggio(punteggio)) {
            throw new HackHubException("Il punteggio deve essere tra " + PUNTEGGIO_MINIMO + " e " + PUNTEGGIO_MASSIMO);
        }
        this.idValutazione = UUID.randomUUID();
        this.giudice = giudice;
        this.giudizio = giudizio;
        this.punteggio = punteggio;
        this.dataValutazione = Orologio.adesso();
    }

    public static boolean verificaPunteggio(int punteggio) {
        return punteggio >= PUNTEGGIO_MINIMO && punteggio <= PUNTEGGIO_MASSIMO;
    }

    public UUID getIdValutazione() {
        return idValutazione;
    }

    public String getGiudizio() {
        return giudizio;
    }

    public int getPunteggio() {
        return punteggio;
    }

    public LocalDateTime getDataValutazione() {
        return dataValutazione;
    }

    public Utente getGiudice() {
        return giudice;
    }

    @Override
    public String toString() {
        return punteggio + "/" + PUNTEGGIO_MASSIMO + " (" + giudizio + ")";
    }
}
