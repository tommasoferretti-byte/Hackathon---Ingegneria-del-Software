package it.unicam.hackhub.model;

import it.unicam.hackhub.util.Orologio;
import it.unicam.hackhub.util.Validazione;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Richiesta di aiuto inviata dal Team leader ai mentori dell'hackathon in corso.
 */
public class RichiestaSupporto {

    private final UUID idRichiesta;
    private final String descrizione;
    private final LocalDateTime dataRichiesta;
    private StatoRichiesta stato;
    private final Team team;
    private final Hackathon hackathon;
    private Utente mentore;
    private Call call;

    public RichiestaSupporto(Team team, Hackathon hackathon, String descrizione) {
        Validazione.richiesto(descrizione, "descrizione");
        this.idRichiesta = UUID.randomUUID();
        this.team = team;
        this.hackathon = hackathon;
        this.descrizione = descrizione;
        this.dataRichiesta = Orologio.adesso();
        this.stato = StatoRichiesta.APERTA;
    }

    public void prendiInCarico(Utente mentore) {
        this.mentore = mentore;
        this.stato = StatoRichiesta.PRESA_IN_CARICO;
    }

    /** Annulla la presa in carico se la call non può essere prenotata. */
    public void rilascia() {
        this.mentore = null;
        this.stato = StatoRichiesta.APERTA;
    }

    /** Con la call pianificata la richiesta è gestita. */
    public void setCall(Call call) {
        this.call = call;
        this.stato = StatoRichiesta.CHIUSA;
    }

    public boolean isAperta() {
        return stato == StatoRichiesta.APERTA;
    }

    public UUID getIdRichiesta() {
        return idRichiesta;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public LocalDateTime getDataRichiesta() {
        return dataRichiesta;
    }

    public StatoRichiesta getStato() {
        return stato;
    }

    public Team getTeam() {
        return team;
    }

    public Hackathon getHackathon() {
        return hackathon;
    }

    public Utente getMentore() {
        return mentore;
    }

    public Call getCall() {
        return call;
    }

    @Override
    public String toString() {
        return "Richiesta del team " + team.getNome() + ": \"" + descrizione + "\" [" + stato + "]"
                + (call == null ? "" : " - " + call);
    }
}
