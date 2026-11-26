package it.unicam.hackhub.model;

import it.unicam.hackhub.exception.HackHubException;
import it.unicam.hackhub.model.stato.hackathon.ConclusoStato;
import it.unicam.hackhub.model.stato.hackathon.InCorsoStato;
import it.unicam.hackhub.model.stato.hackathon.InIscrizioneStato;
import it.unicam.hackhub.model.stato.hackathon.InValutazioneStato;
import it.unicam.hackhub.model.stato.hackathon.StatoHackathon;
import it.unicam.hackhub.util.Orologio;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Evento organizzato sulla piattaforma.
 * <p>
 * Contesto del pattern State: il ciclo di vita (IN_ISCRIZIONE, IN_CORSO, IN_VALUTAZIONE, CONCLUSO)
 * è gestito da un oggetto {@link StatoHackathon}; le operazioni che dipendono dalla fase
 * (iscrizione dei team, invio delle sottomissioni, passaggio di stato) vengono delegate a esso.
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
    private final List<Segnalazione> segnalazioni = new ArrayList<>();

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
        this.stato = new InIscrizioneStato();
    }

    // ---------------------------------------------------------------- operazioni delegate allo stato

    public Iscrizione iscriviTeam(Team team) {
        return stato.iscriviTeam(this, team);
    }

    public Sottomissione inviaSottomissione(Iscrizione iscrizione, String titolo, String descrizione, String link) {
        return stato.inviaSottomissione(this, iscrizione, titolo, descrizione, link);
    }

    public void avanzaStato() {
        stato.avanza(this);
    }

    /** Usato dagli stati concreti per effettuare la transizione. */
    public void setStato(StatoHackathon stato) {
        this.stato = stato;
    }

    // ---------------------------------------------------------------- regole sulle date

    /** Vero se la scadenza delle iscrizioni non è ancora trascorsa. */
    public boolean verificaScadenzaIscrizioni() {
        return !Orologio.adesso().isAfter(scadenzaIscrizioni);
    }

    /** Vero se la data di fine non è ancora trascorsa (le sottomissioni sono accettate fino a fine giornata). */
    public boolean verificaTermineSottomissioni() {
        return !Orologio.oggi().isAfter(dataFine);
    }

    public boolean verificaDimensioneTeam(Team team) {
        return team.contaMembri() <= dimensioneMassimaTeam;
    }

    /** Vero se si possono inviare o modificare sottomissioni. */
    public boolean isSottomissioneAperta() {
        return isInCorso() && verificaTermineSottomissioni();
    }

    // ---------------------------------------------------------------- staff

    public void assegnaStaff(Utente giudice, List<Utente> mentori) {
        this.giudice = Objects.requireNonNull(giudice);
        this.mentori.clear();
        this.mentori.addAll(mentori);
    }

    public void aggiungiMentore(Utente mentore) {
        verificaNonConcluso();
        if (mentori.contains(mentore)) {
            throw new HackHubException("Il mentore è già assegnato all'hackathon");
        }
        mentori.add(mentore);
    }

    public boolean isOrganizzatore(Utente utente) {
        return organizzatore.equals(utente);
    }

    public boolean isGiudice(Utente utente) {
        return giudice != null && giudice.equals(utente);
    }

    public boolean isMentore(Utente utente) {
        return mentori.contains(utente);
    }

    /** Vero se l'utente è organizzatore, giudice o mentore di questo hackathon. */
    public boolean isStaff(Utente utente) {
        return isOrganizzatore(utente) || isGiudice(utente) || isMentore(utente);
    }

    /** Invia un messaggio a organizzatore, giudice e mentori. */
    public void notificaStaff(String messaggio) {
        organizzatore.notifica(messaggio);
        if (giudice != null) {
            giudice.notifica(messaggio);
        }
        mentori.forEach(m -> m.notifica(messaggio));
    }

    /** Invia un messaggio ai membri di tutti i team con iscrizione confermata. */
    public void notificaTeam(String messaggio) {
        getIscrizioniConfermate().forEach(i -> i.getTeam().notificaMembri(messaggio));
    }

    // ---------------------------------------------------------------- iscrizioni e sottomissioni

    public void aggiungiIscrizione(Iscrizione iscrizione) {
        iscrizioni.add(iscrizione);
    }

    public boolean isIscritto(Team team) {
        return iscrizioni.stream().anyMatch(i -> i.getTeam().equals(team));
    }

    public List<Iscrizione> getIscrizioniConfermate() {
        return iscrizioni.stream().filter(i -> i.getStato() == StatoIscrizione.CONFERMATA).toList();
    }

    /** Sottomissioni dei team in gara (le iscrizioni squalificate non partecipano). */
    public List<Sottomissione> getSottomissioni() {
        return getIscrizioniConfermate().stream()
                .map(Iscrizione::getSottomissione)
                .filter(Objects::nonNull)
                .toList();
    }

    /** Richieste di supporto ancora aperte dei team iscritti. */
    public List<RichiestaSupporto> getRichiesteAperte() {
        return getIscrizioniConfermate().stream()
                .flatMap(i -> i.getTeam().getRichieste().stream())
                .filter(r -> r.getStato() == StatoRichiesta.APERTA)
                .toList();
    }

    // ---------------------------------------------------------------- segnalazioni

    public void aggiungiSegnalazione(Segnalazione segnalazione) {
        segnalazioni.add(segnalazione);
    }

    public void verificaNonConcluso() {
        if (isConcluso()) {
            throw new HackHubException("L'hackathon è concluso: non è più possibile modificarlo");
        }
    }

    public boolean isInIscrizione() {
        return stato instanceof InIscrizioneStato;
    }

    public boolean isInCorso() {
        return stato instanceof InCorsoStato;
    }

    public boolean isInValutazione() {
        return stato instanceof InValutazioneStato;
    }

    public boolean isConcluso() {
        return stato instanceof ConclusoStato;
    }

    /** Informazioni pubbliche, consultabili anche dai visitatori. */
    public String getDettagli() {
        StringBuilder sb = new StringBuilder();
        sb.append(nome).append(" [").append(stato.getNome()).append("]\n")
                .append("  Luogo: ").append(luogo).append(" | dal ").append(dataInizio).append(" al ").append(dataFine).append('\n')
                .append("  Scadenza iscrizioni: ").append(scadenzaIscrizioni).append('\n')
                .append("  Premio: ").append(String.format("%.2f", premio)).append(" EUR")
                .append(" | Max membri per team: ").append(dimensioneMassimaTeam).append('\n')
                .append("  Regolamento: ").append(regolamento).append('\n')
                .append("  Organizzatore: @").append(organizzatore.getUsername())
                .append(" | Giudice: @").append(giudice == null ? "-" : giudice.getUsername())
                .append(" | Mentori: ").append(mentori.stream().map(m -> "@" + m.getUsername()).toList()).append('\n')
                .append("  Team iscritti: ").append(getIscrizioniConfermate().stream().map(i -> i.getTeam().getNome()).toList());
        return sb.toString();
    }

    // ---------------------------------------------------------------- getter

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

    public List<Segnalazione> getSegnalazioni() {
        return Collections.unmodifiableList(segnalazioni);
    }

    @Override
    public String toString() {
        return nome + " [" + stato.getNome() + "] - " + luogo + ", " + dataInizio + " / " + dataFine
                + ", premio " + String.format("%.2f", premio) + " EUR";
    }
}
