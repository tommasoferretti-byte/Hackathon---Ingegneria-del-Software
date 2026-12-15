package it.unicam.hackhub.integrazione.calendar;

import it.unicam.hackhub.util.Orologio;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Simulazione del servizio Calendar esterno, con un'interfaccia diversa da quella della
 * piattaforma (Adaptee del pattern Adapter). Rifiuta gli eventi nel passato o sovrapposti.
 */
public class GoogleCalendarAPI {

    private record Evento(LocalDateTime inizio, LocalDateTime fine) {
    }

    private final List<Evento> eventi = new ArrayList<>();

    /** Crea l'evento e restituisce il link della videochiamata, oppure {@code null} se l'orario non è libero. */
    public String createEvent(LocalDateTime inizio, LocalDateTime fine, List<String> invitati) {
        if (inizio.isBefore(Orologio.adesso())
                || eventi.stream().anyMatch(e -> inizio.isBefore(e.fine()) && fine.isAfter(e.inizio()))) {
            return null;
        }
        eventi.add(new Evento(inizio, fine));
        return "https://meet.google.com/" + UUID.randomUUID().toString().substring(0, 12);
    }
}
