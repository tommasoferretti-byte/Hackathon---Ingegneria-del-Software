package it.unicam.hackhub.integrazione.calendar;

import it.unicam.hackhub.model.Utente;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Interfaccia attesa dalla piattaforma per prenotare le call (Target del pattern Adapter).
 */
public interface CalendarService {

    /** Prenota lo slot e restituisce il link della call, oppure {@code null} se lo slot non è disponibile. */
    String prenotaSlot(LocalDateTime dataOra, int durataMinuti, List<Utente> partecipanti);
}
