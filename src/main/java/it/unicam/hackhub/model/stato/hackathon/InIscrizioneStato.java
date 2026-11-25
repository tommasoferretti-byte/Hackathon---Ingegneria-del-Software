package it.unicam.hackhub.model.stato.hackathon;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Iscrizione;
import it.unicam.hackhub.model.Sottomissione;
import it.unicam.hackhub.model.Team;

/**
 * Stato IN_ISCRIZIONE: accetta le iscrizioni dei team fino alla scadenza; passa a IN_CORSO
 * dopo la scadenza delle iscrizioni, se almeno un team si è iscritto.
 */
public class InIscrizioneStato implements StatoHackathon {

    @Override
    public Iscrizione iscriviTeam(Hackathon hackathon, Team team) {
        if (!verificaTermine(hackathon)) {
            throw new HackHubException("Le iscrizioni all'hackathon sono chiuse");
        }
        if (hackathon.isIscritto(team)) {
            throw new HackHubException("Il team è già iscritto a questo hackathon");
        }
        if (team.haIscrizioneAttiva()) {
            throw new HackHubException("Il team partecipa già a un hackathon non concluso");
        }
        if (!hackathon.verificaDimensioneTeam(team)) {
            throw new HackHubException("Il team supera la dimensione massima consentita ("
                    + hackathon.getDimensioneMassimaTeam() + " membri)");
        }
        // Creator: l'hackathon registra le iscrizioni, quindi è lo stato dell'hackathon a crearle
        Iscrizione iscrizione = new Iscrizione(team, hackathon);
        iscrizione.conferma();
        hackathon.aggiungiIscrizione(iscrizione);
        team.aggiungiIscrizione(iscrizione);
        return iscrizione;
    }

    @Override
    public Sottomissione inviaSottomissione(Hackathon hackathon, Iscrizione iscrizione,
                                            String titolo, String descrizione, String link) {
        throw new HackHubException("L'hackathon non è ancora iniziato: le sottomissioni non sono aperte");
    }

    @Override
    public void avanza(Hackathon hackathon) {
        if (!verificaCondizioni(hackathon)) {
            throw new HackHubException("Per passare a IN_CORSO la scadenza delle iscrizioni deve essere "
                    + "trascorsa e deve esserci almeno un team iscritto");
        }
        hackathon.setStato(new InCorsoStato());
    }

    /** Scadenza iscrizioni trascorsa e almeno un team iscritto. */
    boolean verificaCondizioni(Hackathon hackathon) {
        return !verificaTermine(hackathon) && !hackathon.getIscrizioniConfermate().isEmpty();
    }

    /** Vero se la scadenza delle iscrizioni non è ancora trascorsa. */
    boolean verificaTermine(Hackathon hackathon) {
        return hackathon.verificaScadenzaIscrizioni();
    }

    @Override
    public String getNome() {
        return "IN_ISCRIZIONE";
    }
}
