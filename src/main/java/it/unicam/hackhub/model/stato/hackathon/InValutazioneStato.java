package it.unicam.hackhub.model.stato.hackathon;

import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Team;

/**
 * Fase di valutazione delle sottomissioni. L'organizzatore conclude l'hackathon quando la valutazione è terminata.
 */
public class InValutazioneStato implements StatoHackathon {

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
        hackathon.setStato(new ConclusoStato());
    }

    @Override
    public String getNome() {
        return "IN_VALUTAZIONE";
    }
}
