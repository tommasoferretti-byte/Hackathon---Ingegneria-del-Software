package it.unicam.hackhub.controller;

import it.unicam.hackhub.exception.AccessoNegatoException;
import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.exception.RisorsaNonTrovataException;
import it.unicam.hackhub.integrazione.calendar.CalendarService;
import it.unicam.hackhub.model.Call;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Iscrizione;
import it.unicam.hackhub.model.RichiestaSupporto;
import it.unicam.hackhub.model.Segnalazione;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.RichiestaSupportoRepository;
import it.unicam.hackhub.repository.TeamRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Controller (GRASP) dei casi d'uso di supporto e controllo durante l'hackathon: Crea e Visualizza
 * richiesta di supporto, Pianifica call, Segnala team, Visualizza segnalazioni e Squalifica team.
 */
@Service
@Transactional
public class SupportoController {

    private final RichiestaSupportoRepository richiestaRepository;
    private final HackathonRepository hackathonRepository;
    private final TeamRepository teamRepository;
    private final CalendarService calendarService;

    public SupportoController(RichiestaSupportoRepository richiestaRepository, HackathonRepository hackathonRepository,
                              TeamRepository teamRepository, CalendarService calendarService) {
        this.richiestaRepository = richiestaRepository;
        this.hackathonRepository = hackathonRepository;
        this.teamRepository = teamRepository;
        this.calendarService = calendarService;
    }

    /** Caso d'uso Crea richiesta di supporto: il Team leader chiede aiuto ai mentori dell'hackathon in corso. */
    public RichiestaSupporto creaRichiesta(Utente leader, String descrizione) {
        Team team = leader.getTeam();
        if (team == null || !team.isLeader(leader)) {
            throw new AccessoNegatoException("Richiesta non possibile: solo il Team leader può chiedere supporto");
        }
        Hackathon hackathon = team.getIscrizioneAttiva()
                .map(Iscrizione::getHackathon)
                .filter(Hackathon::isInCorso)
                .orElseThrow(() -> new HackHubException("Richiesta non possibile: nessun hackathon in corso"));
        RichiestaSupporto richiesta = new RichiestaSupporto(team, hackathon, descrizione);
        return richiestaRepository.salva(richiesta);
    }

    /** Caso d'uso Visualizza richiesta di supporto: il mentore vede le richieste aperte del suo hackathon. */
    public List<RichiestaSupporto> getRichiesteAperte(Utente mentore, UUID idHackathon) {
        Hackathon hackathon = trovaHackathon(idHackathon);
        if (!hackathon.isMentore(mentore)) {
            throw new AccessoNegatoException("Accesso negato: non sei mentore dell'hackathon");
        }
        return richiestaRepository.trovaAperte(hackathon);
    }

    /**
     * Caso d'uso Pianifica call: il mentore prende in carico una richiesta aperta e prenota la call
     * sul calendario esterno tramite {@link CalendarService} (pattern Adapter).
     */
    public Call pianificaCall(Utente mentore, UUID idRichiesta, LocalDateTime dataOra, int durataMinuti) {
        RichiestaSupporto richiesta = richiestaRepository.trovaPerId(idRichiesta)
                .orElseThrow(() -> new RisorsaNonTrovataException("Richiesta non trovata"));
        if (!richiesta.getHackathon().isMentore(mentore)) {
            throw new AccessoNegatoException("Accesso negato: non sei mentore dell'hackathon");
        }
        if (!richiesta.isAperta()) {
            throw new HackHubException("Richiesta già gestita");
        }
        if (dataOra == null || durataMinuti <= 0) {
            throw new HackHubException("Indicare data, ora e durata della call");
        }
        richiesta.prendiInCarico(mentore);
        List<Utente> partecipanti = new ArrayList<>(richiesta.getTeam().getMembri());
        partecipanti.add(mentore);
        String link = calendarService.prenotaSlot(dataOra, durataMinuti, partecipanti);
        if (link == null) {
            richiesta.rilascia();
            throw new HackHubException("Slot non disponibile: scegliere un altro orario");
        }
        Call call = new Call(dataOra, durataMinuti, link);
        richiesta.setCall(call);
        richiestaRepository.salva(richiesta);
        return call;
    }

    /** Caso d'uso Segnala team: un mentore segnala all'organizzatore un team iscritto all'hackathon. */
    public Segnalazione segnalaTeam(Utente mentore, UUID idHackathon, UUID idTeam, String motivazione) {
        Hackathon hackathon = trovaHackathon(idHackathon);
        Team team = teamRepository.trovaPerId(idTeam)
                .orElseThrow(() -> new RisorsaNonTrovataException("Team non trovato"));
        if (!hackathon.isMentore(mentore)) {
            throw new AccessoNegatoException("Segnalazione non valida: non sei mentore dell'hackathon");
        }
        if (!hackathon.isIscritto(team)) {
            throw new HackHubException("Segnalazione non valida: il team non partecipa all'hackathon");
        }
        Segnalazione segnalazione = new Segnalazione(mentore, team, motivazione);
        hackathon.aggiungiSegnalazione(segnalazione);
        hackathonRepository.salva(hackathon);
        return segnalazione;
    }

    /** Caso d'uso Visualizza segnalazioni: riservato all'organizzatore dell'hackathon. */
    public List<Segnalazione> getSegnalazioni(Utente organizzatore, UUID idHackathon) {
        Hackathon hackathon = trovaHackathon(idHackathon);
        richiediOrganizzatore(organizzatore, hackathon);
        return hackathon.getSegnalazioni();
    }

    /** Caso d'uso Squalifica team: l'organizzatore accoglie la segnalazione e squalifica il team. */
    public Iscrizione squalificaTeam(Utente organizzatore, UUID idHackathon, UUID idSegnalazione) {
        Hackathon hackathon = trovaHackathon(idHackathon);
        richiediOrganizzatore(organizzatore, hackathon);
        if (hackathon.isConcluso()) {
            throw new HackHubException("L'hackathon è concluso");
        }
        Segnalazione segnalazione = hackathon.getSegnalazione(idSegnalazione);
        segnalazione.accogli();
        Iscrizione iscrizione = hackathon.getIscrizione(segnalazione.getTeam());
        iscrizione.squalifica();
        hackathonRepository.salva(hackathon);
        return iscrizione;
    }

    /** L'organizzatore ritiene infondata una segnalazione e la archivia. */
    public Segnalazione archiviaSegnalazione(Utente organizzatore, UUID idHackathon, UUID idSegnalazione) {
        Hackathon hackathon = trovaHackathon(idHackathon);
        richiediOrganizzatore(organizzatore, hackathon);
        Segnalazione segnalazione = hackathon.getSegnalazione(idSegnalazione);
        segnalazione.archivia();
        hackathonRepository.salva(hackathon);
        return segnalazione;
    }

    private Hackathon trovaHackathon(UUID idHackathon) {
        return hackathonRepository.trovaPerId(idHackathon)
                .orElseThrow(() -> new RisorsaNonTrovataException("Hackathon non trovato"));
    }

    private static void richiediOrganizzatore(Utente utente, Hackathon hackathon) {
        if (!hackathon.isOrganizzatore(utente)) {
            throw new AccessoNegatoException("Accesso negato: solo l'organizzatore dell'hackathon");
        }
    }
}
