package it.unicam.hackhub.model;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.util.Orologio;
import it.unicam.hackhub.util.Validazione;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Segnalazione di un comportamento scorretto di un team, inviata da un mentore all'organizzatore.
 */
@Entity
@Table(name = "segnalazioni")
public class Segnalazione extends Entita {

    @Column(length = 2000)
    private String motivazione;

    private LocalDateTime dataSegnalazione;

    @Enumerated(EnumType.STRING)
    private StatoSegnalazione stato;

    @ManyToOne(optional = false)
    private Utente mentore;

    @ManyToOne(optional = false)
    private Team team;

    protected Segnalazione() {
        // richiesto da JPA
    }

    public Segnalazione(Utente mentore, Team team, String motivazione) {
        Validazione.richiesto(motivazione, "motivazione");
        this.mentore = mentore;
        this.team = team;
        this.motivazione = motivazione;
        this.dataSegnalazione = Orologio.adesso();
        this.stato = StatoSegnalazione.APERTA;
    }

    /** L'organizzatore accoglie la segnalazione (e squalifica il team). */
    public void accogli() {
        verificaAperta();
        stato = StatoSegnalazione.ACCOLTA;
    }

    /** L'organizzatore ritiene la segnalazione infondata. */
    public void archivia() {
        verificaAperta();
        stato = StatoSegnalazione.ARCHIVIATA;
    }

    private void verificaAperta() {
        if (stato != StatoSegnalazione.APERTA) {
            throw new HackHubException("La segnalazione è già stata gestita");
        }
    }

    public UUID getIdSegnalazione() {
        return getId();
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

    @Override
    public String toString() {
        return "Team " + team.getNome() + " segnalato da @" + mentore.getUsername() + ": \"" + motivazione
                + "\" [" + stato + "]";
    }
}
