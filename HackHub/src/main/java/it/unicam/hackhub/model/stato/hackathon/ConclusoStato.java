package it.unicam.hackhub.model.stato.hackathon;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Team;

/**
 * Fase finale: nessuna operazione è più consentita.
 */
public class ConclusoStato implements StatoHackathon {

    @Override
    public boolean iscriviTeam(Hackathon hackathon, Team team) {
        return false;
    }

    @Override
    public boolean accettaSottomissioni(Hackathon hackathon) {
        return false;
    }

    @Override
    public void avanza(Hackathon hackathon) {
        throw new HackHubException("L'hackathon è già concluso");
    }

    @Override
    public String getNome() {
        return "CONCLUSO";
    }
}
