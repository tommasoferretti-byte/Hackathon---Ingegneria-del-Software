package it.unicam.hackhub.model.stato.hackathon;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.util.Orologio;

/**
 * Hackathon in svolgimento: i team inviano le sottomissioni fino alla data di fine.
 * Si passa a IN_VALUTAZIONE quando la data di fine è trascorsa.
 */
public class InCorsoStato implements StatoHackathon {

    @Override
    public boolean iscriviTeam(Hackathon hackathon, Team team) {
        return false;
    }

    @Override
    public boolean accettaSottomissioni(Hackathon hackathon) {
        return !Orologio.oggi().isAfter(hackathon.getDataFine());
    }

    @Override
    public void avanza(Hackathon hackathon) {
        if (!Orologio.oggi().isAfter(hackathon.getDataFine())) {
            throw new HackHubException("L'hackathon termina il " + hackathon.getDataFine()
                    + ": la valutazione inizia dopo la data di fine");
        }
        hackathon.setStato(new InValutazioneStato());
    }

    @Override
    public String getNome() {
        return "IN_CORSO";
    }
}
