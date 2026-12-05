package it.unicam.hackhub.model;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.util.Orologio;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Evento organizzato sulla piattaforma, con regolamento, date, luogo, premio e staff.
 * <p>
 * Un nuovo hackathon parte nello stato IN_ISCRIZIONE e raccoglie le iscrizioni dei team fino alla
 * scadenza. In questa iterazione lo stato è una semplice enumerazione ({@link StatoHackathon}),
 * salvata come testo.
 */
@Entity
@Table(name = "hackathon")
public class Hackathon extends Entita {

    @Column(nullable = false)
    private String nome;

    @Column(length = 4000)
    private String regolamento;

    private LocalDateTime scadenzaIscrizioni;
    private LocalDate dataInizio;
    private LocalDate dataFine;
    private String luogo;
    private double premio;
    private int dimensioneMassimaTeam;

    @Enumerated(EnumType.STRING)
    private StatoHackathon stato;

    @ManyToOne(optional = false)
    private Utente organizzatore;

    @ManyToOne
    private Utente giudice;

    @ManyToMany
    @JoinTable(name = "hackathon_mentori")
    @OrderColumn(name = "ordine")
    private List<Utente> mentori = new ArrayList<>();

    @OneToMany(mappedBy = "hackathon", cascade = {CascadeType.PERSIST, CascadeType.REMOVE}, orphanRemoval = true)
    @OrderBy("dataIscrizione")
    private List<Iscrizione> iscrizioni = new ArrayList<>();

    protected Hackathon() {
        // richiesto da JPA
    }

    public Hackathon(DatiHackathon dati, Utente organizzatore) {
        this.nome = dati.nome();
        this.regolamento = dati.regolamento();
        this.scadenzaIscrizioni = dati.scadenzaIscrizioni();
        this.dataInizio = dati.dataInizio();
        this.dataFine = dati.dataFine();
        this.luogo = dati.luogo();
        this.premio = dati.premio();
        this.dimensioneMassimaTeam = dati.dimensioneMassimaTeam();
        this.organizzatore = organizzatore;
        this.stato = StatoHackathon.IN_ISCRIZIONE;
    }

    // ---------------------------------------------------------------- staff

    public void assegnaStaff(Utente giudice, List<Utente> mentori) {
        this.giudice = Objects.requireNonNull(giudice);
        this.mentori.clear();
        this.mentori.addAll(mentori);
    }

    public boolean isOrganizzatore(Utente utente) {
        return organizzatore.equals(utente);
    }

    // ---------------------------------------------------------------- iscrizioni

    /**
     * Iscrive un team: le iscrizioni devono essere aperte (stato IN_ISCRIZIONE e scadenza non trascorsa),
     * il team non deve partecipare ad altri hackathon e non deve superare la dimensione massima.
     * L'hackathon crea l'iscrizione perché ne registra l'elenco (GRASP Creator).
     */
    public Iscrizione iscriviTeam(Team team) {
        if (!isInIscrizione() || !verificaScadenzaIscrizioni() || isIscritto(team) || team.haIscrizioneAttiva()) {
            throw new HackHubException("Iscrizione non possibile: iscrizioni chiuse, team già iscritto "
                    + "o impegnato in un altro hackathon");
        }
        if (!verificaDimensioneTeam(team)) {
            throw new HackHubException("Iscrizione non possibile: il team supera la dimensione massima ("
                    + dimensioneMassimaTeam + " membri)");
        }
        Iscrizione iscrizione = new Iscrizione(team, this);
        aggiungiIscrizione(iscrizione);
        team.aggiungiIscrizione(iscrizione);
        return iscrizione;
    }

    /** Vero se la scadenza delle iscrizioni non è ancora trascorsa. */
    public boolean verificaScadenzaIscrizioni() {
        return !Orologio.adesso().isAfter(scadenzaIscrizioni);
    }

    public boolean verificaDimensioneTeam(Team team) {
        return team.contaMembri() <= dimensioneMassimaTeam;
    }

    public void aggiungiIscrizione(Iscrizione iscrizione) {
        iscrizioni.add(iscrizione);
    }

    public boolean isIscritto(Team team) {
        return iscrizioni.stream().anyMatch(i -> i.getTeam().equals(team));
    }

    public List<Iscrizione> getIscrizioniConfermate() {
        return iscrizioni.stream().filter(Iscrizione::isConfermata).toList();
    }

    // ---------------------------------------------------------------- stato

    public boolean isInIscrizione() {
        return stato == StatoHackathon.IN_ISCRIZIONE;
    }

    public boolean isInCorso() {
        return stato == StatoHackathon.IN_CORSO;
    }

    public boolean isInValutazione() {
        return stato == StatoHackathon.IN_VALUTAZIONE;
    }

    public boolean isConcluso() {
        return stato == StatoHackathon.CONCLUSO;
    }

    // ---------------------------------------------------------------- getter

    public UUID getIdHackathon() {
        return getId();
    }

    public String getNome() {
        return nome;
    }

    public String getRegolamento() {
        return regolamento;
    }

    public LocalDateTime getScadenzaIscrizioni() {
        return scadenzaIscrizioni;
    }

    public LocalDate getDataInizio() {
        return dataInizio;
    }

    public LocalDate getDataFine() {
        return dataFine;
    }

    public String getLuogo() {
        return luogo;
    }

    public double getPremio() {
        return premio;
    }

    public int getDimensioneMassimaTeam() {
        return dimensioneMassimaTeam;
    }

    public StatoHackathon getStato() {
        return stato;
    }

    public Utente getOrganizzatore() {
        return organizzatore;
    }

    public Utente getGiudice() {
        return giudice;
    }

    public List<Utente> getMentori() {
        return Collections.unmodifiableList(mentori);
    }

    public List<Iscrizione> getIscrizioni() {
        return Collections.unmodifiableList(iscrizioni);
    }

    @Override
    public String toString() {
        return nome + " [" + stato.getNome() + "] - " + luogo + ", " + dataInizio + " / " + dataFine
                + ", premio " + String.format("%.2f", premio) + " EUR";
    }
}
