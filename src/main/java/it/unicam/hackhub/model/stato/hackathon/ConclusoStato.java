package it.unicam.hackhub.model.stato.hackathon;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Iscrizione;
import it.unicam.hackhub.model.Sottomissione;
import it.unicam.hackhub.model.Team;

/**
 * Stato finale CONCLUSO: nessuna operazione è più consentita.
 */
public class ConclusoStato implements StatoHackathon {

    @Override
    public Iscrizione iscriviTeam(Hackathon hackathon, Team team) {
        throw new HackHubException("L'hackathon è concluso");
    }

    @Override
    public Sottomissione inviaSottomissione(Hackathon hackathon, Iscrizione iscrizione,
                                            String titolo, String descrizione, String link) {
        throw new HackHubException("L'hackathon è concluso");
    }

    @Override
    public void avanza(Hackathon hackathon) {
        throw new HackHubException("L'hackathon è già concluso: non esiste uno stato successivo");
    }

    @Override
    public String getNome() {
        return "CONCLUSO";
    }
}
