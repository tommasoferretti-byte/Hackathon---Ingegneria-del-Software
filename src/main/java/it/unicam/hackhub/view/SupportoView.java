package it.unicam.hackhub.view;

import it.unicam.hackhub.controller.SupportoController;
import it.unicam.hackhub.model.Call;
import it.unicam.hackhub.model.Iscrizione;
import it.unicam.hackhub.model.RichiestaSupporto;
import it.unicam.hackhub.model.Segnalazione;
import it.unicam.hackhub.model.Utente;

import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * View dei casi d'uso di supporto e segnalazione.
 */
public class SupportoView extends View {

    private final SupportoController controller;

    public SupportoView(SupportoController controller, PrintStream out) {
        super(out);
        this.controller = controller;
    }

    public RichiestaSupporto creaRichiesta(Utente leader, String descrizione) {
        return esegui(() -> controller.creaRichiesta(leader, descrizione), "richiesta inviata ai mentori");
    }

    /** Per ogni richiesta aperta: team e descrizione. */
    public List<RichiestaSupporto> mostraRichieste(Utente mentore, UUID idHackathon) {
        List<RichiestaSupporto> richieste = esegui(() -> controller.getRichiesteAperte(mentore, idHackathon),
                "richieste di supporto aperte");
        if (richieste != null) {
            richieste.forEach(r -> mostra("- " + r.getTeam().getNome() + ": " + r.getDescrizione()));
        }
        return richieste;
    }

    public Call pianificaCall(Utente mentore, UUID idRichiesta, LocalDateTime dataOra, int durataMinuti) {
        Call call = esegui(() -> controller.pianificaCall(mentore, idRichiesta, dataOra, durataMinuti), "call pianificata");
        if (call != null) {
            mostra(call.toString());
        }
        return call;
    }

    public Segnalazione segnalaTeam(Utente mentore, UUID idHackathon, UUID idTeam, String motivazione) {
        return esegui(() -> controller.segnalaTeam(mentore, idHackathon, idTeam, motivazione), "segnalazione inviata");
    }

    /** Per ogni segnalazione: team, mentore e motivazione. */
    public List<Segnalazione> mostraSegnalazioni(Utente organizzatore, UUID idHackathon) {
        List<Segnalazione> segnalazioni = esegui(() -> controller.getSegnalazioni(organizzatore, idHackathon),
                "segnalazioni ricevute");
        if (segnalazioni != null) {
            segnalazioni.forEach(s -> mostra("- " + s));
        }
        return segnalazioni;
    }

    public Iscrizione squalificaTeam(Utente organizzatore, UUID idHackathon, UUID idSegnalazione) {
        return esegui(() -> controller.squalificaTeam(organizzatore, idHackathon, idSegnalazione), "team squalificato");
    }

    public Segnalazione archiviaSegnalazione(Utente organizzatore, UUID idHackathon, UUID idSegnalazione) {
        return esegui(() -> controller.archiviaSegnalazione(organizzatore, idHackathon, idSegnalazione),
                "segnalazione archiviata");
    }
}
