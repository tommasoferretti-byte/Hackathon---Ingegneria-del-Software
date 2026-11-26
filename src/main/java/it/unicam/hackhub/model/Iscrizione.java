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
    private Sottomissione sottomissione;

    public Iscrizione(Team team, Hackathon hackathon) {
        this.idIscrizione = UUID.randomUUID();
        this.dataIscrizione = Orologio.adesso();
        this.team = team;
        this.hackathon = hackathon;
    }

    public void conferma() {
        this.stato = StatoIscrizione.CONFERMATA;
    }

    public void squalifica() {
        this.stato = StatoIscrizione.SQUALIFICATA;
    }

    public void setSottomissione(Sottomissione sottomissione) {
        this.sottomissione = sottomissione;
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

    public Sottomissione getSottomissione() {
        return sottomissione;
    }
}
