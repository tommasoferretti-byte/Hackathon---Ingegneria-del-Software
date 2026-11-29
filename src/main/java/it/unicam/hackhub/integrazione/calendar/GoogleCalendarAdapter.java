package it.unicam.hackhub.integrazione.calendar;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.Call;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Adapter del pattern Adapter: implementa {@link CalendarService} convertendo i dati della
 * piattaforma nel formato richiesto da {@link GoogleCalendarAPI} e creando la {@link Call}
 * con il link restituito.
 */
public class GoogleCalendarAdapter implements CalendarService {

    private final GoogleCalendarAPI api;

    public GoogleCalendarAdapter(GoogleCalendarAPI api) {
        this.api = api;
    }

    @Override
    public Call prenotaSlot(Utente mentore, Team team, LocalDateTime dataOra, int durataMinuti) {
        List<String> partecipanti = new ArrayList<>();
        partecipanti.add(mentore.getEmail());
        team.getMembri().forEach(m -> partecipanti.add(m.getEmail()));
        String titolo = "HackHub - supporto al team " + team.getNome();
        try {
            String link = api.createEvent(titolo, dataOra.toString(), dataOra.plusMinutes(durataMinuti).toString(), partecipanti);
            return new Call(dataOra, durataMinuti, link);
        } catch (IllegalStateException e) {
            throw new HackHubException("Lo slot del " + dataOra + " non è disponibile");
        }
    }
}
