package it.unicam.hackhub.model;

import it.unicam.hackhub.util.Orologio;
import it.unicam.hackhub.util.Validazione;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Richiesta di aiuto inviata dal Team leader ai mentori dell'hackathon in corso.
 */
@Entity
@Table(name = "richieste_supporto")
public class RichiestaSupporto extends Entita {

    @Column(length = 2000)
    private String descrizione;

    private LocalDateTime dataRichiesta;

    @Enumerated(EnumType.STRING)
    private StatoRichiesta stato;

    @ManyToOne(optional = false)
    private Team team;

    @ManyToOne(optional = false)
    private Hackathon hackathon;

    @ManyToOne
    private Utente mentore;

    @OneToOne(cascade = {CascadeType.PERSIST, CascadeType.REMOVE})
    private Call call;

    protected RichiestaSupporto() {
        // richiesto da JPA
    }

    public RichiestaSupporto(Team team, Hackathon hackathon, String descrizione) {
        Validazione.richiesto(descrizione, "descrizione");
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
        return getId();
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
