package it.unicam.hackhub.service;

import it.unicam.hackhub.exception.AccessoNegatoException;
import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Iscrizione;
import it.unicam.hackhub.model.Sottomissione;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.util.Validazione;

import java.util.List;

/**
 * Controller (GRASP) dei casi d'uso sulle sottomissioni: Invia sottomissione, Modifica
 * sottomissione e Visualizza sottomissione.
 */
public class SottomissioneService {

    /** Caso d'uso Invia sottomissione: la fase dell'hackathon è controllata dal suo stato. */
    public Sottomissione inviaSottomissione(Utente utente, String titolo, String descrizione, String link) {
        Iscrizione iscrizione = getIscrizioneAttiva(utente);
        verificaDati(titolo, descrizione, link);
        return iscrizione.getHackathon().inviaSottomissione(iscrizione, titolo, descrizione, link);
    }

    /** Caso d'uso Modifica sottomissione: consentita finché l'hackathon è IN_CORSO e la scadenza non è trascorsa. */
    public Sottomissione modificaSottomissione(Utente utente, String titolo, String descrizione, String link) {
        Iscrizione iscrizione = getIscrizioneAttiva(utente);
        Sottomissione sottomissione = iscrizione.getSottomissione();
        if (sottomissione == null) {
            throw new HackHubException("Il team non ha ancora inviato una sottomissione");
        }
        if (!iscrizione.getHackathon().isSottomissioneAperta()) {
            throw new HackHubException("La sottomissione non è più modificabile");
        }
        verificaDati(titolo, descrizione, link);
        sottomissione.aggiorna(titolo, descrizione, link);
        return sottomissione;
    }

    /** Caso d'uso Visualizza sottomissione: elenco riservato allo staff assegnato all'hackathon. */
    public List<Sottomissione> getSottomissioni(Utente utente, Hackathon hackathon) {
        verificaStaff(utente, hackathon);
        return hackathon.getSottomissioni();
    }

    /** Dettaglio di una sottomissione: visibile allo staff dell'hackathon e al team che l'ha inviata. */
    public Sottomissione visualizza(Utente utente, Sottomissione sottomissione) {
        Permessi.richiediAutenticato(utente);
        if (!sottomissione.getTeam().isMembro(utente)) {
            verificaStaff(utente, sottomissione.getHackathon());
        }
        return sottomissione;
    }

    /** Iscrizione confermata del team dell'utente a un hackathon non concluso. */
    public Iscrizione getIscrizioneAttiva(Utente utente) {
        Team team = Permessi.richiediTeam(utente);
        return team.getIscrizioneAttiva()
                .orElseThrow(() -> new HackHubException("Il team non partecipa a nessun hackathon"));
    }

    private void verificaDati(String titolo, String descrizione, String link) {
        Validazione.richiesto(titolo, "titolo");
        Validazione.richiesto(descrizione, "descrizione");
        Validazione.link(link, "link al repository");
    }

    private void verificaStaff(Utente utente, Hackathon hackathon) {
        Permessi.richiediAutenticato(utente);
        if (!hackathon.isStaff(utente)) {
            throw new AccessoNegatoException("Accesso negato: l'utente non è assegnato allo staff dell'hackathon");
        }
    }
}
