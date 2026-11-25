package it.unicam.hackhub.model.stato.hackathon;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Iscrizione;
import it.unicam.hackhub.model.Sottomissione;
import it.unicam.hackhub.model.StatoIscrizione;
import it.unicam.hackhub.model.Team;

/**
 * Stato IN_CORSO: i team lavorano e inviano le sottomissioni fino alla data di fine;
 * dopo la data di fine l'hackathon passa a IN_VALUTAZIONE.
 */
public class InCorsoStato implements StatoHackathon {

    @Override
    public Iscrizione iscriviTeam(Hackathon hackathon, Team team) {
        throw new HackHubException("Le iscrizioni all'hackathon sono chiuse");
    }

    @Override
    public Sottomissione inviaSottomissione(Hackathon hackathon, Iscrizione iscrizione,
                                            String titolo, String descrizione, String link) {
        if (!verificaTermine(hackathon)) {
            throw new HackHubException("La scadenza è trascorsa: non è più possibile inviare la sottomissione");
        }
        if (iscrizione.getStato() != StatoIscrizione.CONFERMATA) {
            throw new HackHubException("Il team non partecipa più all'hackathon (" + iscrizione.getStato() + ")");
        }
        if (iscrizione.getSottomissione() != null) {
            throw new HackHubException("Il team ha già inviato una sottomissione: usare la modifica");
        }
        Sottomissione sottomissione = new Sottomissione(iscrizione, titolo, descrizione, link);
        iscrizione.setSottomissione(sottomissione);
        return sottomissione;
    }

    @Override
    public void avanza(Hackathon hackathon) {
        if (!verificaCondizioni(hackathon)) {
            throw new HackHubException("Per passare a IN_VALUTAZIONE deve essere trascorsa la data di fine ("
                    + hackathon.getDataFine() + ")");
        }
        hackathon.setStato(new InValutazioneStato());
    }

    /** La data di fine è trascorsa. */
    boolean verificaCondizioni(Hackathon hackathon) {
        return !verificaTermine(hackathon);
    }

    /** Vero se si è ancora entro la data di fine. */
    boolean verificaTermine(Hackathon hackathon) {
        return hackathon.verificaTermineSottomissioni();
    }

    @Override
    public String getNome() {
        return "IN_CORSO";
    }
}
