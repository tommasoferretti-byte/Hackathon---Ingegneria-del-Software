package it.unicam.hackhub.model;

import it.unicam.hackhub.util.Orologio;
import it.unicam.hackhub.util.Validazione;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Elaborato consegnato da un team iscritto a un hackathon.
 */
public class Sottomissione {

    private final UUID idSottomissione;
    private String titolo;
    private String descrizione;
    private String linkRepository;
    private final LocalDateTime dataInvio;
    private LocalDateTime dataUltimaModifica;
    private final Iscrizione iscrizione;
    private Valutazione valutazione;

    public Sottomissione(Iscrizione iscrizione, String titolo, String descrizione, String linkRepository) {
        this.idSottomissione = UUID.randomUUID();
        this.iscrizione = iscrizione;
        this.dataInvio = Orologio.adesso();
        aggiorna(titolo, descrizione, linkRepository);
    }

    public final void aggiorna(String titolo, String descrizione, String linkRepository) {
        Validazione.richiesto(titolo, "titolo");
        Validazione.richiesto(descrizione, "descrizione");
        Validazione.link(linkRepository, "link del repository");
        this.titolo = titolo;
        this.descrizione = descrizione;
        this.linkRepository = linkRepository;
        this.dataUltimaModifica = Orologio.adesso();
    }

    public void setValutazione(Valutazione valutazione) {
        this.valutazione = valutazione;
    }

    public boolean isValutata() {
        return valutazione != null;
    }

    public Team getTeam() {
        return iscrizione.getTeam();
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

    public Valutazione getValutazione() {
        return valutazione;
    }

    @Override
    public String toString() {
        return "\"" + titolo + "\" del team " + getTeam().getNome() + " (" + linkRepository + ")"
                + (valutazione == null ? "" : " - " + valutazione);
    }
}
