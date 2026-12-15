package it.unicam.hackhub.integrazione.calendar;

import it.unicam.hackhub.model.Utente;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Adapter: traduce la richiesta della piattaforma (data, durata, partecipanti) nella chiamata
 * all'API del calendario esterno (inizio, fine, email degli invitati).
 */
@Component
public class GoogleCalendarAdapter implements CalendarService {

    private final GoogleCalendarAPI api;

    public GoogleCalendarAdapter(GoogleCalendarAPI api) {
        this.api = api;
    }

    @Override
    public String prenotaSlot(LocalDateTime dataOra, int durataMinuti, List<Utente> partecipanti) {
        List<String> invitati = partecipanti.stream().map(Utente::getEmail).toList();
        return api.createEvent(dataOra, dataOra.plusMinutes(durataMinuti), invitati);
    }
}
