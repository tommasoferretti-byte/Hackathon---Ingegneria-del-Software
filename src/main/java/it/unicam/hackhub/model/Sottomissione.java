package it.unicam.hackhub.model;

import it.unicam.hackhub.util.Orologio;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Elaborato consegnato da un team; modificabile fino alla scadenza dell'hackathon.
 */
public class Sottomissione {

    private final UUID idSottomissione;
    private String titolo;
    private String descrizione;
    private String linkRepository;
    private final LocalDateTime dataInvio;
    private LocalDateTime dataUltimaModifica;
    private final Iscrizione iscrizione;

    public Sottomissione(Iscrizione iscrizione, String titolo, String descrizione, String linkRepository) {
        this.idSottomissione = UUID.randomUUID();
        this.iscrizione = iscrizione;
        this.titolo = titolo;
        this.descrizione = descrizione;
        this.linkRepository = linkRepository;
        this.dataInvio = Orologio.adesso();
        this.dataUltimaModifica = dataInvio;
    }

    /** Sostituisce i dati e registra il momento della modifica. */
    public void aggiorna(String titolo, String descrizione, String linkRepository) {
        this.titolo = titolo;
        this.descrizione = descrizione;
        this.linkRepository = linkRepository;
        this.dataUltimaModifica = Orologio.adesso();
    }

    public Team getTeam() {
        return iscrizione.getTeam();
    }

    public Hackathon getHackathon() {
        return iscrizione.getHackathon();
    }

    public String getDettagli() {
        return "\"" + titolo + "\" del team " + getTeam().getNome() + "\n"
                + "  " + descrizione + "\n"
                + "  Repository: " + linkRepository + "\n"
                + "  Inviata: " + dataInvio + " | Ultima modifica: " + dataUltimaModifica;
    }

    public UUID getIdSottomissione() {
        return idSottomissione;
    }

    public String getTitolo() {
        return titolo;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public String getLinkRepository() {
        return linkRepository;
    }

    public LocalDateTime getDataInvio() {
        return dataInvio;
    }

    public LocalDateTime getDataUltimaModifica() {
        return dataUltimaModifica;
    }

    public Iscrizione getIscrizione() {
        return iscrizione;
    }

    @Override
    public String toString() {
        return "\"" + titolo + "\" (" + getTeam().getNome() + ")";
    }
}
