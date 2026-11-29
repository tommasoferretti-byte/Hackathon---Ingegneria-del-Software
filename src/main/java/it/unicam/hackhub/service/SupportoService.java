package it.unicam.hackhub.service;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.integrazione.calendar.CalendarService;
import it.unicam.hackhub.model.Call;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.RichiestaSupporto;
import it.unicam.hackhub.model.Segnalazione;
import it.unicam.hackhub.model.StatoRichiesta;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Controller (GRASP) dei casi d'uso di supporto e controllo: Crea richiesta di supporto,
 * Visualizza richiesta di supporto, Pianifica call, Segnala team, Visualizza segnalazioni
 * e Squalifica team.
 */
public class SupportoService {

    private final CalendarService calendarService;

    public SupportoService(CalendarService calendarService) {
        this.calendarService = calendarService;
    }

    /** Caso d'uso Crea richiesta di supporto: solo il Team leader, durante l'hackathon. */
    public RichiestaSupporto creaRichiesta(Utente leader, String descrizione) {
        Team team = Permessi.richiediLeader(leader);
        if (!team.isIscrittoAHackathonInCorso()) {
            throw new HackHubException("Le richieste di supporto si inviano durante un hackathon IN_CORSO");
        }
        if (descrizione == null || descrizione.isBlank()) {
            throw new HackHubException("Descrivere il problema per cui si chiede supporto");
        }
        RichiestaSupporto richiesta = new RichiestaSupporto(team, descrizione);
        team.aggiungiRichiesta(richiesta);
        hackathonDi(team).getMentori().forEach(m -> m.notifica("Nuova richiesta di supporto dal team " + team.getNome()));
        return richiesta;
    }

    /** Caso d'uso Visualizza richiesta di supporto: richieste aperte dell'hackathon. */
    public List<RichiestaSupporto> getRichiesteAperte(Utente mentore, Hackathon hackathon) {
        Permessi.richiediMentore(mentore, hackathon);
        return hackathon.getRichiesteAperte();
    }

    public void prendiInCarico(Utente mentore, RichiestaSupporto richiesta) {
        Permessi.richiediMentore(mentore, hackathonDi(richiesta.getTeam()));
        richiesta.prendiInCarico(mentore);
        richiesta.getTeam().notificaMembri("La richiesta di supporto è stata presa in carico da @" + mentore.getUsername());
    }

    /** Caso d'uso Pianifica call: la prenotazione dello slot è delegata al Calendar esterno. */
    public Call pianificaCall(Utente mentore, RichiestaSupporto richiesta, LocalDateTime dataOra, int durataMinuti) {
        if (richiesta.getStato() != StatoRichiesta.PRESA_IN_CARICO || !mentore.equals(richiesta.getMentore())) {
            throw new HackHubException("La call si propone su una richiesta presa in carico dal mentore");
        }
        if (dataOra == null || durataMinuti <= 0) {
            throw new HackHubException("Indicare data, ora e una durata positiva della call");
        }
        Call call = calendarService.prenotaSlot(mentore, richiesta.getTeam(), dataOra, durataMinuti);
        richiesta.setCall(call);
        richiesta.getTeam().notificaMembri("Call di supporto pianificata: " + call);
        return call;
    }

    /** Caso d'uso Segnala team: il mentore segnala all'Organizzatore una violazione del regolamento. */
    public Segnalazione segnalaTeam(Utente mentore, Team team, String motivazione) {
        Hackathon hackathon = hackathonDi(team);
        Permessi.richiediMentore(mentore, hackathon);
        verificaMotivazione(motivazione);
        Segnalazione segnalazione = new Segnalazione(mentore, team, hackathon, motivazione);
        hackathon.aggiungiSegnalazione(segnalazione);
        hackathon.getOrganizzatore().notifica("Nuova segnalazione sul team " + team.getNome());
        return segnalazione;
    }

    /** Caso d'uso Visualizza segnalazioni. */
    public List<Segnalazione> getSegnalazioni(Utente organizzatore, Hackathon hackathon) {
        Permessi.richiediOrganizzatore(organizzatore, hackathon);
        return hackathon.getSegnalazioni();
    }

    public Segnalazione visualizzaSegnalazione(Utente organizzatore, Segnalazione segnalazione) {
        Permessi.richiediOrganizzatore(organizzatore, segnalazione.getHackathon());
        return segnalazione;
    }

    /** Caso d'uso Squalifica team: la segnalazione viene accolta e l'iscrizione squalificata. */
    public void squalificaTeam(Utente organizzatore, Segnalazione segnalazione) {
        Hackathon hackathon = segnalazione.getHackathon();
        Permessi.richiediOrganizzatore(organizzatore, hackathon);
        hackathon.verificaNonConcluso();
        segnalazione.accogli().squalifica();
        segnalazione.getTeam().notificaMembri("Il team è stato squalificato dall'hackathon " + hackathon.getNome());
    }

    /** Flusso alternativo di Squalifica team: la segnalazione viene archiviata senza conseguenze. */
    public void archiviaSegnalazione(Utente organizzatore, Segnalazione segnalazione) {
        Permessi.richiediOrganizzatore(organizzatore, segnalazione.getHackathon());
        segnalazione.archivia();
    }

    void verificaMotivazione(String motivazione) {
        if (motivazione == null || motivazione.isBlank()) {
            throw new HackHubException("Inserire la motivazione e la regola violata");
        }
    }

    private Hackathon hackathonDi(Team team) {
        return team.getIscrizioneAttiva()
                .orElseThrow(() -> new HackHubException("Il team " + team.getNome() + " non partecipa a nessun hackathon"))
                .getHackathon();
    }
}
