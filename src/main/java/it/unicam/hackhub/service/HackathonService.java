package it.unicam.hackhub.service;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.DatiHackathon;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.RuoloUtente;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.util.Validazione;

import java.util.List;

/**
 * Controller (GRASP) del caso d'uso Crea hackathon.
 */
public class HackathonService {

    private final HackathonRepository hackathons;

    public HackathonService(HackathonRepository hackathons) {
        this.hackathons = hackathons;
    }

    /** Caso d'uso Crea hackathon: l'hackathon nasce in stato IN_ISCRIZIONE con lo staff assegnato. */
    public Hackathon creaHackathon(Utente organizzatore, DatiHackathon dati, Utente giudice, List<Utente> mentori) {
        Permessi.richiediRuolo(organizzatore, RuoloUtente.ORGANIZZATORE);
        validaDati(dati);
        if (giudice == null || mentori == null || mentori.isEmpty()) {
            throw new HackHubException("Occorre selezionare un Giudice e almeno un Mentore");
        }
        if (!giudice.haRuolo(RuoloUtente.GIUDICE)) {
            throw new HackHubException("@" + giudice.getUsername() + " non ha il ruolo GIUDICE");
        }
        mentori.stream().filter(m -> !m.haRuolo(RuoloUtente.MENTORE)).findFirst().ifPresent(m -> {
            throw new HackHubException("@" + m.getUsername() + " non ha il ruolo MENTORE");
        });
        Hackathon hackathon = new Hackathon(dati, organizzatore);
        hackathon.assegnaStaff(giudice, mentori);
        hackathon.notificaStaff("Sei stato assegnato allo staff dell'hackathon " + hackathon.getNome());
        return hackathons.salva(hackathon);
    }

    void validaDati(DatiHackathon dati) {
        if (dati == null) {
            throw new HackHubException("Dati dell'hackathon mancanti");
        }
        Validazione.richiesto(dati.nome(), "nome");
        Validazione.richiesto(dati.regolamento(), "regolamento");
        Validazione.richiesto(dati.luogo(), "luogo");
        if (dati.scadenzaIscrizioni() == null || dati.dataInizio() == null || dati.dataFine() == null) {
            throw new HackHubException("Le date dell'hackathon sono obbligatorie");
        }
        if (!dati.scadenzaIscrizioni().toLocalDate().isBefore(dati.dataInizio())
                || !dati.dataInizio().isBefore(dati.dataFine())) {
            throw new HackHubException("Date non coerenti: deve valere scadenza iscrizioni < inizio < fine");
        }
        if (dati.premio() < 0) {
            throw new HackHubException("Il premio non può essere negativo");
        }
        if (dati.dimensioneMassimaTeam() < 1) {
            throw new HackHubException("La dimensione massima del team deve essere almeno 1");
        }
    }
}
