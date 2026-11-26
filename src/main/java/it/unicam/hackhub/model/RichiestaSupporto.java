package it.unicam.hackhub.model;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.util.Orologio;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Richiesta di aiuto inviata da un team ai mentori dell'hackathon.
 */
public class RichiestaSupporto {

    private final UUID idRichiesta;
    private final String descrizione;
    private final LocalDateTime dataRichiesta;
    private StatoRichiesta stato;
    private final Team team;
    private Utente mentore;
    private Call call;

    public RichiestaSupporto(Team team, String descrizione) {
        this.idRichiesta = UUID.randomUUID();
        this.team = team;
        this.descrizione = descrizione;
        this.dataRichiesta = Orologio.adesso();
        this.stato = StatoRichiesta.APERTA;
    }

    public void prendiInCarico(Utente mentore) {
        if (stato != StatoRichiesta.APERTA) {
            throw new HackHubException("La richiesta è già stata presa in carico");
        }
        this.mentore = mentore;
        this.stato = StatoRichiesta.PRESA_IN_CARICO;
    }

    public void chiudi() {
        this.stato = StatoRichiesta.CHIUSA;
    }

    public void setCall(Call call) {
        this.call = call;
    }

    public void setStato(StatoRichiesta stato) {
        this.stato = stato;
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

    public Utente getMentore() {
        return mentore;
    }

    public Call getCall() {
        return call;
    }

    @Override
    public String toString() {
        return "[" + stato + "] " + team.getNome() + ": " + descrizione;
    }
}
