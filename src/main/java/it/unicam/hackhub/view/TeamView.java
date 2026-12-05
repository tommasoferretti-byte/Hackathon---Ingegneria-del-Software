package it.unicam.hackhub.view;

import it.unicam.hackhub.controller.TeamController;
import it.unicam.hackhub.model.Invito;
import it.unicam.hackhub.model.Iscrizione;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;

import java.io.PrintStream;
import java.util.List;
import java.util.UUID;

/**
 * View dei casi d'uso sui team.
 */
public class TeamView extends View {

    private final TeamController controller;

    public TeamView(TeamController controller, PrintStream out) {
        super(out);
        this.controller = controller;
    }

    public Team creaTeam(Utente utente, String nome, String descrizione) {
        return esegui(() -> controller.creaTeam(utente, nome, descrizione), "team creato");
    }

    public Invito invitaUtente(Utente mittente, String emailDestinatario) {
        return esegui(() -> controller.invitaUtente(mittente, emailDestinatario), "invito inviato");
    }

    public List<Invito> mostraInviti(Utente utente) {
        List<Invito> inviti = controller.getInvitiRicevuti(utente);
        mostra("Inviti in attesa per @" + utente.getUsername() + ": " + inviti.size());
        inviti.forEach(i -> mostra("- " + i));
        return inviti;
    }

    public Team accettaInvito(Utente utente, UUID idInvito) {
        return esegui(() -> controller.accettaInvito(utente, idInvito), "sei entrato nel team");
    }

    public Invito rifiutaInvito(Utente utente, UUID idInvito) {
        return esegui(() -> controller.rifiutaInvito(utente, idInvito), "invito rifiutato");
    }

    public boolean lasciaTeam(Utente utente) {
        return esegui(() -> controller.lasciaTeam(utente), "hai lasciato il team");
    }

    public Iscrizione iscriviTeam(Utente leader, UUID idHackathon) {
        return esegui(() -> controller.iscriviTeam(leader, idHackathon), "team iscritto");
    }

    public boolean eliminaTeam(Utente leader) {
        return esegui(() -> controller.eliminaTeam(leader), "team eliminato");
    }

    public void mostraTeam() {
        controller.getTeam().forEach(t -> mostra(t.toString()));
    }
}
