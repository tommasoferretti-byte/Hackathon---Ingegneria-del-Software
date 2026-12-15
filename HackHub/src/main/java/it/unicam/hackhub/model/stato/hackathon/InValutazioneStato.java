package it.unicam.hackhub.model.stato.hackathon;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Team;

/**
 * Il giudice valuta le sottomissioni. L'hackathon si conclude con la proclamazione del vincitore.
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
        if (hackathon.getVincitore() == null) {
            throw new HackHubException("L'hackathon si conclude con la proclamazione del team vincitore");
        }
        hackathon.setStato(new ConclusoStato());
    }

    @Override
    public String getNome() {
        return "IN_VALUTAZIONE";
    }
}
