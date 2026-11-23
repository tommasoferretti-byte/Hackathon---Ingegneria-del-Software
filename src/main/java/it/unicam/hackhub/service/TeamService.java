package it.unicam.hackhub.service;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Invito;
import it.unicam.hackhub.model.Iscrizione;
import it.unicam.hackhub.model.RuoloUtente;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;
import it.unicam.hackhub.repository.InvitoRepository;
import it.unicam.hackhub.repository.TeamRepository;
import it.unicam.hackhub.repository.UtenteRepository;
import it.unicam.hackhub.util.Validazione;

import java.util.List;

/**
 * Controller (GRASP) dei casi d'uso su team e inviti: Crea team, Invita utente, Accetta invito,
 * Rifiuta invito, Lascia team e Iscrive team.
 */
public class TeamService {

    /** Numero massimo di membri di un team sulla piattaforma. */
    public static final int MAX_MEMBRI_TEAM = 6;

    private final TeamRepository teams;
    private final InvitoRepository inviti;
    private final UtenteRepository utenti;

    public TeamService(TeamRepository teams, InvitoRepository inviti, UtenteRepository utenti) {
        this.teams = teams;
        this.inviti = inviti;
        this.utenti = utenti;
    }

    /** Caso d'uso Crea team: l'utente diventa primo membro e Team leader. */
    public Team creaTeam(Utente utente, String nome, String descrizione) {
        Permessi.richiediRuolo(utente, RuoloUtente.UTENTE);
        Validazione.richiesto(nome, "nome del team");
        if (teams.trovaPerNome(nome).isPresent()) {
            throw new HackHubException("Il nome " + nome + " è già usato da un altro team");
        }
        if (!utente.isLibero()) {
            throw new HackHubException("L'utente appartiene già a un team");
        }
        Team team = new Team(nome, descrizione, utente, MAX_MEMBRI_TEAM);
        return teams.salva(team);
    }

    /** Caso d'uso Invita utente: crea un invito in attesa verso un utente senza team. */
    public Invito invitaUtente(Utente mittente, String emailOUsername) {
        Team team = Permessi.richiediTeam(mittente);
        Utente destinatario = cercaUtente(emailOUsername);
        if (!destinatario.isLibero() || !destinatario.haRuolo(RuoloUtente.UTENTE)) {
            throw new HackHubException("@" + destinatario.getUsername() + " non è invitabile: appartiene già a un team "
                    + "o è un membro dello staff");
        }
        if (inviti.esisteInAttesa(team, destinatario)) {
            throw new HackHubException("@" + destinatario.getUsername() + " ha già un invito in attesa da questo team");
        }
        if (!team.verificaDisponibilitaPosti()) {
            throw new HackHubException("Il team ha raggiunto il numero massimo di membri");
        }
        Invito invito = inviti.salva(new Invito(mittente, destinatario, team));
        destinatario.notifica("Hai ricevuto un invito a unirti al team " + team.getNome());
        return invito;
    }

    public List<Invito> getInvitiRicevuti(Utente utente) {
        Permessi.richiediAutenticato(utente);
        return inviti.trovaInAttesaPerDestinatario(utente);
    }

    /** Caso d'uso Accetta invito: l'utente entra nel team e i suoi altri inviti vengono rifiutati. */
    public void accettaInvito(Utente utente, Invito invito) {
        verificaDestinatario(utente, invito);
        invito.accetta();
        rifiutaAltriInviti(utente);
        notificaMittente(invito);
    }

    /** Caso d'uso Rifiuta invito. */
    public void rifiutaInvito(Utente utente, Invito invito) {
        verificaDestinatario(utente, invito);
        invito.rifiuta();
        notificaMittente(invito);
    }

    /** Il Team leader cede il proprio ruolo a un altro membro del team. */
    public void cediRuoloLeader(Utente leader, Utente nuovoLeader) {
        Team team = Permessi.richiediLeader(leader);
        team.cediLeadership(nuovoLeader);
        team.notificaMembri("@" + nuovoLeader.getUsername() + " è il nuovo Team leader");
    }

    /** Caso d'uso Lascia team: se il team resta vuoto viene eliminato. */
    public void lasciaTeam(Utente utente) {
        Team team = Permessi.richiediTeam(utente);
        if (team.isImpegnatoInHackathon()) {
            throw new HackHubException("Non è possibile lasciare il team durante l'hackathon");
        }
        if (team.isLeader(utente) && team.contaMembri() > 1) {
            throw new HackHubException("Cedere prima il ruolo di Team leader a un altro membro");
        }
        team.rimuoviMembro(utente);
        if (team.contaMembri() == 0) {
            teams.elimina(team);
        }
    }

    /**
     * Caso d'uso Iscrive team: il Team leader iscrive il team a un hackathon con le iscrizioni aperte.
     * TeamService crea l'iscrizione e la registra sia nel team sia nell'hackathon (GRASP Creator).
     */
    public Iscrizione iscriviTeam(Utente leader, Hackathon hackathon) {
        Team team = Permessi.richiediLeader(leader);
        if (!hackathon.isInIscrizione() || !hackathon.verificaScadenzaIscrizioni()) {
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
        Iscrizione iscrizione = new Iscrizione(team, hackathon);
        iscrizione.conferma();
        hackathon.aggiungiIscrizione(iscrizione);
        team.aggiungiIscrizione(iscrizione);
        team.notificaMembri("Il team è iscritto all'hackathon " + hackathon.getNome());
        return iscrizione;
    }

    public List<Team> getTeam() {
        return teams.trovaTutti();
    }

    Utente cercaUtente(String emailOUsername) {
        return utenti.trovaPerEmail(emailOUsername)
                .or(() -> utenti.trovaPerUsername(emailOUsername))
                .orElseThrow(() -> new HackHubException("Non esiste un utente con i dati indicati"));
    }

    void rifiutaAltriInviti(Utente utente) {
        inviti.trovaInAttesaPerDestinatario(utente).forEach(Invito::rifiuta);
    }

    void notificaMittente(Invito invito) {
        invito.getMittente().notifica("@" + invito.getDestinatario().getUsername() + " ha risposto all'invito: "
                + invito.getStato().getNome());
    }

    private void verificaDestinatario(Utente utente, Invito invito) {
        Permessi.richiediAutenticato(utente);
        if (!invito.getDestinatario().equals(utente)) {
            throw new HackHubException("L'invito non è indirizzato a questo utente");
        }
    }
}
