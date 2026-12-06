package it.unicam.hackhub.controller;

import it.unicam.hackhub.exception.AccessoNegatoException;
import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.exception.RisorsaNonTrovataException;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Iscrizione;
import it.unicam.hackhub.model.Sottomissione;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.model.Valutazione;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.SottomissioneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Controller (GRASP) dei casi d'uso sulle sottomissioni: Invia, Modifica e Visualizza sottomissione,
 * Valuta sottomissione.
 */
@Service
@Transactional
public class SottomissioneController {

    private final SottomissioneRepository sottomissioneRepository;
    private final HackathonRepository hackathonRepository;

    public SottomissioneController(SottomissioneRepository sottomissioneRepository,
                                   HackathonRepository hackathonRepository) {
        this.sottomissioneRepository = sottomissioneRepository;
        this.hackathonRepository = hackathonRepository;
    }

    /** Caso d'uso Invia sottomissione: un membro del team consegna l'elaborato mentre l'hackathon è in corso. */
    public Sottomissione inviaSottomissione(Utente utente, String titolo, String descrizione, String link) {
        Iscrizione iscrizione = getIscrizioneAttiva(utente);
        if (!iscrizione.getHackathon().isSottomissioneAperta()) {
            throw new HackHubException("Invio non possibile: le sottomissioni non sono aperte");
        }
        if (sottomissioneRepository.trovaPerIscrizione(iscrizione).isPresent()) {
            throw new HackHubException("Invio non possibile: il team ha già inviato la sottomissione");
        }
        Sottomissione sottomissione = new Sottomissione(iscrizione, titolo, descrizione, link);
        return sottomissioneRepository.salva(sottomissione);
    }

    /** Caso d'uso Modifica sottomissione: possibile fino alla data di fine dell'hackathon. */
    public Sottomissione modificaSottomissione(Utente utente, String titolo, String descrizione, String link) {
        Iscrizione iscrizione = getIscrizioneAttiva(utente);
        Sottomissione sottomissione = sottomissioneRepository.trovaPerIscrizione(iscrizione)
                .orElseThrow(() -> new HackHubException("Modifica non possibile: nessuna sottomissione inviata"));
        if (!iscrizione.getHackathon().isSottomissioneAperta()) {
            throw new HackHubException("Modifica non possibile: le sottomissioni sono chiuse");
        }
        sottomissione.aggiorna(titolo, descrizione, link);
        return sottomissioneRepository.salva(sottomissione);
    }

    /** Caso d'uso Visualizza sottomissione: lo staff dell'hackathon consulta le sottomissioni dei team. */
    public List<Sottomissione> getSottomissioni(Utente utente, UUID idHackathon) {
        Hackathon hackathon = hackathonRepository.trovaPerId(idHackathon)
                .orElseThrow(() -> new RisorsaNonTrovataException("Hackathon non trovato"));
        if (!hackathon.isStaff(utente)) {
            throw new AccessoNegatoException("Accesso negato: non fai parte dello staff dell'hackathon");
        }
        return sottomissioneRepository.trovaPerHackathon(hackathon);
    }

    /** Dettaglio di una sottomissione, visibile allo staff e ai membri del team che l'ha inviata. */
    public Sottomissione visualizza(Utente utente, UUID idSottomissione) {
        Sottomissione sottomissione = trovaSottomissione(idSottomissione);
        Hackathon hackathon = sottomissione.getIscrizione().getHackathon();
        if (!hackathon.isStaff(utente) && !sottomissione.getTeam().isMembro(utente)) {
            throw new AccessoNegatoException("Accesso negato");
        }
        return sottomissione;
    }

    /** Caso d'uso Valuta sottomissione: il giudice assegna giudizio e punteggio durante la valutazione. */
    public Valutazione valutaSottomissione(Utente giudice, UUID idSottomissione, String giudizio, int punteggio) {
        Sottomissione sottomissione = trovaSottomissione(idSottomissione);
        Hackathon hackathon = sottomissione.getIscrizione().getHackathon();
        if (!hackathon.isGiudice(giudice) || !hackathon.isInValutazione()) {
            throw new AccessoNegatoException("Valutazione non consentita: serve il giudice dell'hackathon "
                    + "e l'hackathon deve essere in valutazione");
        }
        Valutazione valutazione = new Valutazione(giudice, giudizio, punteggio);
        sottomissione.setValutazione(valutazione);
        sottomissioneRepository.salva(sottomissione);
        return valutazione;
    }

    /** Iscrizione del team dell'utente a un hackathon non concluso. */
    Iscrizione getIscrizioneAttiva(Utente utente) {
        Team team = utente.getTeam();
        if (team == null) {
            throw new HackHubException("Non fai parte di un team");
        }
        return team.getIscrizioneAttiva()
                .orElseThrow(() -> new HackHubException("Il team non partecipa a nessun hackathon"));
    }

    private Sottomissione trovaSottomissione(UUID idSottomissione) {
        return sottomissioneRepository.trovaPerId(idSottomissione)
                .orElseThrow(() -> new RisorsaNonTrovataException("Sottomissione non trovata"));
    }
}
