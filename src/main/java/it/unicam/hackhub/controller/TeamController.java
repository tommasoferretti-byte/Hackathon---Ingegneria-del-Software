package it.unicam.hackhub.controller;

import it.unicam.hackhub.exception.AccessoNegatoException;
import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.exception.RisorsaNonTrovataException;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Invito;
import it.unicam.hackhub.model.Iscrizione;
import it.unicam.hackhub.model.RuoloUtente;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.HackathonRepository;
import it.unicam.hackhub.repository.InvitoRepository;
import it.unicam.hackhub.repository.TeamRepository;
import it.unicam.hackhub.repository.UtenteRepository;
import it.unicam.hackhub.util.Validazione;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Controller (GRASP) dei casi d'uso sui team: Crea team, Invita utente, Accetta invito,
 * Rifiuta invito, Lascia team, Iscrive team ed Elimina team.
 */
@Service
@Transactional
public class TeamController {

    private final TeamRepository teamRepository;
    private final InvitoRepository invitoRepository;
    private final UtenteRepository utenteRepository;
    private final HackathonRepository hackathonRepository;

    public TeamController(TeamRepository teamRepository, InvitoRepository invitoRepository,
                          UtenteRepository utenteRepository, HackathonRepository hackathonRepository) {
        this.teamRepository = teamRepository;
        this.invitoRepository = invitoRepository;
        this.utenteRepository = utenteRepository;
        this.hackathonRepository = hackathonRepository;
    }

    /** Caso d'uso Crea team: l'utente che crea il team ne diventa il Team leader. */
    public Team creaTeam(Utente utente, String nome, String descrizione) {
        Validazione.richiesto(nome, "nome del team");
        if (!utente.haRuolo(RuoloUtente.UTENTE)) {
            throw new AccessoNegatoException("I membri dello staff non possono far parte di un team");
        }
        if (!utente.isLibero()) {
            throw new HackHubException("Impossibile creare il team: fai già parte di un team");
        }
        if (teamRepository.esisteNome(nome)) {
            throw new HackHubException("Impossibile creare il team: il nome " + nome + " è già usato");
        }
        Team team = new Team(nome, descrizione, utente);
        return teamRepository.salva(team);
    }

    /** Caso d'uso Invita utente: un membro del team invita un utente libero, indicato tramite email. */
    public Invito invitaUtente(Utente mittente, String emailDestinatario) {
        Team team = richiediTeam(mittente);
        Utente destinatario = utenteRepository.trovaPerEmail(emailDestinatario == null ? "" : emailDestinatario)
                .orElseThrow(() -> new RisorsaNonTrovataException("Utente non trovato"));
        if (!destinatario.isLibero() || !destinatario.haRuolo(RuoloUtente.UTENTE) || !team.haPostiLiberi()) {
            throw new HackHubException("Invito non possibile: l'utente fa già parte di un team o dello staff, "
                    + "oppure il team è al completo");
        }
        boolean giaInvitato = invitoRepository.trovaInAttesa(destinatario).stream()
                .anyMatch(i -> i.getTeam().equals(team));
        if (giaInvitato) {
            throw new HackHubException("Invito non possibile: l'utente ha già un invito in attesa da questo team");
        }
        Invito invito = new Invito(mittente, destinatario, team);
        return invitoRepository.salva(invito);
    }

    public List<Invito> getInvitiRicevuti(Utente utente) {
        return invitoRepository.trovaInAttesa(utente);
    }

    /**
     * Caso d'uso Accetta invito: l'utente entra nel team; gli altri inviti in attesa che ha ricevuto
     * vengono rifiutati automaticamente. Se l'invito è scaduto, il passaggio allo stato Scaduto viene
     * comunque salvato (nessun rollback).
     */
    @Transactional(noRollbackFor = HackHubException.class)
    public Team accettaInvito(Utente utente, UUID idInvito) {
        Invito invito = trovaInvitoPer(utente, idInvito);
        try {
            invito.accetta();
        } finally {
            invitoRepository.salva(invito);
        }
        Team team = invito.getTeam();
        teamRepository.salva(team);
        for (Invito altro : invitoRepository.trovaInAttesa(utente)) {
            altro.rifiuta();
            invitoRepository.salva(altro);
        }
        return team;
    }

    /** Caso d'uso Rifiuta invito. */
    public Invito rifiutaInvito(Utente utente, UUID idInvito) {
        Invito invito = trovaInvitoPer(utente, idInvito);
        invito.rifiuta();
        return invitoRepository.salva(invito);
    }

    /**
     * Caso d'uso Lascia team: non è possibile mentre il team è iscritto a un hackathon non concluso.
     * Se il team resta senza membri viene chiuso.
     */
    public void lasciaTeam(Utente utente) {
        Team team = richiediTeam(utente);
        if (team.haIscrizioneAttiva()) {
            throw new HackHubException("Non puoi lasciare il team ora: è iscritto a un hackathon non concluso");
        }
        team.rimuoviMembro(utente);
        if (team.isVuoto()) {
            team.chiudi();
        }
        teamRepository.salva(team);
    }

    /** Caso d'uso Iscrive team: solo il Team leader iscrive il proprio team. */
    public Iscrizione iscriviTeam(Utente leader, UUID idHackathon) {
        Hackathon hackathon = hackathonRepository.trovaPerId(idHackathon)
                .orElseThrow(() -> new RisorsaNonTrovataException("Hackathon non trovato"));
        Team team = richiediLeader(leader, "Solo il Team leader può iscrivere il team");
        Iscrizione iscrizione = hackathon.iscriviTeam(team);
        hackathonRepository.salva(hackathon);
        return iscrizione;
    }

    /**
     * Caso d'uso Elimina team: il Team leader elimina il team, purché non sia iscritto a un hackathon
     * non concluso. I membri tornano liberi e gli inviti in attesa del team vengono rifiutati.
     */
    public void eliminaTeam(Utente leader) {
        Team team = richiediLeader(leader, "Solo il Team leader può eliminare il team");
        if (team.haIscrizioneAttiva()) {
            throw new HackHubException("Impossibile eliminare il team: è iscritto a un hackathon non concluso");
        }
        invitoRepository.trovaTutti().stream()
                .filter(i -> i.getTeam().equals(team) && i.isInAttesa())
                .forEach(i -> {
                    i.rifiuta();
                    invitoRepository.salva(i);
                });
        team.elimina();
        teamRepository.elimina(team);
    }

    public List<Team> getTeam() {
        return teamRepository.trovaTutti();
    }

    private Invito trovaInvitoPer(Utente utente, UUID idInvito) {
        Invito invito = invitoRepository.trovaPerId(idInvito)
                .orElseThrow(() -> new RisorsaNonTrovataException("Invito non trovato"));
        if (!invito.getDestinatario().equals(utente)) {
            throw new HackHubException("Invito non valido: non è destinato a te");
        }
        return invito;
    }

    private static Team richiediTeam(Utente utente) {
        Team team = utente.getTeam();
        if (team == null) {
            throw new HackHubException("Non fai parte di un team");
        }
        return team;
    }

    private static Team richiediLeader(Utente utente, String messaggio) {
        Team team = utente.getTeam();
        if (team == null || !team.isLeader(utente)) {
            throw new AccessoNegatoException(messaggio);
        }
        return team;
    }
}
