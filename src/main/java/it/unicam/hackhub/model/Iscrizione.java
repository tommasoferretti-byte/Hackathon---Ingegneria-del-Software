package it.unicam.hackhub.model;

import it.unicam.hackhub.util.Orologio;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Partecipazione di un team a un hackathon.
 */
public class Iscrizione {

    private final UUID idIscrizione;
    private final LocalDateTime dataIscrizione;
    private StatoIscrizione stato;
    private final Team team;
    private final Hackathon hackathon;

    public Iscrizione(Team team, Hackathon hackathon) {
        this.idIscrizione = UUID.randomUUID();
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
        return idIscrizione;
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
