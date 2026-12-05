package it.unicam.hackhub.model;

import it.unicam.hackhub.util.Orologio;
import it.unicam.hackhub.util.Validazione;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Elaborato consegnato da un team iscritto a un hackathon.
 */
@Entity
@Table(name = "sottomissioni")
public class Sottomissione extends Entita {

    private String titolo;

    @Column(length = 4000)
    private String descrizione;

    private String linkRepository;
    private LocalDateTime dataInvio;
    private LocalDateTime dataUltimaModifica;

    @OneToOne(optional = false)
    private Iscrizione iscrizione;

    protected Sottomissione() {
        // richiesto da JPA
    }

    public Sottomissione(Iscrizione iscrizione, String titolo, String descrizione, String linkRepository) {
        this.iscrizione = iscrizione;
        this.dataInvio = Orologio.adesso();
        aggiorna(titolo, descrizione, linkRepository);
    }

    public void aggiorna(String titolo, String descrizione, String linkRepository) {
        Validazione.richiesto(titolo, "titolo");
        Validazione.richiesto(descrizione, "descrizione");
        Validazione.link(linkRepository, "link del repository");
        this.titolo = titolo;
        this.descrizione = descrizione;
        this.linkRepository = linkRepository;
        this.dataUltimaModifica = Orologio.adesso();
    }

    public Team getTeam() {
        return iscrizione.getTeam();
    }

    public UUID getIdSottomissione() {
        return getId();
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
        return "\"" + titolo + "\" del team " + getTeam().getNome() + " (" + linkRepository + ")";
    }
}
