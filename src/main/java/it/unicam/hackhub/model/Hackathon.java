package it.unicam.hackhub.model;

import it.unicam.hackhub.util.Orologio;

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
 * scadenza.
 */
public class Hackathon {

    private final UUID idHackathon;
    private final String nome;
    private final String regolamento;
    private final LocalDateTime scadenzaIscrizioni;
    private final LocalDate dataInizio;
    private final LocalDate dataFine;
    private final String luogo;
    private final double premio;
    private final int dimensioneMassimaTeam;
    private StatoHackathon stato;
    private final Utente organizzatore;
    private Utente giudice;
    private final List<Utente> mentori = new ArrayList<>();
    private final List<Iscrizione> iscrizioni = new ArrayList<>();

    public Hackathon(DatiHackathon dati, Utente organizzatore) {
        this.idHackathon = UUID.randomUUID();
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

    /** Vero se la scadenza delle iscrizioni non è ancora trascorsa. */
    public boolean verificaScadenzaIscrizioni() {
        return !Orologio.adesso().isAfter(scadenzaIscrizioni);
    }

    /** Vero se il team non supera la dimensione massima prevista. */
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
        return iscrizioni.stream().filter(i -> i.getStato() == StatoIscrizione.CONFERMATA).toList();
    }

    public void assegnaStaff(Utente giudice, List<Utente> mentori) {
        this.giudice = Objects.requireNonNull(giudice);
        this.mentori.clear();
        this.mentori.addAll(mentori);
    }

    public boolean isOrganizzatore(Utente utente) {
        return organizzatore.equals(utente);
    }

    /** Invia un messaggio a organizzatore, giudice e mentori. */
    public void notificaStaff(String messaggio) {
        organizzatore.notifica(messaggio);
        if (giudice != null) {
            giudice.notifica(messaggio);
        }
        mentori.forEach(m -> m.notifica(messaggio));
    }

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

    public UUID getIdHackathon() {
        return idHackathon;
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
        return nome + " [" + stato + "] - " + luogo + ", " + dataInizio + " / " + dataFine
                + ", premio " + String.format("%.2f", premio) + " EUR, giudice @" + giudice.getUsername()
                + ", mentori " + mentori.stream().map(m -> "@" + m.getUsername()).toList();
    }
}
