package it.unicam.hackhub.model;

import it.unicam.hackhub.util.Orologio;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Partecipazione di un team a un hackathon.
 */
@Entity
@Table(name = "iscrizioni")
public class Iscrizione extends Entita {

    private LocalDateTime dataIscrizione;

    @Enumerated(EnumType.STRING)
    private StatoIscrizione stato;

    @ManyToOne(optional = false)
    private Team team;

    @ManyToOne(optional = false)
    private Hackathon hackathon;

    protected Iscrizione() {
        // richiesto da JPA
    }

    public Iscrizione(Team team, Hackathon hackathon) {
        this.dataIscrizione = Orologio.adesso();
        this.stato = StatoIscrizione.CONFERMATA;
        this.team = team;
        this.hackathon = hackathon;
    }

    public boolean isConfermata() {
        return stato == StatoIscrizione.CONFERMATA;
    }

    /** Il team viene escluso dall'hackathon dopo una segnalazione accolta. */
    public void squalifica() {
        stato = StatoIscrizione.SQUALIFICATA;
    }

    /** L'iscrizione decade perché l'hackathon è stato eliminato. */
    public void annulla() {
        stato = StatoIscrizione.ANNULLATA;
    }

    public UUID getIdIscrizione() {
        return getId();
    }

    public LocalDateTime getDataIscrizione() {
        return dataIscrizione;
    }

    public StatoIscrizione getStato() {
        return stato;
    }

    public Team getTeam() {
        return team;
    }

    public Hackathon getHackathon() {
        return hackathon;
    }
}
