package it.unicam.hackhub.model.stato.hackathon;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Team;

/**
 * Fase iniziale: i team si iscrivono fino alla scadenza. Si passa a IN_CORSO quando la scadenza
 * è trascorsa ed è iscritto almeno un team.
 */
public class InIscrizioneStato implements StatoHackathon {

    @Override
    public boolean iscriviTeam(Hackathon hackathon, Team team) {
        return hackathon.verificaScadenzaIscrizioni()
                && !hackathon.isIscritto(team)
                && !team.haIscrizioneAttiva();
    }

    @Override
    public boolean accettaSottomissioni(Hackathon hackathon) {
        return false;
    }

    @Override
    public void avanza(Hackathon hackathon) {
        if (hackathon.verificaScadenzaIscrizioni()) {
            throw new HackHubException("Le iscrizioni sono ancora aperte");
        }
        if (hackathon.getIscrizioniConfermate().isEmpty()) {
            throw new HackHubException("Nessun team iscritto: l'hackathon non può iniziare");
        }
        hackathon.setStato(new InCorsoStato());
    }

    @Override
    public String getNome() {
        return "IN_ISCRIZIONE";
    }
}
