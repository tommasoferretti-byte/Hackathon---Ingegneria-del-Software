package it.unicam.hackhub.model;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.util.Orologio;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Segnalazione di una violazione del regolamento, fatta da un mentore all'Organizzatore.
 */
public class Segnalazione {

    private final UUID idSegnalazione;
    private final String motivazione;
    private final LocalDateTime dataSegnalazione;
    private StatoSegnalazione stato;
    private final Utente mentore;
    private final Team team;
    private final Hackathon hackathon;

    public Segnalazione(Utente mentore, Team team, Hackathon hackathon, String motivazione) {
        this.idSegnalazione = UUID.randomUUID();
        this.mentore = mentore;
        this.team = team;
        this.hackathon = hackathon;
        this.motivazione = motivazione;
        this.dataSegnalazione = Orologio.adesso();
        this.stato = StatoSegnalazione.APERTA;
    }

    /** Accoglie la segnalazione e restituisce l'iscrizione del team segnalato. */
    public Iscrizione accogli() {
        verificaAperta();
        this.stato = StatoSegnalazione.ACCOLTA;
        return hackathon.getIscrizioni().stream()
                .filter(i -> i.getTeam().equals(team))
                .findFirst()
                .orElseThrow(() -> new HackHubException("Il team non è iscritto all'hackathon"));
    }

    public void archivia() {
        verificaAperta();
        this.stato = StatoSegnalazione.ARCHIVIATA;
    }

    private void verificaAperta() {
        if (stato != StatoSegnalazione.APERTA) {
            throw new HackHubException("La segnalazione è già stata gestita (" + stato + ")");
        }
    }

    public String getDettagli() {
        return "Segnalazione [" + stato + "] del " + dataSegnalazione + "\n"
                + "  Team: " + team.getNome() + " | Mentore: @" + mentore.getUsername() + "\n"
                + "  Motivazione: " + motivazione;
    }

    public void setStato(StatoSegnalazione stato) {
        this.stato = stato;
    }

    public UUID getIdSegnalazione() {
        return idSegnalazione;
    }

    public String getMotivazione() {
        return motivazione;
    }

    public LocalDateTime getDataSegnalazione() {
        return dataSegnalazione;
    }

    public StatoSegnalazione getStato() {
        return stato;
    }

    public Utente getMentore() {
        return mentore;
    }

    public Team getTeam() {
        return team;
    }

    public Hackathon getHackathon() {
        return hackathon;
    }

    @Override
    public String toString() {
        return "[" + stato + "] " + team.getNome() + " - " + motivazione;
    }
}
