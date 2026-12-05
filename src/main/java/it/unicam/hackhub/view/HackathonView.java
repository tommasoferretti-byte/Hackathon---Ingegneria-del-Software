package it.unicam.hackhub.view;

import it.unicam.hackhub.controller.HackathonController;
import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.DatiHackathon;
import it.unicam.hackhub.model.Hackathon;
import it.unicam.hackhub.model.Iscrizione;
import it.unicam.hackhub.model.Pagamento;
import it.unicam.hackhub.model.Team;
import it.unicam.hackhub.model.Utente;

import java.io.PrintStream;
import java.util.List;
import java.util.UUID;

/**
 * View dei casi d'uso sugli hackathon.
 */
public class HackathonView extends View {

    private final HackathonController controller;

    public HackathonView(HackathonController controller, PrintStream out) {
        super(out);
        this.controller = controller;
    }

    public Hackathon creaHackathon(Utente organizzatore, DatiHackathon dati, UUID idGiudice, List<UUID> idMentori) {
        return esegui(() -> controller.creaHackathon(organizzatore, dati, idGiudice, idMentori), "hackathon creato");
    }

    /** Elenco pubblico: nome e stato di ogni hackathon. */
    public List<Hackathon> mostraElenco() {
        List<Hackathon> elenco = controller.getElenco();
        mostra("Hackathon sulla piattaforma: " + elenco.size());
        elenco.forEach(h -> mostra("- " + h.getNome() + " [" + h.getStato().getNome() + "]"));
        return elenco;
    }

    /** Dettagli pubblici di un hackathon. */
    public Hackathon mostraDettagli(UUID idHackathon) {
        Hackathon h = esegui(() -> controller.getDettagli(idHackathon), "dettagli dell'hackathon");
        if (h != null) {
            mostra(h.toString());
            mostra("Regolamento: " + h.getRegolamento());
            mostra("Scadenza iscrizioni: " + h.getScadenzaIscrizioni() + " | max " + h.getDimensioneMassimaTeam()
                    + " membri per team");
            mostra("Organizzatore @" + h.getOrganizzatore().getUsername() + " | giudice @" + h.getGiudice().getUsername()
                    + " | mentori " + h.getMentori().stream().map(m -> "@" + m.getUsername()).toList());
            mostra("Team iscritti: " + h.getIscrizioniConfermate().stream()
                    .map(Iscrizione::getTeam).map(Team::getNome).toList());
            if (h.getVincitore() != null) {
                mostra("Vincitore: " + h.getVincitore().getNome());
            }
        }
        return h;
    }

    public Hackathon aggiungiMentore(Utente organizzatore, UUID idHackathon, UUID idMentore) {
        return esegui(() -> controller.aggiungiMentore(organizzatore, idHackathon, idMentore), "mentore aggiunto");
    }

    public Hackathon avanzaStato(Utente organizzatore, UUID idHackathon) {
        Hackathon h = esegui(() -> controller.avanzaStato(organizzatore, idHackathon), "stato aggiornato");
        if (h != null) {
            mostra(h.getNome() + " è ora " + h.getStato().getNome());
        }
        return h;
    }

    public Pagamento proclamaVincitore(Utente organizzatore, UUID idHackathon, UUID idTeam) {
        try {
            Pagamento pagamento = controller.proclamaVincitore(organizzatore, idHackathon, idTeam);
            mostraConferma("vincitore proclamato");
            if (pagamento != null) {
                mostraConferma("premio erogato: " + pagamento);
            }
            return pagamento;
        } catch (HackHubException e) {
            mostraErrore(e.getMessage());
            return null;
        }
    }

    public boolean eliminaHackathon(Utente organizzatore, UUID idHackathon) {
        return esegui(() -> controller.eliminaHackathon(organizzatore, idHackathon), "hackathon eliminato");
    }
}
