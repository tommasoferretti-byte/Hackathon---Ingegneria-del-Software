package it.unicam.hackhub.model.stato.hackathon;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Iscrizione;
import it.unicam.hackhub.model.Sottomissione;
import it.unicam.hackhub.model.Team;

/**
 * Stato IN_VALUTAZIONE: le sottomissioni sono chiuse e vengono esaminate dallo staff;
 * l'Organizzatore porta poi l'hackathon nello stato CONCLUSO.
 */
public class InValutazioneStato implements StatoHackathon {

    @Override
    public Iscrizione iscriviTeam(Hackathon hackathon, Team team) {
        throw new HackHubException("Le iscrizioni all'hackathon sono chiuse");
    }

    @Override
    public Sottomissione inviaSottomissione(Hackathon hackathon, Iscrizione iscrizione,
                                            String titolo, String descrizione, String link) {
        throw new HackHubException("La scadenza è trascorsa: non è più possibile inviare la sottomissione");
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
