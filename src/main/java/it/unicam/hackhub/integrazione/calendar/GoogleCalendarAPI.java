package it.unicam.hackhub.integrazione.calendar;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Adaptee del pattern Adapter: simula la libreria del servizio Calendar esterno.
 * <p>
 * Lavora con date in formato testo ISO-8601 e con l'elenco delle email dei partecipanti;
 * rifiuta gli eventi che si sovrappongono a uno già prenotato.
 */
public class GoogleCalendarAPI {

    private record Evento(LocalDateTime inizio, LocalDateTime fine) {
    }

    private final List<Evento> eventi = new ArrayList<>();

    /**
     * Crea l'evento e restituisce il link della videochiamata.
     *
     * @throws IllegalStateException se lo slot è già occupato
     */
    public String createEvent(String titolo, String inizio, String fine, List<String> partecipanti) {
        LocalDateTime da = LocalDateTime.parse(inizio);
        LocalDateTime a = LocalDateTime.parse(fine);
        boolean occupato = eventi.stream().anyMatch(e -> da.isBefore(e.fine()) && a.isAfter(e.inizio()));
        if (occupato) {
            throw new IllegalStateException("slot not available");
        }
        eventi.add(new Evento(da, a));
        return "https://meet.example.com/" + UUID.randomUUID().toString().substring(0, 8);
    }
}
